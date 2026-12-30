package ResumeForge.backend.Repository;

import java.util.Optional;

import ResumeForge.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

    public interface UserRepository extends JpaRepository<User, Long> {
        Optional<User> findByEmail(String email);
        boolean existsByEmail(String email);
    }

