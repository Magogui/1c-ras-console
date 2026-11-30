package demo;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import com._1c.v8.ibis.admin.ISessionInfo;

/** Данные демонстрационного стенда: два сервера, базы и сеансы с нагрузкой. */
final class DemoData {

    private final DemoCluster cluster;
    private final List<DemoInfoBase> bases = new ArrayList<>();
    private final List<ISessionInfo> sessions = new ArrayList<>();
    private final List<DemoConnectionShort> connections = new ArrayList<>();

    static DemoData forServer(String host) {
        return new DemoData(host);
    }

    private DemoData(String host) {
        boolean prod = host.contains("prod");
        UUID cid = uuid(host);
        cluster = new DemoCluster(cid, prod ? "Кластер Прод" : "Кластер Тест", host, 1541);
        cluster.setSessionFaultToleranceLevel(1);
        cluster.setLoadBalancingMode(0);
        if (prod) {
            DemoInfoBase buh = base(host, "buh", "Бухгалтерия предприятия, редакция 3.0");
            DemoInfoBase zup = base(host, "zup", "Зарплата и управление персоналом, редакция 3.1");
            DemoInfoBase rosn = base(host, "rosn", "Розница, редакция 3.0");
            bases.add(buh);
            bases.add(zup);
            bases.add(rosn);

            session(host, 1, "Иванов", "PC-01", "1CV8C", buh, 180, 2);
            DemoSession s2 = session(host, 2, "Иванов", "PC-01", "WebClient", buh, 120, 12);
            s2.durationCurrent = 4200;
            s2.cpuLast5Min = 18_000;
            DemoSession s3 = session(host, 3, "Петрова", "PC-02", "1CV8C", zup, 300, 3);
            s3.durationCurrent = 95_000;
            s3.dbProcTook = 3_200;
            s3.cpuLast5Min = 142_000;
            s3.dbProcInfo = "PostgreSQL: 10.0.1.15:5432";
            session(host, 4, "Петрова", "PC-02", "1CV8C", zup, 310, 15);
            session(host, 5, "Сидоров", "PC-03", "Designer", rosn, 60, 1);
            DemoSession s6 = session(host, 6, "Кузнецова", "PC-04", "WebClient", rosn, 30, 5);
            s6.durationCurrent = 12_000;
            s6.cpuLast5Min = 41_000;
            session(host, 7, "Смирнов", "PC-05", "BackgroundJob", buh, 10, 4);
            DemoSession s8 = session(host, 8, "Иванов", "PC-06", "1CV8C", zup, 20, 1);
            s8.durationCurrent = 1_500;
            session(host, 9, "Петрова", "PC-07", "1CV8C", buh, 480, 30);
            DemoSession s10 = session(host, 10, "Сидоров", "PC-08", "WebClient", zup, 15, 2);
            s10.durationCurrent = 70_000;
            s10.dbProcTook = 1_200;
            session(host, 11, "Кузнецова", "PC-09", "1CV8C", rosn, 45, 7);
            session(host, 12, "Смирнов", "PC-01", "1CV8C", buh, 360, 60);
        } else {
            DemoInfoBase buh = base(host, "test-buh", "Тестовая бухгалтерия");
            DemoInfoBase zup = base(host, "test-zup", "Тестовый расчёт зарплаты");
            bases.add(buh);
            bases.add(zup);
            session(host, 1, "Иванов", "PC-11", "1CV8C", buh, 90, 4);
            session(host, 2, "Петрова", "PC-12", "Designer", zup, 120, 20);
            DemoSession s3 = session(host, 3, "Сидоров", "PC-13", "WebClient", buh, 25, 2);
            s3.durationCurrent = 2_000;
            session(host, 4, "Кузнецова", "PC-14", "1CV8C", zup, 40, 6);
        }
        // нагрузка «за пять минут» — чтобы тяжёлые сеансы и графики выглядели живыми
        for (ISessionInfo each : sessions) {
            DemoSession s = (DemoSession) each;
            s.cpuCurrent = s.durationCurrent > 0 ? s.durationCurrent / 3 : 0;
            s.durationLast5Min = Math.max(s.durationCurrent, 600);
            s.durationLast5MinDbms = s.durationLast5Min / 8;
            s.memoryCurrent = 120L * 1024 * 1024 + (s.sessionId * 17L) * 1024 * 1024;
            s.memoryLast5Min = s.memoryCurrent;
            s.memoryTotal = s.memoryCurrent;
            s.readLast5Min = 2L * 1024 * 1024 * s.sessionId;
            s.writeLast5Min = 512L * 1024 * s.sessionId;
        }
        for (ISessionInfo each : sessions) {
            DemoSession s = (DemoSession) each;
            connections.add(new DemoConnectionShort(s.connectionId, s.app, s.startedAt, s.sessionId, s.host,
                s.infoBaseId, s.workingProcessId));
        }
    }

    private DemoInfoBase base(String host, String name, String descr) {
        return new DemoInfoBase(uuid(host + ":" + name), name, descr);
    }

    private DemoSession session(String host, int number, String user, String pc, String app, DemoInfoBase base,
                                int startedMinutesAgo, int activeMinutesAgo) {
        DemoSession s = new DemoSession();
        s.sid = uuid(host + ":session:" + number);
        s.sessionId = number;
        s.user = user;
        s.host = pc;
        s.app = app;
        s.infoBaseId = base.getInfoBaseId();
        s.startedAt = ago(startedMinutesAgo);
        s.lastActiveAt = ago(activeMinutesAgo);
        s.clientIp = "10.0." + (1 + number % 3) + "." + (20 + number);
        s.dbProcInfo = "PostgreSQL: 10.0.1.15:5432";
        s.serviceName = "";
        sessions.add(s);
        return s;
    }

    private static Date ago(int minutes) {
        return new Date(System.currentTimeMillis() - minutes * 60_000L);
    }

    /** Устойчивый UUID без MD5: те же значения нужны демонстрационному профилю (ui.properties). */
    private static UUID uuid(String key) {
        long h = key.hashCode();
        return new UUID(h * 0x9E3779B97F4A7C15L, (h * 0x100000001B3L) | 1L);
    }

    DemoCluster cluster() { return cluster; }

    List<DemoInfoBase> bases() { return bases; }

    List<ISessionInfo> sessions() { return sessions; }

    List<DemoConnectionShort> connections() { return connections; }
}
