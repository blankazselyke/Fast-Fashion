package hu.bme.fastfashion.data.repository;

import hu.bme.fastfashion.data.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
    Optional<User> findByUuid(String uuid);
    boolean existsByUsername(String username);
}
