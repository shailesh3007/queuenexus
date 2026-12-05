package io.queuenexus.reliability;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.sql.SQLException;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.UncategorizedSQLException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.SimpleTransactionStatus;

class CommandTransactionTest {
    @Test
    void classifiedDeadlocksRetryFreshTransactionsAndOtherErrorsDoNot() {
        var manager = mock(PlatformTransactionManager.class);
        when(manager.getTransaction(any(TransactionDefinition.class))).thenAnswer(invocation -> new SimpleTransactionStatus());
        var jdbc = mock(JdbcTemplate.class);
        when(jdbc.query(anyString(), org.mockito.ArgumentMatchers.<RowMapper<byte[]>>any(), any(byte[].class)))
                .thenReturn(List.of(new byte[16]));
        var command = new CommandTransaction(jdbc, Clock.systemUTC(), manager);
        var attempts = new AtomicInteger();
        var deadlock = new UncategorizedSQLException("lock", "test", new SQLException("test", "40001", 1213));

        String result = command.execute(UUID.randomUUID(), now -> {
            if (attempts.getAndIncrement() < 2) {
                throw deadlock;
            }
            return "committed";
        });
        assertThat(result).isEqualTo("committed");
        verify(manager, times(3)).getTransaction(any(TransactionDefinition.class));
        verify(manager, times(2)).rollback(any());
        verify(manager).commit(any());

        var permanent = new UncategorizedSQLException("test", "test", new SQLException("test", "23000", 1062));
        assertThatThrownBy(() -> command.execute(UUID.randomUUID(), now -> { throw permanent; })).isSameAs(permanent);
        verify(manager, times(4)).getTransaction(any(TransactionDefinition.class));
        assertThatThrownBy(() -> command.execute(UUID.randomUUID(), now -> { throw deadlock; })).isSameAs(deadlock);
        verify(manager, times(7)).getTransaction(any(TransactionDefinition.class));
    }
}
