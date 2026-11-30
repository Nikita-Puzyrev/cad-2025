package ru.bsuedu.cad.lab;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoginHistoryRepository extends JpaRepository<LoginHistory, Long> {
    @EntityGraph(attributePaths = "user")
    List<LoginHistory> findTop50ByOrderByIdDesc();
}
