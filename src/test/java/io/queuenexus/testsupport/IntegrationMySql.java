package io.queuenexus.testsupport;

import java.util.List;
import java.util.UUID;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

public final class IntegrationMySql {
    private static final DockerImageName IMAGE = DockerImageName.parse(
            "mysql@sha256:dda33f32f0a2dce4cdbf3ffc3ea4db2a99d8f3fa4f22ad41986995f5b9fa46e5");

    private IntegrationMySql() { }

    public static MySQLContainer create() {
        String network = System.getenv("QUEUENEXUS_IT_PRIVATE_NETWORK");
        if (network != null && !network.matches("qn35b-[0-9]+")) {
            throw new IllegalArgumentException("Expected a dedicated QueueNexus integration network");
        }
        String alias = network == null ? null : network + "-test-" + UUID.randomUUID().toString().substring(0, 8);
        return new MySQLContainer(IMAGE) {
            @Override protected void configure() {
                super.configure();
                if (network != null) {
                    setExposedPorts(List.of());
                    withNetworkMode(network);
                    withLabel("queuenexus.it.network", network);
                    withCreateContainerCmdModifier(command -> command.withName(alias)
                            .getHostConfig().withMemory(1073741824L));
                }
            }

            @Override public String getJdbcUrl() {
                if (network != null) return "jdbc:mysql://" + alias + ":3306/" + getDatabaseName() + "?connectionTimeZone=UTC";
                String url=super.getJdbcUrl();
                return url + (url.contains("?") ? "&" : "?") + "connectionTimeZone=UTC";
            }
        };
    }
}
