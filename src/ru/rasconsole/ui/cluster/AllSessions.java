package ru.rasconsole.ui.cluster;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Supplier;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;

import com._1c.v8.ibis.admin.IClusterInfo;
import com._1c.v8.ibis.admin.IInfoBaseInfoShort;
import com._1c.v8.ibis.admin.ISessionInfo;

import ru.rasconsole.config.AuditLog;
import ru.rasconsole.ras.AuthKind;
import ru.rasconsole.ras.AuthRequiredException;
import ru.rasconsole.ras.NetErrors;
import ru.rasconsole.ras.RasConnection;
import ru.rasconsole.ui.Dialogs;
import ru.rasconsole.ui.Fmt;
import ru.rasconsole.ui.Fx;
import ru.rasconsole.ui.table.Col;
import ru.rasconsole.ui.table.EntityTable;
import ru.rasconsole.ui.table.FilterBar;

/**
 * Сеансы на всех серверах из списка — в одном окне.
 * <p>
 * Сбор и завершение не зависят от интерфейса: {@link #collect} и {@link #terminate} можно вызывать
 * из командной строки и тестов. Ошибка одного сервера (нет связи, нет пароля) не мешает остальным:
 * она попадает в список ошибок, а сеансы с работающих серверов всё равно показываются.
 */
public final class AllSessions {

    /** Переход в дереве к найденному сеансу (может быть null — тогда переход недоступен). */
    public interface Navigator {
        void open(String serverAddress, UUID clusterId, String section, Object childKey, String filter);
    }

    /** Сеанс вместе с сервером и кластером, на которых он идёт. */
    public record Row(RasConnection conn, String server, UUID clusterId, String cluster, String base, ISessionInfo session) {
        public String user() {
            return session.getUserName() == null ? "" : session.getUserName();
        }

        public String host() {
            return session.getHost() == null ? "" : session.getHost();
        }

        /** Время текущего вызова, с. */
        public long callSeconds() {
            return session.getDurationCurrent() / 1000;
        }

        /** Сколько секунд держится блокировка СУБД, с. */
        public long dbSeconds() {
            return session.getDbProcTook() / 1000;
        }
    }

    /** Результат опроса: строки и ошибки по серверам и кластерам. */
    public record Result(List<Row> rows, List<String> errors) {
    }

    /** Список серверов — для кнопки «Все серверы…» внутри раздела «Сеансы». */
    private static Supplier<List<RasConnection>> connections = List::of;

    public static void setConnections(Supplier<List<RasConnection>> s) {
        connections = s;
    }

    private AllSessions() {
    }

    /** Открыть окно со списком серверов, заданным через {@link #setConnections} (кнопка в разделе «Сеансы»). */
    public static void openAll() {
        open(connections, null);
    }

    // ---- сбор данных (без интерфейса) ----

    /**
     * Опросить все серверы и все кластеры. Каждый сервер — в своём потоке соединения, поэтому
     * недоступный сервер не задерживает остальные (его таймаут — свой, из параметров сервера).
     */
    public static CompletableFuture<Result> collect(List<RasConnection> conns, Consumer<String> progress) {
        List<CompletableFuture<List<Row>>> perServer = new ArrayList<>();
        List<String> errors = new CopyOnWriteArrayList<>();
        int[] done = {0};
        for (RasConnection conn : conns) {
            String server = conn.config().display();
            perServer.add(conn.submit(AuthKind.NONE, null, c -> c.getClusters())
                .thenCompose(clusters -> {
                    List<CompletableFuture<List<Row>>> perCluster = new ArrayList<>();
                    for (IClusterInfo ci : clusters) perCluster.add(clusterRows(conn, server, ci, errors));
                    return CompletableFuture.allOf(perCluster.toArray(new CompletableFuture[0])).thenApply(v -> {
                        List<Row> rows = new ArrayList<>();
                        for (CompletableFuture<List<Row>> f : perCluster) rows.addAll(f.join());
                        return rows;
                    });
                })
                .exceptionally(e -> {
                    errors.add(server + ": " + note(e));
                    return List.of();
                })
                .thenApply(rows -> {
                    if (progress != null) {
                        synchronized (done) {
                            done[0]++;
                            progress.accept("Опрос серверов: " + done[0] + " из " + conns.size());
                        }
                    }
                    return rows;
                }));
        }
        return CompletableFuture.allOf(perServer.toArray(new CompletableFuture[0])).thenApply(v -> {
            List<Row> rows = new ArrayList<>();
            for (CompletableFuture<List<Row>> f : perServer) rows.addAll(f.getNow(List.of()));
            return new Result(rows, new ArrayList<>(errors));
        });
    }

