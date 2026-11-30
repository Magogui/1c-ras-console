package demo;

import java.util.List;
import java.util.concurrent.TimeUnit;

import com._1c.v8.ibis.admin.AgentAdminConnectionException;

import ru.rasconsole.config.ServerConfig;
import ru.rasconsole.ras.RasConnection;
import ru.rasconsole.ui.cluster.AllSessions;
import ru.rasconsole.ui.table.FilterRule;
import ru.rasconsole.ui.table.FilterRule.Op;

/** Сбор сеансов с нескольких серверов, отбор по строкам, завершение и ошибка недоступного сервера. */
public final class ScanTest {

    private static int checks;
    private static int failed;

    public static void main(String[] args) throws Exception {
        ServerConfig prod = new ServerConfig("Прод", "srv-1c-prod", 1545, 10, "", "Прод", true);
        ServerConfig test = new ServerConfig("Тест", "srv-1c-test", 1545, 10, "", "Тест", false);
        ServerConfig down = new ServerConfig("Нет связи", "srv-down", 1545, 5, "", "", false);
        List<RasConnection> conns = List.of(
            new RasConnection(prod, new DemoOpener()),
            new RasConnection(test, new DemoOpener()),
            new RasConnection(down, cfg -> {
                throw new AgentAdminConnectionException("нет связи (проверка)");
            }));
        AllSessions.Result r = AllSessions.collect(conns, null).get(30, TimeUnit.SECONDS);

        expect("сеансов с двух живых серверов", r.rows().size(), 16);
        expect("ошибок по серверам", r.errors().size(), 1);
        expect("ошибка называет сервер", r.errors().get(0).contains("srv-down"), true);
        expect("серверы в строках", r.rows().stream().map(AllSessions.Row::server).distinct().count(), 2L);
        expect("имя базы подставлено", r.rows().stream().anyMatch(x -> x.base().equals("buh")), true);

        FilterRule ivanov = FilterRule.of("Пользователь", Op.EQ, "Иванов");
        long ivanovCount = r.rows().stream().filter(x -> ivanov.matches(x.session().getUserName(), x.user())).count();
        expect("Иванов на двух серверах", ivanovCount, 4L);
        FilterRule longCalls = FilterRule.of("Время вызова (тек.), мс", Op.GT, "5000");
        long longCount = r.rows().stream()
            .filter(x -> longCalls.matches(x.session().getDurationCurrent(), String.valueOf(x.callSeconds())))
            .count();
        expect("долгие вызовы", longCount, 3L);

        List<AllSessions.Row> victims = r.rows().stream().filter(x -> x.user().equals("Иванов")).limit(2).toList();
        List<String> errors = AllSessions.terminate(victims, "Регламентные работы").get(30, TimeUnit.SECONDS);
        expect("завершение без ошибок", errors.size(), 0);
        expect("демо-сервер получил завершение", DemoConnection.CALLS.size(), 2);
        expect("сообщение передано", DemoConnection.CALLS.get(0).contains("Регламентные работы"), true);

        // недоступный сервер при завершении: ошибка попадает в список, остальные не страдают
        RasConnection downConn = conns.get(2);
        AllSessions.Row fake = new AllSessions.Row(downConn, down.display(), java.util.UUID.randomUUID(),
            "Кластер", "buh", r.rows().get(0).session());
        List<String> downErrors = AllSessions.terminate(List.of(fake), "тест").get(30, TimeUnit.SECONDS);
        expect("ошибка недоступного сервера при завершении", downErrors.size(), 1);
        expect("ошибка называет сервер", downErrors.get(0).contains("srv-down"), true);

        conns.forEach(RasConnection::shutdown);
        System.out.println(failed == 0
            ? "ScanTest: OK, checks: " + checks
            : "ScanTest: FAILED " + failed + " of " + checks);
        System.exit(failed == 0 ? 0 : 1);
    }

    private static void expect(String what, Object actual, Object expected) {
        checks++;
        boolean ok = actual == null ? expected == null : actual.equals(expected);
        if (!ok) {
            failed++;
            System.out.println("  ОШИБКА: " + what + " — получено «" + actual + "», ожидалось «" + expected + "»");
        }
    }
}
