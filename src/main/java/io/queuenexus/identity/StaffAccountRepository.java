package io.queuenexus.identity;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

interface StaffAccountRepository extends JpaRepository<StaffAccount, UUID> {
    @EntityGraph(attributePaths = "roles")
    Optional<StaffAccount> findByEstablishmentIdAndUsername(UUID establishmentId, String username);

    @EntityGraph(attributePaths = "roles")
    Optional<StaffAccount> findById(UUID id);
}
