package ru.bsuedu.cad.lab;

import jakarta.servlet.http.HttpServletRequest;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping(path = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
public class TasksApi {
    private final TaskService tasks;
    private final LoginAuditService audit;
    private final LoginHistoryRepository logins;
    private final TaskHistoryRepository changes;

    public TasksApi(TaskService tasks, LoginAuditService audit, LoginHistoryRepository logins,
                    TaskHistoryRepository changes) {
        this.tasks = tasks;
        this.audit = audit;
        this.logins = logins;
        this.changes = changes;
    }

    @GetMapping("/csrf")
    public Token csrf(CsrfToken token) {
        return new Token(token.getHeaderName(), token.getToken());
    }

    @PostMapping("/sign-in")
    public Account signIn(Principal user, HttpServletRequest request) {
        audit.record(user.getName(), request.getRemoteAddr());
        return new Account(user.getName(), request.isUserInRole("MODERATOR"));
    }

    @GetMapping
    public List<TaskData> list() {
        return tasks.findAll().stream().map(TaskData::from).toList();
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public TaskData add(@RequestBody TaskDraft draft, Principal user) {
        if (!draft.isValid()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, TaskDraft.ERROR);
        }
        return TaskData.from(tasks.add(draft.title(), draft.description(), draft.priority(), draft.category(), user.getName()));
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        tasks.delete(id);
    }

    @PreAuthorize("hasRole('MODERATOR')")
    @GetMapping("/history")
    public AuditData history() {
        return new AuditData(
                changes.findTop50ByOrderByIdDesc().stream().map(entry -> new ChangeData(entry.getTaskId(),
                        entry.getChangedAt().toString(), entry.getOldState(), entry.getNewState())).toList(),
                logins.findTop50ByOrderByIdDesc().stream().map(entry -> new LoginData(entry.getUser().getUsername(),
                        entry.getLoggedAt().toString(), entry.getIpAddress())).toList());
    }

    public record Token(String headerName, String token) { }

    public record Account(String username, boolean moderator) { }

    public record SubTaskData(long id, String description, boolean completed) { }

    public record TaskData(long id, String title, String description, boolean completed, String createdAt,
                           Priority priority, String category, String author, List<SubTaskData> subTasks) {
        private static TaskData from(Task task) {
            return new TaskData(task.getId(), task.getTitle(), task.getDescription(), task.isCompleted(),
                    task.getCreatedAt().toString(), task.getPriority(), task.getCategory(), task.getCreatedBy().getUsername(),
                    task.getSubTasks().stream().map(step -> new SubTaskData(step.getId(), step.getDescription(),
                            step.isCompleted())).toList());
        }
    }

    public record ChangeData(long taskId, String changedAt, String oldState, String newState) { }

    public record LoginData(String username, String loggedAt, String ipAddress) { }

    public record AuditData(List<ChangeData> changes, List<LoginData> logins) { }
}
