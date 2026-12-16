package io.queuenexus.identity;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface StaffAccountRepository extends JpaRepository<StaffAccount, UUID> {
    Optional<StaffAccount> findByEstablishmentIdAndUsername(UUID establishmentId, String username);

    Optional<StaffAccount> findByEstablishmentIdAndId(UUID establishmentId, UUID id);
}
