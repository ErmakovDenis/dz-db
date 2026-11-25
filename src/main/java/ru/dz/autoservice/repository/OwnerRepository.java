package ru.dz.autoservice.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.dz.autoservice.entity.Owner;

public interface OwnerRepository extends JpaRepository<Owner, Long> {

    Optional<Owner> findByPhone(String phone);
}
