package demo;

import java.util.Date;
import java.util.UUID;

import com._1c.v8.ibis.admin.ISessionInfo;

/** Сеанс демонстрационного стенда: значения полей задаёт DemoData. */
final class DemoSession implements ISessionInfo {

    UUID sid = UUID.randomUUID();
    int sessionId;
    String user = "";
    String host = "";
    String app = "";
    UUID infoBaseId;
    UUID workingProcessId = UUID.randomUUID();
    UUID connectionId = UUID.randomUUID();
    Date startedAt = new Date();
    Date lastActiveAt = new Date();
    Date dbProcTookAt = new Date(0);
    int durationCurrent;
    int dbProcTook;
    int durationCurrentDbms;
    long durationLast5Min;
    long durationLast5MinDbms;
    int durationAll;
    int durationAllDbms;
    String dbProcInfo = "";
    String serviceName = "";
    long cpuCurrent;
    long cpuLast5Min;
    long cpuAll;
    long memoryCurrent;
    long memoryLast5Min;
    long memoryTotal;
    long readCurrent;
    long readLast5Min;
    long readTotal;
    long writeCurrent;
    long writeLast5Min;
    long writeTotal;
    String clientIp = "";
    int blockedByLs;
    int blockedByDbms;
    boolean hibernate;

    @Override public java.util.UUID getSid() { return sid; }
    @Override public java.lang.String getAppId() { return app; }
    @Override public int getBlockedByDbms() { return blockedByDbms; }
    @Override public int getBlockedByLs() { return blockedByLs; }
    @Override public long getBytesAll() { return 0L; }
    @Override public long getBytesLast5Min() { return 0L; }
    @Override public int getCallsAll() { return 0; }
    @Override public long getCallsLast5Min() { return 0L; }
    @Override public java.util.UUID getConnectionId() { return connectionId; }
    @Override public long getDbmsBytesAll() { return 0L; }
    @Override public long getDbmsBytesLast5Min() { return 0L; }
    @Override public java.lang.String getDbProcInfo() { return dbProcInfo; }
    @Override public int getDbProcTook() { return dbProcTook; }
    @Override public java.util.Date getDbProcTookAt() { return dbProcTookAt; }
    @Override public int getDurationAll() { return durationAll; }
    @Override public int getDurationAllDbms() { return durationAllDbms; }
    @Override public int getDurationCurrent() { return durationCurrent; }
    @Override public int getDurationCurrentDbms() { return durationCurrentDbms; }
    @Override public long getDurationLast5Min() { return durationLast5Min; }
    @Override public long getDurationLast5MinDbms() { return durationLast5MinDbms; }
    @Override public java.lang.String getHost() { return host; }
    @Override public java.util.UUID getInfoBaseId() { return infoBaseId; }
    @Override public java.util.Date getLastActiveAt() { return lastActiveAt; }
    @Override public java.util.List<com._1c.v8.ibis.admin.ILicenseInfo> getLicenses() { return java.util.List.of(); }
    @Override public java.lang.String getLocale() { return ""; }
    @Override public java.util.UUID getWorkingProcessId() { return workingProcessId; }
    @Override public int getSessionId() { return sessionId; }
    @Override public java.util.Date getStartedAt() { return startedAt; }
    @Override public java.lang.String getUserName() { return user; }
    @Override public boolean getHibernate() { return hibernate; }
    @Override public int getPassiveSessionHibernateTime() { return 0; }
    @Override public int getHibernateSessionTerminationTime() { return 0; }
    @Override public long getMemoryCurrent() { return memoryCurrent; }
    @Override public long getMemoryLast5Min() { return memoryLast5Min; }
    @Override public long getMemoryTotal() { return memoryTotal; }
    @Override public long getReadBytesCurrent() { return readCurrent; }
    @Override public long getReadBytesLast5Min() { return readLast5Min; }
    @Override public long getReadBytesTotal() { return readTotal; }
    @Override public long getWriteBytesCurrent() { return writeCurrent; }
    @Override public long getWriteBytesLast5Min() { return writeLast5Min; }
    @Override public long getWriteBytesTotal() { return writeTotal; }
    @Override public int getDurationCurrentService() { return 0; }
    @Override public long getDurationLast5MinService() { return 0L; }
    @Override public int getDurationAllService() { return 0; }
    @Override public java.lang.String getCurrentServiceName() { return serviceName; }
    @Override public long getCpuTimeCurrent() { return cpuCurrent; }
    @Override public long getCpuTimeLast5Min() { return cpuLast5Min; }
    @Override public long getCpuTimeAll() { return cpuAll; }
    @Override public java.lang.String getDataSeparation() { return ""; }
    @Override public java.lang.String getClientIPAddress() { return clientIp; }
}
