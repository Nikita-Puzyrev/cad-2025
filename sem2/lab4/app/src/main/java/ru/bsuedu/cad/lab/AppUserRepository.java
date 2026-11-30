package ru.bsuedu.cad.lab;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByUsername(String username);

    @Modifying
    @Transactional
    @Query(value = """
            insert into app_users (username, email, password_hash, role)
            values (:username, :email, :passwordHash, :role)
            on conflict (username) do nothing
            """, nativeQuery = true)
    void createIfAbsent(@Param("username") String username, @Param("email") String email,
                        @Param("passwordHash") String passwordHash, @Param("role") String role);
}