    /** Сеансы одного кластера; ошибка (в том числе «нужна авторизация») — в общий список. */
    private static CompletableFuture<List<Row>> clusterRows(RasConnection conn, String server, IClusterInfo ci,
                                                           List<String> errors) {
        UUID cid = ci.getClusterId();
        String cluster = ci.getName() == null ? "" : ci.getName();
        return conn.submit(AuthKind.CLUSTER, cid, c -> {
            Map<UUID, String> names = new HashMap<>();
            for (IInfoBaseInfoShort ib : c.getInfoBasesShort(cid)) names.put(ib.getInfoBaseId(), ib.getName());
            List<Row> rows = new ArrayList<>();
            for (ISessionInfo s : c.getSessions(cid)) {
                rows.add(new Row(conn, server, cid, cluster, names.getOrDefault(s.getInfoBaseId(), ""), s));
            }
            return rows;
        }).exceptionally(e -> {
            errors.add(server + " / " + cluster + ": " + note(e));
            return List.of();
        });
    }

    private static String note(Throwable e) {
        Throwable t = Fx.unwrap(e);
        if (t instanceof AuthRequiredException) return "нужна авторизация: откройте кластер и войдите (или сохраните пароль)";
        return NetErrors.describe(t);
    }

    // ---- действия (без интерфейса) ----

    /** Завершить сеансы; возвращает ошибки по отдельным сеансам. */
    public static CompletableFuture<List<String>> terminate(List<Row> rows, String message) {
        return each(rows, true, message);
    }

    /** Разослать действие по сеансам: по одному вызову на сеанс, в потоке его соединения. */
    private static CompletableFuture<List<String>> each(List<Row> rows, boolean terminate, String message) {
        List<String> errors = new CopyOnWriteArrayList<>();
        Map<RasConnection, List<Row>> byConn = new LinkedHashMap<>();
        for (Row r : rows) byConn.computeIfAbsent(r.conn(), k -> new ArrayList<>()).add(r);
        List<CompletableFuture<Void>> chains = new ArrayList<>();
        for (Map.Entry<RasConnection, List<Row>> e : byConn.entrySet()) {
            RasConnection conn = e.getKey();
            CompletableFuture<Void> chain = CompletableFuture.completedFuture(null);
            for (Row r : e.getValue()) {
                chain = chain.thenCompose(v -> conn.submit(AuthKind.CLUSTER, r.clusterId(), c -> {
                    String what = "Сеанс " + r.session().getSessionId() + " (" + r.user() + ")";
                    try {
                        if (terminate) {
                            if (message == null || message.isBlank()) {
                                c.terminateSession(r.clusterId(), r.session().getSid());
                            } else {
                                c.terminateSession(r.clusterId(), r.session().getSid(), message);
                            }
                        } else {
                            c.interruptCurrentServerCall(r.clusterId(), r.session().getSid(), message);
                        }
                        AuditLog.write(r.server(), r.cluster() + " / " + r.base(), what, "OK");
                    } catch (RuntimeException ex) {
                        String text = r.server() + " / " + r.cluster() + ", " + what + ": " + Fmt.rootMessage(ex);
                        errors.add(text);
                        AuditLog.write(r.server(), r.cluster() + " / " + r.base(), what, "ошибка: " + Fmt.rootMessage(ex));
                    }
                    return (Void) null;
                }).exceptionally(err -> {
                    // нет связи или нужен пароль: сообщаем по сеансу и продолжаем остальные
                    errors.add(r.server() + " / " + r.cluster() + ", сеанс " + r.session().getSessionId() + ": " + note(err));
                    return null;
                }));
            }
            chains.add(chain);
        }
        return CompletableFuture.allOf(chains.toArray(new CompletableFuture[0])).thenApply(v -> new ArrayList<>(errors));
    }

    /** Прервать текущий серверный вызов у сеансов. */
    public static CompletableFuture<List<String>> interrupt(List<Row> rows, String message) {
        return each(rows, false, message);
    }

    // ---- окно ----

