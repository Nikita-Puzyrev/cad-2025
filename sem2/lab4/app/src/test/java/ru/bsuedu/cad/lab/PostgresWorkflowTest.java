package ru.bsuedu.cad.lab;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfEnvironmentVariable(named = "LAB_TEST_DB_URL", matches = ".+")
@SpringBootTest(properties = {"lab.password.user=UserLab3!", "spring.datasource.url=${LAB_TEST_DB_URL}"})
class PostgresWorkflowTest {
    @Autowired private TaskService tasks;
    @Autowired private TaskRepository repository;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private LoginAuditService loginAudit;

    @Test
    void keepsAllEntitiesAndHistoryConsistentAcrossCommittedOperations() {
        String name = "Проверка " + UUID.randomUUID();
        tasks.add(name, "Проверить сроки поставки", Priority.HIGH, "Поставки", "user");
        var task = tasks.findAll().stream().filter(item -> item.getTitle().equals(name)).findFirst().orElseThrow();
        long id = task.getId();
        assertNotNull(task.getCreatedAt());
        assertEquals("user", task.getCreatedBy().getUsername());
        assertEquals("HIGH", jdbc.queryForObject("select priority from tasks where id = ?", String.class, id));

        tasks.addSubTask(id, "Уточнить количество");
        tasks.addSubTask(id, "Уточнить дату");
        var children = tasks.findAll().stream().filter(item -> item.getId() == id).findFirst().orElseThrow().getSubTasks();
        assertEquals(2, children.size());
        tasks.setSubTaskStatus(id, children.get(0).getId(), true);
        tasks.setStatus(id, true);
        assertTrue(repository.findById(id).orElseThrow().isCompleted());
        assertTrue(jdbc.queryForObject("select completed from sub_tasks where id = ?", Boolean.class,
                children.get(0).getId()));
        assertEquals(1L, jdbc.queryForObject("""
                select count(*) from task_history where task_id = ?
                and old_state like '%Статус: Открыта%' and new_state like '%Статус: Выполнена%'
                """, Long.class, id));

        tasks.delete(id);
        assertFalse(repository.existsById(id));
        assertEquals(0L, jdbc.queryForObject("select count(*) from sub_tasks where task_id = ?", Long.class, id));
        assertEquals(6L, jdbc.queryForObject("""
                select count(*) from task_history where task_id = ? and live_task_id is null
                """, Long.class, id));
        assertEquals(1L, jdbc.queryForObject("""
                select count(*) from task_history where task_id = ? and old_state is not null and new_state is null
                """, Long.class, id));

        loginAudit.record("user", "127.0.0.1");
        assertEquals("user", jdbc.queryForObject("""
                select u.username from login_history l join app_users u on u.id = l.user_id
                where l.ip_address = '127.0.0.1' order by l.id desc limit 1
                """, String.class));
    }
}
