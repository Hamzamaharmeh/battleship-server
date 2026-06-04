package hamza.maharmeh.repository;

import hamza.maharmeh.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,String> {
    @Query(value = "Select * from users where username= :u", nativeQuery = true)
    Optional<User> findByUsername(@Param("u") String username);

    boolean existsByUsername(String username);

}
