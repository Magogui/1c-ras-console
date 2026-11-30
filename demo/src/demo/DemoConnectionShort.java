package demo;

import java.util.Date;
import java.util.UUID;

import com._1c.v8.ibis.admin.IInfoBaseConnectionShort;

/** Соединение демонстрационного сеанса: номер вместо UUID, чтобы таблицы выглядели как на живом сервере. */
final class DemoConnectionShort implements IInfoBaseConnectionShort {

    private final UUID id;
    private final String app;
    private final Date connectedAt;
    private final int number;
    private final String host;
    private final UUID infoBaseId;
    private final UUID processId;

    DemoConnectionShort(UUID id, String app, Date connectedAt, int number, String host, UUID infoBaseId, UUID processId) {
        this.id = id;
        this.app = app;
        this.connectedAt = connectedAt;
        this.number = number;
        this.host = host;
        this.infoBaseId = infoBaseId;
        this.processId = processId;
    }

    @Override public UUID getInfoBaseConnectionId() { return id; }
    @Override public String getApplication() { return app; }
    @Override public int getBlockedByLs() { return 0; }
    @Override public Date getConnectedAt() { return connectedAt; }
    @Override public int getConnId() { return number; }
    @Override public String getHost() { return host; }
    @Override public UUID getInfoBaseId() { return infoBaseId; }
    @Override public UUID getWorkingProcessId() { return processId; }
    @Override public int getSessionNumber() { return number; }
}
