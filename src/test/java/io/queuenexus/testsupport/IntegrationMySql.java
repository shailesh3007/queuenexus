package io.queuenexus.testsupport;

import java.util.List;
import java.util.UUID;
import com.github.dockerjava.api.model.ExposedPort;
import com.github.dockerjava.api.model.PortBinding;
import com.github.dockerjava.api.model.Ports;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.images.builder.Transferable;
import org.testcontainers.utility.DockerImageName;

public final class IntegrationMySql {
    private static final DockerImageName IMAGE = DockerImageName.parse(
            "mysql@sha256:dda33f32f0a2dce4cdbf3ffc3ea4db2a99d8f3fa4f22ad41986995f5b9fa46e5");
    private static final DockerImageName ORACLE_PROVISIONAL_IMAGE = DockerImageName.parse(
            "container-registry.oracle.com/mysql/community-server@sha256:c01dbe11c31f1a0c417eac202afbfba98b2a6fdbfd023eabe4f50c326f1ff55c")
            .asCompatibleSubstituteFor("mysql");
    private static final String ORACLE_INIT = """
            qn_password="$(cat /var/lib/mysql-files/qn-app-password)"
            [[ "$MYSQL_USER" =~ ^[A-Za-z0-9_]+$ && "$MYSQL_DATABASE" =~ ^[A-Za-z0-9_]+$ && "$qn_password" =~ ^[A-Za-z0-9-]+$ ]] || exit 1
            printf "CREATE USER '%s'@'%%' IDENTIFIED BY '%s';\\nGRANT ALL ON %s.* TO '%s'@'%%';\\n" \
                "$MYSQL_USER" "$qn_password" "$MYSQL_DATABASE" "$MYSQL_USER" | "${mysql[@]}"
            unset qn_password
            """;

    private IntegrationMySql() { }

    public static MySQLContainer create() {
        boolean oracle = "true".equals(System.getenv("QUEUENEXUS_IT_USE_ORACLE_PROVISIONAL"));
        String network = System.getenv("QUEUENEXUS_IT_PRIVATE_NETWORK");
        if (network != null && !network.matches("qn35b-[0-9]+")) {
            throw new IllegalArgumentException("Expected a dedicated QueueNexus integration network");
        }
        String alias = network == null ? null : network + "-test-" + UUID.randomUUID().toString().substring(0, 8);
        MySQLContainer container = new MySQLContainer(oracle ? ORACLE_PROVISIONAL_IMAGE : IMAGE) {
            @Override protected void configure() {
                super.configure();
                if (oracle) {
                    getEnvMap().remove("MYSQL_PASSWORD");
                    getEnvMap().put("MYSQL_ROOT_PASSWORD", "/var/lib/mysql-files/qn-root-password");
                    withCopyToContainer(Transferable.of(UUID.randomUUID().toString(), 0100400),
                            "/var/lib/mysql-files/qn-root-password");
                    withCopyToContainer(Transferable.of(getPassword(), 0100400),
                            "/var/lib/mysql-files/qn-app-password");
                    withCopyToContainer(Transferable.of(ORACLE_INIT, 0100644),
                            "/docker-entrypoint-initdb.d/20-queuenexus-test.sh");
                    withLabel("queuenexus.checkpoint", "prompt40.2");
                    withCreateContainerCmdModifier(command -> {
                        command.getHostConfig().withMemory(1610612736L);
                        if (network == null) {
                            command.getHostConfig().withPortBindings(new PortBinding(
                                    Ports.Binding.bindIp("127.0.0.1"), new ExposedPort(3306)));
                        }
                    });
                }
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
        if (oracle) container.withPassword(UUID.randomUUID().toString());
        return container;
    }
}
