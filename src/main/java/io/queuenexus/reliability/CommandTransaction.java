package io.queuenexus.reliability;

import static io.queuenexus.shared.BinaryUuid.bytes;

import io.queuenexus.shared.BusinessProblem;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

@Component
public class CommandTransaction {
    private final JdbcTemplate jdbc;
    private final Clock clock;
    private final TransactionTemplate transactions;

    public CommandTransaction(JdbcTemplate jdbc, Clock clock, PlatformTransactionManager manager) {
        this.jdbc = jdbc;
        this.clock = clock;
        transactions = new TransactionTemplate(manager);
        transactions.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    public <T> T execute(UUID establishment, Function<Instant, T> command) {
        return execute(establishment, () -> null, (now, unused) -> command.apply(now));
    }

    public <P, T> T execute(UUID establishment, Supplier<P> prepare, BiFunction<Instant, P, T> command) {
        for (int attempt = 1; ; attempt++) {
            P preparation = prepare.get();
            try {
                return transactions.execute(status -> {
                    if (jdbc.query("SELECT est_id FROM est_coordination WHERE est_id = ? FOR UPDATE",
                            (rs, row) -> rs.getBytes(1), bytes(establishment)).isEmpty()) {
                        throw BusinessProblem.missing();
                    }
                    return command.apply(clock.instant().truncatedTo(ChronoUnit.MICROS), preparation);
                });
            } catch (DataAccessException failure) {
                if (!retryable(failure) || attempt == 3) {
                    throw failure;
                }
            }
        }
    }

    public static boolean retryable(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sql && (sql.getErrorCode() == 1205 || sql.getErrorCode() == 1213)) {
                return true;
            }
        }
        return false;
    }
}
