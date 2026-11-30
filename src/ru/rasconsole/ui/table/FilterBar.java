package ru.rasconsole.ui.table;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

import ru.rasconsole.config.UiState;
import ru.rasconsole.ui.Dialogs;
import ru.rasconsole.ui.Fx;

/**
 * Панель отборов под таблицей: видимые условия-«чипы», добавление условия по любой колонке,
 * сохранённые наборы отборов и сброс.
 * <p>
 * Наборы запоминаются в {@code ui.properties} отдельно для каждой таблицы (по её названию),
 * поэтому «Долгие вызовы» для сеансов не смешиваются с отборами списка баз.
 */
public final class FilterBar {

    /** Разделители в сохранённом наборе: имя набора и условия. */
    private static final char NAME_SEP = '\u001e';
    private static final char RULE_SEP = '\u001d';
    private static final int VALUE_SUGGESTIONS = 200;

    private final EntityTable<?> table;
    private final String id;
    private final HBox root = new HBox(6);
    private final FlowPane chips = new FlowPane(6, 4);
    private final Button add = new Button("Отбор…");
    private final Button clear = new Button("Снять отборы");
    private final MenuButton saved = new MenuButton("Сохранённые");
    private final Label empty = new Label("нет условий");

    public FilterBar(EntityTable<?> table, String id) {
        this.table = table;
        this.id = id;
        add.setTooltip(new Tooltip("Добавить условие отбора по любой колонке"));
        add.setOnAction(e -> showAddDialog());
        clear.setTooltip(new Tooltip("Снять все условия отбора"));
        clear.setOnAction(e -> table.clearRules());
        saved.setTooltip(new Tooltip("Сохранённые наборы отборов для этой таблицы"));
        saved.setOnShowing(e -> rebuildSavedMenu());
        empty.getStyleClass().add("hint-label");
        chips.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(chips, Priority.ALWAYS);
        root.setAlignment(Pos.CENTER_LEFT);
        root.setPadding(new Insets(0, 6, 2, 6));
        root.getStyleClass().add("filter-bar");
        root.getChildren().addAll(add, saved, chips, clear);
        // ссылка на панель для поиска в дереве узлов (демо-сценарии, тесты интерфейса)
        root.setUserData(this);
        table.addFilterListener(this::refresh);
        refresh();
    }

    /** Узел панели для панели инструментов таблицы. */
    public Node node() {
        return root;
    }

    /** Добавить условие (из демо-сценария или из другого места программы). */
    public void applyRule(FilterRule rule) {
        table.addRule(rule);
    }

    /** Перерисовать чипы по действующим условиям. */
    public void refresh() {
        List<FilterRule> rules = table.rules();
        chips.getChildren().clear();
        for (FilterRule r : rules) chips.getChildren().add(chip(r));
        if (rules.isEmpty()) {
            HBox.setHgrow(empty, Priority.ALWAYS);
            chips.getChildren().add(empty);
        }
        clear.setVisible(!rules.isEmpty());
        clear.setManaged(!rules.isEmpty());
    }

