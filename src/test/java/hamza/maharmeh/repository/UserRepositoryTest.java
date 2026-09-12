package hamza.maharmeh.repository;

import hamza.maharmeh.model.User;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
public class UserRepositoryTest {

    @Autowired
    UserRepository userRepository;

    @Autowired
    TestEntityManager entityManager;
    @BeforeEach
    void setUp() {
        User mockUser = new User(null,"test@gmail.com","hamza","a",true,true,true,true,null,null);
        entityManager.persistAndFlush(mockUser);
    }
    @Test
    void testExistsByEmail() {
        assertTrue(userRepository.existsByEmail("test@gmail.com"));
    }

    @Test
    void testFindByEmail() {
        var u = userRepository.findByEmail("test@gmail.com");
        assertTrue(u.isPresent());
        assertEquals("hamza", u.get().getName());
    }
}
