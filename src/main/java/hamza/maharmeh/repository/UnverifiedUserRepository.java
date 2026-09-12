package hamza.maharmeh.repository;

import hamza.maharmeh.model.UnverifiedUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UnverifiedUserRepository extends JpaRepository<UnverifiedUser,String> {
    Optional<UnverifiedUser> findByEmail(String email);
    boolean existsByEmail(String email);
}
