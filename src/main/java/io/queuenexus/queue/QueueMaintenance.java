package io.queuenexus.queue;

import io.queuenexus.tenant.Tenants;
import io.queuenexus.shared.BusinessProblem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DataAccessException;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.CannotCreateTransactionException;

@Configuration(proxyBeanMethods = false)
@EnableScheduling
@ConditionalOnProperty(name = "queuenexus.queue.maintenance-enabled", matchIfMissing = true)
class QueueMaintenance {
    private static final Logger LOG = LoggerFactory.getLogger(QueueMaintenance.class);
    private final Tenants tenants;
    private final QueueService service;

    QueueMaintenance(Tenants tenants, QueueService service) {
        this.tenants = tenants;
        this.service = service;
    }

    @Scheduled(fixedDelay = 5000, initialDelay = 5000)
    void reconcile() {
        for (var establishment : tenants.obligationTenants()) {
            try {
                service.reconcileDue(establishment.id());
            } catch (BusinessProblem failure) {
                if (failure.status() != 404) LOG.warn("Queue reconciliation unavailable ({})", failure.code());
            } catch (DataAccessException | CannotCreateTransactionException failure) {
                LOG.warn("Queue reconciliation temporarily unavailable");
            }
        }
    }
}
