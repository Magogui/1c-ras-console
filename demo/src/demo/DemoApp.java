package demo;

import java.util.ArrayList;
import java.util.List;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;

import ru.rasconsole.config.ServerStore;
import ru.rasconsole.ras.RasConnection;
import ru.rasconsole.ui.MainWindow;
import ru.rasconsole.ui.Theme;
import ru.rasconsole.ui.cluster.AllSessions;
import ru.rasconsole.ui.table.FilterBar;
import ru.rasconsole.ui.table.FilterRule;

/**
 * Демонстрационный запуск консоли без сервера 1С: данные берутся из DemoConnection.
 * <p>
 * Нужен для проверки интерфейса и скриншотов, когда живого кластера нет.
 * Сценарий задаётся свойством {@code -Ddemo.scene}:
 * <ul>
 *   <li>{@code sessions} — просто открыть сеансы кластера (по умолчанию);</li>
 *   <li>{@code filters} — применить два условия отбора;</li>
 *   <li>{@code filterDialog} — открыть диалог условия с заполненными полями;</li>
 *   <li>{@code allservers} — открыть окно «Сеансы на всех серверах».</li>
 * </ul>
 * Профиль (список серверов и состояние дерева) — в каталоге {@code demo/profile}.
 */
public final class DemoApp extends Application {

    private final List<RasConnection> conns = new ArrayList<>();
    private Stage stage;

    public static void main(String[] args) {
        Application.launch(DemoApp.class, args);
    }

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        MainWindow window = new MainWindow(new ServerStore(), cfg -> {
            RasConnection c = new RasConnection(cfg, new DemoOpener());
            conns.add(c);
            return c;
        });
        Scene scene = new Scene(window.root(), 1400, 860);
        Theme.apply(scene);
        stage.setScene(scene);
        stage.setTitle("Консоль администрирования RAS — демонстрация");
        stage.show();
        runScene(System.getProperty("demo.scene", "sessions"), 0);
    }

    /** Дождаться, пока дерево восстановится и таблица сеансов появится на экране. */
    private void runScene(String mode, int attempt) {
        if ("allservers".equals(mode)) {
            // переход в дереве в демо не нужен, но кнопка должна быть доступна — пустой переходник
            Platform.runLater(() -> Platform.runLater(() -> AllSessions.open(() -> conns, (a, b, c, d, e) -> { })));
            return;
        }
        if (attempt > 40) {
            System.err.println("Демо: таблица сеансов не появилась");
            return;
        }
        PauseTransition p = new PauseTransition(Duration.millis(400));
        p.setOnFinished(e -> {
            Node bar = stage.getScene().getRoot().lookup(".filter-bar");
            if (bar == null || !(bar.getUserData() instanceof FilterBar)) {
                runScene(mode, attempt + 1);
                return;
            }
            FilterBar filters = (FilterBar) bar.getUserData();
            if ("filters".equals(mode)) {
                applyFilters(filters);
            } else if ("filterDialog".equals(mode)) {
                // showAndWait нельзя вызывать из обработчика анимации — откладываем на следующий такт
                Platform.runLater(() -> openFilterDialog(filters));
            } else {
                System.out.println("Демо: сеансы открыты");
            }
        });
        p.play();
    }

    /** Два условия: долгие вызовы и все, кроме одного пользователя. */
    private void applyFilters(FilterBar bar) {
        bar.applyRule(FilterRule.of("Время вызова (тек.), мс", FilterRule.Op.GT, "5000"));
        bar.applyRule(FilterRule.of("Пользователь", FilterRule.Op.NE, "Сидоров"));
        System.out.println("Демо: отборы применены");
    }

    /** Открыть диалог условия и заполнить поля — для скриншота. */
    private void openFilterDialog(FilterBar bar) {
        Platform.runLater(() -> {
            PauseTransition p = new PauseTransition(Duration.millis(800));
            p.setOnFinished(e -> prefillDialog());
            p.play();
        });
        bar.showAddDialog();
    }

    @SuppressWarnings("unchecked")
    private void prefillDialog() {
        for (Window w : Window.getWindows()) {
            if (w == stage || w.getScene() == null) continue;
            String title = w instanceof Stage s ? s.getTitle() : "";
            if (!"Отбор".equals(title)) continue;
            List<Node> combos = new ArrayList<>(w.getScene().getRoot().lookupAll(".combo-box"));
            if (combos.size() < 3) continue;
            ((ComboBox<String>) combos.get(0)).setValue("Время вызова (тек.), мс");
            ((ComboBox<FilterRule.Op>) combos.get(1)).setValue(FilterRule.Op.GT);
            ((ComboBox<String>) combos.get(2)).getEditor().setText("5000");
            System.out.println("Демо: диалог отбора заполнен");
        }
    }
}