    /** Открыть окно «Сеансы на всех серверах». {@code navigator} может быть null. */
    public static void open(Supplier<List<RasConnection>> conns, Navigator navigator) {
        Dialog<Void> d = Dialogs.prepare(new Dialog<>(), "Сеансы на всех серверах");
        d.initModality(Modality.NONE);
        d.setHeaderText("Кто где сидит: сеансы всех серверов и кластеров из списка сразу");

        EntityTable<Row> table = new EntityTable<>(List.of(
            Col.<Row>of("Сервер", 170, Row::server),
            Col.of("Кластер", 140, Row::cluster),
            Col.of("ИБ", 120, Row::base),
            Col.of("Сеанс", 60, r -> r.session().getSessionId()),
            Col.of("Пользователь", 150, Row::user),
            Col.of("Компьютер", 120, Row::host),
            Col.of("Приложение", 120, r -> Fmt.app(r.session().getAppId())),
            Col.of("Начало работы", 140, r -> r.session().getStartedAt()),
            Col.of("Последняя активность", 140, r -> r.session().getLastActiveAt()),
            Col.of("Вызов (тек.), с", 100, Row::callSeconds),
            Col.of("Захвачено СУБД, с", 110, Row::dbSeconds),
            Col.of("IP-адрес", 120, r -> r.session().getClientIPAddress())), r -> r.conn().config().address() + "|"
                + r.session().getSid());
        table.bindState("Сеансы на всех серверах");
        table.setPlaceholder("Опрос серверов…");
        table.setRowStyle(r -> r.callSeconds() >= 60 || r.dbSeconds() >= 60 ? "row-warning" : null);
        FilterBar filters = new FilterBar(table, "Сеансы на всех серверах");

        Label status = new Label("Опрос серверов…");
        status.getStyleClass().add("hint-label");

        Button refresh = new Button("Обновить");
        Button kill = new Button("Завершить сеансы…");
        Button interrupt = new Button("Прервать вызов…");
        Button gotoNode = new Button("Открыть в дереве");
        Button csv = new Button("Экспорт в CSV…");
        gotoNode.setDisable(navigator == null);
        HBox toolbar = new HBox(6, refresh, kill, interrupt, gotoNode, csv);
        toolbar.setPadding(new Insets(4, 0, 0, 0));
        toolbar.setAlignment(Pos.CENTER_LEFT);

        Runnable[] reload = new Runnable[1];
        Runnable enable = () -> {
            int n = table.selected().size();
            kill.setDisable(n == 0);
            interrupt.setDisable(n == 0);
            gotoNode.setDisable(navigator == null || n != 1);
        };
        table.view().getSelectionModel().getSelectedItems().addListener(
            (javafx.collections.ListChangeListener<Row>) c -> enable.run());
        enable.run();

        reload[0] = () -> {
            status.setText("Опрос серверов…");
            table.setItems(List.of());
            table.setPlaceholder("Опрос серверов…");
            collect(conns.get(), s -> Platform.runLater(() -> status.setText(s)))
                .thenAccept(res -> Platform.runLater(() -> {
                    table.setItems(res.rows());
                    table.setPlaceholder(res.errors().isEmpty() ? "Сеансов нет"
                        : "Сеансов нет: не удалось проверить серверов — " + res.errors().size()
                            + ". Причина — в подсказке строки состояния");
                    long servers = res.rows().stream().map(r -> r.server()).distinct().count();
                    status.setText("Сеансов: " + res.rows().size() + " · серверов: " + servers
                        + (res.errors().isEmpty() ? "" : " · не удалось проверить: " + res.errors().size()));
                    status.setTooltip(res.errors().isEmpty() ? null : new javafx.scene.control.Tooltip(
                        String.join("\n", res.errors())));
                }))
                .exceptionally(e -> {
                    Platform.runLater(() -> status.setText("Ошибка опроса: " + Fmt.rootMessage(Fx.unwrap(e))));
                    return null;
                });
        };
        refresh.setOnAction(e -> reload[0].run());

        kill.setOnAction(e -> {
            List<Row> sel = table.selected();
            if (sel.isEmpty()) return;
            askMessage("Завершение сеансов", sel).ifPresent(message -> {
                List<RasConnection> prod = sel.stream().map(Row::conn).filter(c -> c.config().prod()).distinct().toList();
                String text = "Завершить сеансы: " + sel.size() + " на серверах: "
                    + sel.stream().map(Row::server).distinct().count() + "?";
                boolean ok = prod.isEmpty()
                    ? Dialogs.confirm("Завершение сеансов", text)
                    : Dialogs.confirmDanger(prod.get(0).config(), "Завершение сеансов",
                        text + "\nПродуктивные серверы: " + String.join(", ", prod.stream().map(c -> c.config().display()).toList()));
                if (!ok) return;
                Fx.status("Завершение сеансов: " + sel.size() + "…");
                terminate(sel, message).whenComplete((errors, err) -> Platform.runLater(() -> {
                    if (err != null) {
                        Dialogs.error("Завершение сеансов", Fx.unwrap(err));
                    } else if (!errors.isEmpty()) {
                        Dialogs.info("Завершение сеансов", "Не удалось завершить " + errors.size() + " из " + sel.size()
                            + ":\n" + String.join("\n", errors.subList(0, Math.min(30, errors.size()))));
                    }
                    reload[0].run();
                }));
            });
        });

        interrupt.setOnAction(e -> {
            List<Row> sel = table.selected();
            if (sel.isEmpty()) return;
            Optional<String> message = Dialogs.text("Прерывание серверного вызова", "Сообщение пользователю:",
                "Вызов прерван администратором");
            message.ifPresent(msg -> {
                Fx.status("Прерывание вызова: " + sel.size() + "…");
                interrupt(sel, msg).whenComplete((errors, err) -> Platform.runLater(() -> {
                    if (err != null) {
                        Dialogs.error("Прерывание вызова", Fx.unwrap(err));
                    } else if (!errors.isEmpty()) {
                        Dialogs.info("Прерывание вызова", "Не удалось прервать " + errors.size() + " из " + sel.size()
                            + ":\n" + String.join("\n", errors.subList(0, Math.min(30, errors.size()))));
                    }
                    reload[0].run();
                }));
            });
        });

        Runnable go = () -> {
            if (navigator == null) return;
            List<Row> sel = table.selected();
            if (sel.size() != 1) return;
            Row r = sel.get(0);
            navigator.open(r.conn().config().address(), r.clusterId(), "Сеансы", null,
                r.user().isEmpty() ? String.valueOf(r.session().getSessionId()) : r.user());
        };
        gotoNode.setOnAction(e -> go.run());
        table.setOnDoubleClick(r -> {
            if (navigator != null) {
                table.view().getSelectionModel().clearAndSelect(table.visible().indexOf(r));
                go.run();
            }
        });

        csv.setOnAction(e -> {
            javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
            fc.setTitle("Экспорт в CSV");
            fc.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("CSV (*.csv)", "*.csv"));
            fc.setInitialFileName("sessions.csv");
            java.io.File f = fc.showSaveDialog(d.getDialogPane().getScene().getWindow());
            if (f == null) return;
            try {
                table.exportCsv(f.toPath());
                Fx.status("Сохранено строк: " + table.visible().size() + " → " + f);
            } catch (java.io.IOException ex) {
                Dialogs.error("Экспорт в CSV", ex);
            }
        });

