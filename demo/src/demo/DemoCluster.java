package demo;

import java.util.UUID;

import com._1c.v8.ibis.admin.IClusterInfo;

/** Кластер демонстрационного стенда. */
final class DemoCluster implements IClusterInfo {

    private final UUID id;
    private String name;
    private String host;
    private int mainPort;
    private int expirationTimeout;
    private int lifeTimeLimit;
    private int maxMemorySize;
    private int maxMemoryTimeLimit;
    private int securityLevel;
    private int faultTolerance;
    private int loadBalancing;
    private int recyclingErrors;
    private boolean killProblem;
    private boolean killByMemory;

    DemoCluster(UUID id, String name, String host, int mainPort) {
        this.id = id;
        this.name = name;
        this.host = host;
        this.mainPort = mainPort;
    }

    @Override public UUID getClusterId() { return id; }
    @Override public String getName() { return name; }
    @Override public void setName(String v) { name = v; }
    @Override public String getHostName() { return host; }
    @Override public void setHostName(String v) { host = v; }
    @Override public int getMainPort() { return mainPort; }
    @Override public void setMainPort(int v) { mainPort = v; }
    @Override public int getExpirationTimeout() { return expirationTimeout; }
    @Override public void setExpirationTimeout(int v) { expirationTimeout = v; }
    @Override public int getLifeTimeLimit() { return lifeTimeLimit; }
    @Override public void setLifeTimeLimit(int v) { lifeTimeLimit = v; }
    @Override public int getMaxMemorySize() { return maxMemorySize; }
    @Override public void setMaxMemorySize(int v) { maxMemorySize = v; }
    @Override public int getMaxMemoryTimeLimit() { return maxMemoryTimeLimit; }
    @Override public void setMaxMemoryTimeLimit(int v) { maxMemoryTimeLimit = v; }
    @Override public int getSecurityLevel() { return securityLevel; }
    @Override public void setSecurityLevel(int v) { securityLevel = v; }
    @Override public int getSessionFaultToleranceLevel() { return faultTolerance; }
    @Override public void setSessionFaultToleranceLevel(int v) { faultTolerance = v; }
    @Override public int getLoadBalancingMode() { return loadBalancing; }
    @Override public void setLoadBalancingMode(int v) { loadBalancing = v; }
    @Override public int getClusterRecyclingErrorsCountThreshold() { return recyclingErrors; }
    @Override public void setClusterRecyclingErrorsCountThreshold(int v) { recyclingErrors = v; }
    @Override public boolean isClusterRecyclingKillProblemProcesses() { return killProblem; }
    @Override public void setClusterRecyclingKillProblemProcesses(boolean v) { killProblem = v; }
    @Override public boolean isClusterRecyclingKillByMemoryWithDump() { return killByMemory; }
    @Override public void setClusterRecyclingKillByMemoryWithDump(boolean v) { killByMemory = v; }
}
