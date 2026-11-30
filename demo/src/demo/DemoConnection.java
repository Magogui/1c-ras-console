package demo;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com._1c.v8.ibis.admin.IAgentAdminConnection;
import com._1c.v8.ibis.admin.IClusterInfo;
import com._1c.v8.ibis.admin.IInfoBaseInfoShort;
import com._1c.v8.ibis.admin.ISessionInfo;

import ru.rasconsole.config.ServerConfig;

/**
 * Демонстрационный «сервер RAS» без сети: отдаёт два кластера с базами и сеансами.
 * Нужен для проверки интерфейса и скриншотов, когда живого сервера 1С нет.
 */
final class DemoConnection implements IAgentAdminConnection {

    private final DemoCluster cluster;
    private final List<DemoInfoBase> bases;
    private final List<ISessionInfo> sessions;
    private final List<DemoConnectionShort> connections;

    DemoConnection(ServerConfig cfg) {
        DemoData data = DemoData.forServer(cfg.host());
        this.cluster = data.cluster();
        this.bases = data.bases();
        this.sessions = data.sessions();
        this.connections = data.connections();
    }

    @Override public List<com._1c.v8.ibis.admin.IInfoBaseConnectionShort> getConnectionsShort(UUID clusterId) {
        return new ArrayList<>(connections);
    }

    @Override public void authenticateAgent(String user, String password) { }
    @Override public void authenticate(UUID clusterId, String user, String password) { }
    @Override public void addAuthentication(UUID clusterId, String user, String password) { }
    @Override public String getAgentVersion() { return "8.3.27.1989"; }
    @Override public List<IClusterInfo> getClusters() { return List.of(cluster); }
    @Override public IClusterInfo getClusterInfo(UUID clusterId) { return cluster; }

    @Override public List<IInfoBaseInfoShort> getInfoBasesShort(UUID clusterId) {
        return new ArrayList<>(bases);
    }

    @Override public List<com._1c.v8.ibis.admin.IInfoBaseInfo> getInfoBases(UUID clusterId) {
        return List.of();
    }

    @Override public List<ISessionInfo> getSessions(UUID clusterId) {
        return new ArrayList<>(sessions);
    }

    @Override public List<ISessionInfo> getInfoBaseSessions(UUID clusterId, UUID infoBaseId) {
        List<ISessionInfo> r = new ArrayList<>();
        for (ISessionInfo s : sessions) if (infoBaseId.equals(s.getInfoBaseId())) r.add(s);
        return r;
    }

    @Override public java.util.List<com._1c.v8.ibis.admin.IRegUserInfo> getAgentAdmins() { return java.util.List.of(); }
    @Override public java.util.List<com._1c.v8.ibis.admin.IRegUserInfo> getClusterAdmins(java.util.UUID p0) { return java.util.List.of(); }
    @Override public void regAgentAdmin(com._1c.v8.ibis.admin.IRegUserInfo p0) {  }
    @Override public void regClusterAdmin(java.util.UUID p0, com._1c.v8.ibis.admin.IRegUserInfo p1) {  }
    @Override public void unregAgentAdmin(java.lang.String p0) {  }
    @Override public void unregClusterAdmin(java.util.UUID p0, java.lang.String p1) {  }
    @Override public java.util.UUID regCluster(com._1c.v8.ibis.admin.IClusterInfo p0) { return null; }
    @Override public void unregCluster(java.util.UUID p0) {  }
    @Override public java.util.List<com._1c.v8.ibis.admin.IClusterManagerInfo> getClusterManagers(java.util.UUID p0) { return java.util.List.of(); }
    @Override public com._1c.v8.ibis.admin.IClusterManagerInfo getClusterManagerInfo(java.util.UUID p0, java.util.UUID p1) { throw new UnsupportedOperationException("demo"); }
    @Override public java.util.List<com._1c.v8.ibis.admin.IWorkingServerInfo> getWorkingServers(java.util.UUID p0) { return java.util.List.of(); }
    @Override public com._1c.v8.ibis.admin.IWorkingServerInfo getWorkingServerInfo(java.util.UUID p0, java.util.UUID p1) { throw new UnsupportedOperationException("demo"); }
    @Override public java.util.UUID regWorkingServer(java.util.UUID p0, com._1c.v8.ibis.admin.IWorkingServerInfo p1) { return null; }
    @Override public void unregWorkingServer(java.util.UUID p0, java.util.UUID p1) {  }
    @Override public java.util.List<com._1c.v8.ibis.admin.IWorkingProcessInfo> getWorkingProcesses(java.util.UUID p0) { return java.util.List.of(); }
    @Override public com._1c.v8.ibis.admin.IWorkingProcessInfo getWorkingProcessInfo(java.util.UUID p0, java.util.UUID p1) { throw new UnsupportedOperationException("demo"); }
    @Override public java.util.List<com._1c.v8.ibis.admin.IWorkingProcessInfo> getServerWorkingProcesses(java.util.UUID p0, java.util.UUID p1) { return java.util.List.of(); }
    @Override public java.util.List<com._1c.v8.ibis.admin.IClusterServiceInfo> getClusterServices(java.util.UUID p0) { return java.util.List.of(); }
    @Override public java.util.UUID createInfoBase(java.util.UUID p0, com._1c.v8.ibis.admin.IInfoBaseInfo p1, int p2) { return null; }
    @Override public void updateInfoBaseShort(java.util.UUID p0, com._1c.v8.ibis.admin.IInfoBaseInfoShort p1) {  }
    @Override public void updateInfoBase(java.util.UUID p0, com._1c.v8.ibis.admin.IInfoBaseInfo p1) {  }
    @Override public void dropInfoBase(java.util.UUID p0, java.util.UUID p1, int p2) {  }
    @Override public com._1c.v8.ibis.admin.IInfoBaseInfoShort getInfoBaseShortInfo(java.util.UUID p0, java.util.UUID p1) { throw new UnsupportedOperationException("demo"); }
    @Override public com._1c.v8.ibis.admin.IInfoBaseInfo getInfoBaseInfo(java.util.UUID p0, java.util.UUID p1) { throw new UnsupportedOperationException("demo"); }
    @Override public java.util.List<com._1c.v8.ibis.admin.IInfoBaseConnectionShort> getInfoBaseConnectionsShort(java.util.UUID p0, java.util.UUID p1) { return java.util.List.of(); }
    @Override public com._1c.v8.ibis.admin.IInfoBaseConnectionShort getConnectionInfoShort(java.util.UUID p0, java.util.UUID p1) { throw new UnsupportedOperationException("demo"); }
    @Override public java.util.List<com._1c.v8.ibis.admin.IInfoBaseConnectionInfo> getInfoBaseConnections(java.util.UUID p0, java.util.UUID p1, java.util.UUID p2) { return java.util.List.of(); }
    @Override public void disconnect(java.util.UUID p0, java.util.UUID p1, java.util.UUID p2) {  }
    @Override public com._1c.v8.ibis.admin.ISessionInfo getSessionInfo(java.util.UUID p0, java.util.UUID p1) { throw new UnsupportedOperationException("demo"); }
    /** Что демо-сервер «сделал» — проверяется тестами demo.ScanTest. */
    static final List<String> CALLS = new java.util.concurrent.CopyOnWriteArrayList<>();