        table.addFilterListener(() -> {
            int total = table.total();
            int visible = table.visible().size();
            if (table.isFiltered() && total > 0) {
                // не затираем сообщение об ошибках опроса — только добавляем счётчик к подписи
                String base = status.getText() == null ? "" : status.getText().replaceAll(" · найдено: \\d+ из \\d+$", "");
                status.setText(base + " · найдено: " + visible + " из " + total);
            }
        });

        VBox box = new VBox(6, toolbar, filters.node(), status, table.view());
        VBox.setVgrow(table.view(), Priority.ALWAYS);
        box.setPadding(new Insets(6));
        box.setPrefSize(1180, 560);
        d.getDialogPane().setContent(box);
        d.getDialogPane().getButtonTypes().add(new ButtonType("Закрыть", ButtonBar.ButtonData.CANCEL_CLOSE));
        d.show();
        reload[0].run();
    }

    /** Сообщение пользователям и предпросмотр: кого именно завершаем. */
    private static Optional<String> askMessage(String title, List<Row> rows) {
        Dialog<String> d = Dialogs.prepare(new Dialog<>(), title);
        d.setHeaderText("Будет завершено сеансов: " + rows.size() + " на серверах: "
            + rows.stream().map(Row::server).distinct().count());
        d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        TextField msg = new TextField();
        msg.setPromptText("Сообщение пользователям (необязательно)");
        TextArea preview = new TextArea();
        preview.setEditable(false);
        preview.setPrefRowCount(12);
        preview.setStyle("-fx-font-family: 'Consolas', monospace;");
        StringBuilder sb = new StringBuilder();
        int n = 0;
        for (Row r : rows) {
            if (++n > 200) break;
            sb.append(String.format("%-22s %-18s %-14s %-20s %s%n", r.server(), r.cluster(), r.base(), r.user(), r.host()));
        }
        preview.setText(sb.toString());
        VBox box = new VBox(8, new Label("Сообщение пользователям:"), msg, preview);
        box.setPadding(new Insets(10));
        box.setPrefWidth(780);
        d.getDialogPane().setContent(box);
        d.setResultConverter(b -> b == ButtonType.OK ? msg.getText().trim() : null);
        return d.showAndWait();
    }
}
