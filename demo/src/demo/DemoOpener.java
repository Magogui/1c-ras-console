package demo;

import java.util.function.Function;

import com._1c.v8.ibis.admin.IAgentAdminConnection;

import ru.rasconsole.config.ServerConfig;

/** Подменяет сетевое соединение с RAS демонстрационными данными. */
public final class DemoOpener implements Function<ServerConfig, IAgentAdminConnection> {

    @Override
    public IAgentAdminConnection apply(ServerConfig cfg) {
        return new DemoConnection(cfg);
    }
}