    @Override public void terminateSession(UUID clusterId, UUID sessionId) {
        CALLS.add("terminate " + sessionId);
    }

    @Override public void terminateSession(UUID clusterId, UUID sessionId, String message) {
        CALLS.add("terminate " + sessionId + " «" + message + "»");
    }
    @Override public java.util.List<com._1c.v8.ibis.admin.IObjectLockInfo> getLocks(java.util.UUID p0) { return java.util.List.of(); }
    @Override public java.util.List<com._1c.v8.ibis.admin.IObjectLockInfo> getInfoBaseLocks(java.util.UUID p0, java.util.UUID p1) { return java.util.List.of(); }
    @Override public java.util.List<com._1c.v8.ibis.admin.IObjectLockInfo> getConnectionLocks(java.util.UUID p0, java.util.UUID p1) { return java.util.List.of(); }
    @Override public java.util.List<com._1c.v8.ibis.admin.IObjectLockInfo> getSessionLocks(java.util.UUID p0, java.util.UUID p1, java.util.UUID p2) { return java.util.List.of(); }
    @Override public void applyAssignmentRules(java.util.UUID p0, int p1) {  }
    @Override public java.util.List<com._1c.v8.ibis.admin.IAssignmentRuleInfo> getAssignmentRules(java.util.UUID p0, java.util.UUID p1) { return java.util.List.of(); }
    @Override public java.util.UUID regAssignmentRule(java.util.UUID p0, java.util.UUID p1, com._1c.v8.ibis.admin.IAssignmentRuleInfo p2, int p3) { return null; }
    @Override public void unregAssignmentRule(java.util.UUID p0, java.util.UUID p1, java.util.UUID p2) {  }
    @Override public com._1c.v8.ibis.admin.IAssignmentRuleInfo getAssignmentRuleInfo(java.util.UUID p0, java.util.UUID p1, java.util.UUID p2) { throw new UnsupportedOperationException("demo"); }
    @Override public java.util.List<com._1c.v8.ibis.admin.ISecurityProfile> getSecurityProfiles(java.util.UUID p0) { return java.util.List.of(); }
    @Override public void createSecurityProfile(java.util.UUID p0, com._1c.v8.ibis.admin.ISecurityProfile p1) {  }
    @Override public void dropSecurityProfile(java.util.UUID p0, java.lang.String p1) {  }
    @Override public java.util.List<com._1c.v8.ibis.admin.ISecurityProfileVirtualDirectory> getSecurityProfileVirtualDirectories(java.util.UUID p0, java.lang.String p1) { return java.util.List.of(); }
    @Override public void createSecurityProfileVirtualDirectory(java.util.UUID p0, com._1c.v8.ibis.admin.ISecurityProfileVirtualDirectory p1) {  }
    @Override public void dropSecurityProfileVirtualDirectory(java.util.UUID p0, java.lang.String p1, java.lang.String p2) {  }
    @Override public java.util.List<com._1c.v8.ibis.admin.ISecurityProfileCOMClass> getSecurityProfileComClasses(java.util.UUID p0, java.lang.String p1) { return java.util.List.of(); }
    @Override public void createSecurityProfileComClass(java.util.UUID p0, com._1c.v8.ibis.admin.ISecurityProfileCOMClass p1) {  }
    @Override public void dropSecurityProfileComClass(java.util.UUID p0, java.lang.String p1, java.lang.String p2) {  }
    @Override public java.util.List<com._1c.v8.ibis.admin.ISecurityProfileAddIn> getSecurityProfileAddIns(java.util.UUID p0, java.lang.String p1) { return java.util.List.of(); }
    @Override public void createSecurityProfileAddIn(java.util.UUID p0, com._1c.v8.ibis.admin.ISecurityProfileAddIn p1) {  }
    @Override public void dropSecurityProfileAddIn(java.util.UUID p0, java.lang.String p1, java.lang.String p2) {  }
    @Override public java.util.List<com._1c.v8.ibis.admin.ISecurityProfileExternalModule> getSecurityProfileUnsafeExternalModules(java.util.UUID p0, java.lang.String p1) { return java.util.List.of(); }
    @Override public void createSecurityProfileUnsafeExternalModule(java.util.UUID p0, com._1c.v8.ibis.admin.ISecurityProfileExternalModule p1) {  }
    @Override public void dropSecurityProfileUnsafeExternalModule(java.util.UUID p0, java.lang.String p1, java.lang.String p2) {  }
    @Override public java.util.List<com._1c.v8.ibis.admin.ISecurityProfileApplication> getSecurityProfileApplications(java.util.UUID p0, java.lang.String p1) { return java.util.List.of(); }
    @Override public void createSecurityProfileApplication(java.util.UUID p0, com._1c.v8.ibis.admin.ISecurityProfileApplication p1) {  }
    @Override public void dropSecurityProfileApplication(java.util.UUID p0, java.lang.String p1, java.lang.String p2) {  }
    @Override public java.util.List<com._1c.v8.ibis.admin.ISecurityProfileInternetResource> getSecurityProfileInternetResources(java.util.UUID p0, java.lang.String p1) { return java.util.List.of(); }
    @Override public void createSecurityProfileInternetResource(java.util.UUID p0, com._1c.v8.ibis.admin.ISecurityProfileInternetResource p1) {  }
    @Override public void dropSecurityProfileInternetResource(java.util.UUID p0, java.lang.String p1, java.lang.String p2) {  }
    @Override public void interruptCurrentServerCall(UUID clusterId, UUID sessionId, String message) {
        CALLS.add("interrupt " + sessionId + " «" + message + "»");
    }
    @Override public java.util.List<com._1c.v8.ibis.admin.IResourceConsumptionCounter> getResourceConsumptionCounters(java.util.UUID p0) { return java.util.List.of(); }
    @Override public com._1c.v8.ibis.admin.IResourceConsumptionCounter getResourceConsumptionCounterInfo(java.util.UUID p0, java.lang.String p1) { throw new UnsupportedOperationException("demo"); }
    @Override public void regResourceConsumptionCounter(java.util.UUID p0, com._1c.v8.ibis.admin.IResourceConsumptionCounter p1) {  }
    @Override public void unregResourceConsumptionCounter(java.util.UUID p0, java.lang.String p1) {  }
    @Override public java.util.List<com._1c.v8.ibis.admin.IResourceConsumptionLimit> getResourceConsumptionLimits(java.util.UUID p0) { return java.util.List.of(); }
    @Override public com._1c.v8.ibis.admin.IResourceConsumptionLimit getResourceConsumptionLimitInfo(java.util.UUID p0, java.lang.String p1) { throw new UnsupportedOperationException("demo"); }
    @Override public void regResourceConsumptionLimit(java.util.UUID p0, com._1c.v8.ibis.admin.IResourceConsumptionLimit p1) {  }
    @Override public void unregResourceConsumptionLimit(java.util.UUID p0, java.lang.String p1) {  }
    @Override public java.util.List<com._1c.v8.ibis.admin.IResourceConsumptionCounterValue> getResourceConsumptionCounterValues(java.util.UUID p0, java.lang.String p1, java.lang.String p2) { return java.util.List.of(); }
    @Override public void clearResourceConsumptionCounterAccumulatedValues(java.util.UUID p0, java.lang.String p1, java.lang.String p2) {  }
    @Override public java.util.List<com._1c.v8.ibis.admin.IResourceConsumptionCounterValue> getResourceConsumptionCounterAccumulatedValues(java.util.UUID p0, java.lang.String p1, java.lang.String p2) { return java.util.List.of(); }
}