    /** Чип одного условия с крестиком. */
    private Node chip(FilterRule rule) {
        Label text = new Label(rule.describe());
        text.setTooltip(new Tooltip(rule.describe()));
        Button x = new Button("×");
        x.getStyleClass().add("filter-chip-close");
        x.setFocusTraversable(false);
        x.setOnAction(e -> {
            List<FilterRule> rules = table.rules();
            for (int i = 0; i < rules.size(); i++) {
                if (rules.get(i) == rule) {
                    table.removeRule(i);
                    return;
                }
            }
        });
        HBox box = new HBox(2, text, x);
        box.getStyleClass().add("filter-chip");
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    // ---- сохранённые наборы ----

    /** Набор отборов с именем. */
    private record Saved(String name, List<FilterRule> rules) {
    }

    private String storageKey() {
        return "filters." + id.replaceAll("[^\\p{L}\\p{N}]+", "_");
    }

    private List<Saved> load() {
        List<Saved> list = new ArrayList<>();
        for (String item : UiState.getList(storageKey())) {
            int sep = item.indexOf(NAME_SEP);
            if (sep <= 0) continue;
            String name = item.substring(0, sep);
            String rest = item.substring(sep + 1);
            List<FilterRule> rules = new ArrayList<>();
            for (String part : rest.split(String.valueOf(RULE_SEP))) {
                FilterRule r = FilterRule.decode(part);
                if (r != null) rules.add(r);
            }
            if (!name.isBlank() && !rules.isEmpty()) list.add(new Saved(name, rules));
        }
        return list;
    }

    private void store(List<Saved> list) {
        List<String> items = new ArrayList<>();
        for (Saved s : list) {
            StringBuilder sb = new StringBuilder(s.name()).append(NAME_SEP);
            for (int i = 0; i < s.rules().size(); i++) {
                if (i > 0) sb.append(RULE_SEP);
                sb.append(s.rules().get(i).encode());
            }
            items.add(sb.toString());
        }
        UiState.putList(storageKey(), items);
        UiState.save();
    }

    /** Имена сохранённых наборов этой таблицы. */
    public List<String> savedNames() {
        List<String> names = new ArrayList<>();
        for (Saved s : load()) names.add(s.name());
        return names;
    }

    /** Применить сохранённый набор по имени; false — набора нет. */
    public boolean applySaved(String name) {
        for (Saved s : load()) {
            if (s.name().equals(name)) {
                table.setRules(s.rules());
                return true;
            }
        }
        return false;
    }

    private void saveCurrent() {
        List<FilterRule> rules = table.rules();
        if (rules.isEmpty()) {
            Dialogs.info("Сохранение отбора", "Сначала задайте хотя бы одно условие отбора.");
            return;
        }
        Dialogs.text("Сохранённый отбор", "Название набора условий:", "").ifPresent(name -> {
            if (name.isBlank()) return;
            String n = name.trim();
            List<Saved> list = load();
            list.removeIf(s -> s.name().equalsIgnoreCase(n));
            list.add(new Saved(n, rules));
            store(list);
            Fx.status("Отбор сохранён: " + n + " (" + rules.size() + ")");
        });
    }

    private void rebuildSavedMenu() {
        List<MenuItem> items = new ArrayList<>();
        items.add(menuItem("Сохранить текущий отбор…", this::saveCurrent));
        List<Saved> list = load();
        if (!list.isEmpty()) {
            items.add(new SeparatorMenuItem());
            Menu remove = new Menu("Удалить сохранённый отбор");
            for (Saved s : list) {
                MenuItem apply = new MenuItem(s.name() + "  (" + s.rules().size() + ")");
                apply.setMnemonicParsing(false);
                apply.setOnAction(e -> {
                    int skipped = table.setRules(s.rules());
                    Fx.status(skipped > 0 ? "Отбор «" + s.name() + "»: пропущено условий — " + skipped
                        : "Отбор: " + s.name());
                });
                items.add(apply);
                MenuItem del = new MenuItem(s.name());
                del.setMnemonicParsing(false);
                del.setOnAction(e -> {
                    List<Saved> now = load();
                    now.removeIf(x -> x.name().equals(s.name()));
                    store(now);
                    Fx.status("Сохранённый отбор удалён: " + s.name());
                });
                remove.getItems().add(del);
            }
            items.add(remove);
        } else {
            items.add(new SeparatorMenuItem());
            MenuItem none = new MenuItem("Сохранённых отборов нет");
            none.setDisable(true);
            items.add(none);
        }
        saved.getItems().setAll(items);
    }

    private static MenuItem menuItem(String text, Runnable action) {
        MenuItem mi = new MenuItem(text);
        mi.setMnemonicParsing(false);
        mi.setOnAction(e -> action.run());
        return mi;
    }

    // ---- диалог условия ----

    /** Открыть диалог нового условия (используется кнопкой и демо-сценарием). */
    public void showAddDialog() {
        askRule().ifPresent(table::addRule);
    }

    /** Диалог «колонка — условие — значение»; пустой результат — отказ. */
    public Optional<FilterRule> askRule() {
        Dialog<FilterRule> d = Dialogs.prepare(new Dialog<>(), "Отбор");
        d.setHeaderText("Условие отбора строк таблицы «" + id + "»");
        ButtonType apply = new ButtonType("Применить", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE);
        d.getDialogPane().getButtonTypes().addAll(apply, cancel);

        ComboBox<String> column = new ComboBox<>();
        column.getItems().addAll(table.columnTitles());
        if (!column.getItems().isEmpty()) column.getSelectionModel().selectFirst();
        column.setMaxWidth(Double.MAX_VALUE);

        ComboBox<FilterRule.Op> op = new ComboBox<>();
        op.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> value = new ComboBox<>();
        value.setEditable(true);
        value.setMaxWidth(Double.MAX_VALUE);

        Label hint = new Label();
        hint.getStyleClass().add("hint-label");
        hint.setWrapText(true);
        hint.setMaxWidth(460);

        Runnable update = () -> {
            String col = column.getValue();
            boolean numeric = table.numericColumn(col);
            FilterRule.Op was = op.getValue();
            List<FilterRule.Op> ops = new ArrayList<>();
            ops.add(FilterRule.Op.EQ);
            ops.add(FilterRule.Op.NE);
            ops.add(FilterRule.Op.CONTAINS);
            ops.add(FilterRule.Op.NOT_CONTAINS);
            ops.add(FilterRule.Op.STARTS);
            if (numeric) {
                ops.add(FilterRule.Op.GT);
                ops.add(FilterRule.Op.GE);
                ops.add(FilterRule.Op.LT);
                ops.add(FilterRule.Op.LE);
            }
            op.getItems().setAll(ops);
            op.getSelectionModel().select(was != null && ops.contains(was) ? was : FilterRule.Op.EQ);
            value.getItems().setAll(table.distinctValues(col, VALUE_SUGGESTIONS));
            value.setPromptText(numeric ? "значение (число для «больше/меньше»)" : "значение или его часть");
            hint.setText(numeric
                ? "Условия «больше» и «меньше» сравнивают исходное число: для времени — миллисекунды, для объёмов — байты."
                : "Значения подставлены из таблицы; можно ввести своё. Текстовые условия не учитывают регистр.");
        };
        column.valueProperty().addListener((o, a, b) -> update.run());
        op.valueProperty().addListener((o, a, b) -> {
            boolean num = b != null && b.numeric();
            value.getItems().setAll(num ? List.of() : table.distinctValues(column.getValue(), VALUE_SUGGESTIONS));
            value.setPromptText(num ? "число, например 60000" : "значение или его часть");
        });
        update.run();

        GridPane g = new GridPane();
        g.setHgap(10);
        g.setVgap(8);
        g.setPadding(new Insets(10));
        g.addRow(0, new Label("Колонка:"), column);
        g.addRow(1, new Label("Условие:"), op);
        g.addRow(2, new Label("Значение:"), value);
        g.add(hint, 0, 3, 2, 1);
        g.setMinWidth(500);
        ColumnConstraints grow = new ColumnConstraints();
        grow.setHgrow(Priority.ALWAYS);
        g.getColumnConstraints().addAll(new ColumnConstraints(), grow);
        d.getDialogPane().setContent(g);

        Button ok = (Button) d.getDialogPane().lookupButton(apply);
        // оформить кнопку до первого показа: иначе иконка, добавленная при показе, обрезает подпись
        ru.rasconsole.ui.Buttons.decorate(ok);
        ok.addEventFilter(javafx.event.ActionEvent.ACTION, e -> {
            String v = value.getEditor().getText();
            FilterRule.Op o = op.getValue();
            if (column.getValue() == null || o == null) {
                Dialogs.warn("Выберите колонку и условие");
                e.consume();
                return;
            }
            if (o.numeric() && !FilterRule.isNumber(v)) {
                Dialogs.warn("Для условия «" + o.label() + "» введите число");
                e.consume();
            }
        });
        d.setResultConverter(b -> b == apply
            ? FilterRule.of(column.getValue(), op.getValue(), value.getEditor().getText().trim()) : null);
        d.setOnShown(e -> javafx.application.Platform.runLater(() -> {
            // после оформления кнопок (иконка) даём кнопке место, чтобы «Применить» не обрезалось
            ok.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
            value.getEditor().requestFocus();
        }));
        return d.showAndWait();
    }

    /** Короткое описание действующих условий. */
    public String summary() {
        int n = table.rules().size();
        return n == 0 ? "отборов нет" : "отборов: " + n;
    }
}
