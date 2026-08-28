package za.ac.cput.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import za.ac.cput.domain.User;

import java.util.List;
import java.util.Optional;


@Repository
public interface UserRepository extends JpaRepository<User, String> {

    
    Optional<User> findByUserIdAndPassword(String userId, String password);

    Optional<User> findByEmail(String email);

    List<User> findByZoneId(int zoneId);

    boolean existsByUserId(String userId);

    boolean existsByEmail(String email);
}
