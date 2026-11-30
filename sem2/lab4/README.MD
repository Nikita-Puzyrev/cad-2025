# Отчёт о лабораторной работе 4. Взаимодействие Spring и PostgreSQL

## Цель работы

Получить практические навыки работы с Spring Data JPA: перевести хранение задач из памяти приложения в базу данных PostgreSQL. Дополнительное задание (вариант 5): создать таблицу TaskHistory, которая хранит историю изменений каждой задачи (ID, дата изменения, старое и новое состояние задачи, ID задачи).

## Выполнение работы

### 1. База данных

Для запуска нужна база PostgreSQL `todo_db`. Её можно создать в pgAdmin 4 или командой `CREATE DATABASE todo_db;`. Таблицы создаёт Hibernate при запуске приложения.

### 2. Зависимости и настройки

К проекту лабораторной работы 3 добавлены `spring-boot-starter-data-jpa` и драйвер `org.postgresql:postgresql` (scope `runtime`).

`application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/todo_db
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

Если у локального PostgreSQL другие реквизиты, перед запуском укажите их в `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` и `SPRING_DATASOURCE_PASSWORD`. Команда запуска в PowerShell — `.\mvnw.cmd spring-boot:run`.

### 3. Сущность Task

Класс `Task` стал JPA-сущностью, хранится в таблице `tasks`. Идентификатор генерирует база данных (`GenerationType.IDENTITY`). Метод `getState()` возвращает строковое представление задачи, которое записывается в историю.

```java
@Entity
@Table(name = "tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String description;

    private boolean completed;

    public String getState() {
        return title + " | " + description + " | " + (completed ? "Completed" : "Pending");
    }
}
```

### 4. Дополнительное задание — таблица TaskHistory

```java
@Entity
@Table(name = "task_history")
public class TaskHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "changed_at", nullable = false)
    private LocalDateTime changedAt;

    @Column(name = "old_state", length = 1024)
    private String oldState;

    @Column(name = "new_state", length = 1024)
    private String newState;

    @ManyToOne(optional = false)
    @JoinColumn(name = "task_id")
    private Task task;
}
```

Связь «многие к одному»: у задачи может быть много записей истории. Hibernate создал внешний ключ `task_id → tasks(id)`.

Структура таблицы:

| Столбец | Тип |
|---|---|
| id | bigint, identity, PK |
| changed_at | timestamp, not null |
| old_state | varchar(1024) |
| new_state | varchar(1024) |
| task_id | bigint, not null, FK |

### 5. Репозитории

```java
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findAllByOrderByIdAsc();
    List<Task> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrderByIdAsc(String title, String description);
}

public interface TaskHistoryRepository extends JpaRepository<TaskHistory, Long> {
    List<TaskHistory> findByTaskIdOrderByChangedAtDesc(Long taskId);
    void deleteByTaskId(Long taskId);
}
```

Поиск из лабораторной работы 2 теперь выполняется запросом к БД — Spring Data строит его по имени метода.

### 6. Запись истории в TaskService

Операции выполняются в транзакции (`@Transactional`): задача и запись истории сохраняются вместе.

- при создании задачи пишется запись со старым состоянием `null`;
- при смене статуса — старое и новое состояние (если состояние действительно изменилось);
- при удалении задачи сначала удаляется её история, затем сама задача.

```java
@Transactional
public void updateStatus(Long id, boolean completed) {
    Task task = getTask(id);
    if (task.isCompleted() != completed) {
        String oldState = task.getState();
        task.setCompleted(completed);
        historyRepository.save(new TaskHistory(task, oldState, task.getState()));
    }
}
```

### 7. Просмотр истории

Страница `/history/{id}` (шаблон `history.html`) показывает историю ролям `MODERATOR` и `ANALYST`. Модератор может удалить задачу или переключить её статус в обе стороны (Mark as Completed / Mark as Pending).

### 8. Проверка работы

Задача «Учеба» создана пользователем `user`, затем модератор дважды сменил её статус. Пользователь `user` при попытке открыть историю получил 403.

Данные в таблице `task_history`:

```
 id |         changed_at         |            old_state              |            new_state              | task_id
----+----------------------------+-----------------------------------+-----------------------------------+---------
  1 | 2026-10-22 21:16:27.279816 |                                   | Учеба | Лаба по Spring | Pending   |       1
  3 | 2026-10-22 21:16:27.705955 | Учеба | Лаба по Spring | Pending   | Учеба | Лаба по Spring | Completed |       1
  4 | 2026-10-22 21:16:27.840242 | Учеба | Лаба по Spring | Completed | Учеба | Лаба по Spring | Pending   |       1
```

Запись с id = 2 относилась к задаче «Работа» и была удалена вместе с ней.

## UML-диаграмма классов

```mermaid
classDiagram
    class Task {
        -Long id
        -String title
        -String description
        -boolean completed
        +getState() String
    }
    class TaskHistory {
        -Long id
        -LocalDateTime changedAt
        -String oldState
        -String newState
        -Task task
    }
    class TaskRepository {
        +findAllByOrderByIdAsc() List~Task~
        +findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrderByIdAsc(String, String) List~Task~
    }
    class TaskHistoryRepository {
        +findByTaskIdOrderByChangedAtDesc(Long) List~TaskHistory~
        +deleteByTaskId(Long)
    }
    class TaskService {
        +getAllTasks() List~Task~
        +searchTasks(String) List~Task~
        +getHistory(Long) List~TaskHistory~
        +addTask(Task)
        +updateStatus(Long, boolean)
        +deleteTask(Long)
    }
    class TaskController {
        +index(Model) String
        +search(String, Model) String
        +history(Long, Model) String
        +addTask(Task) String
        +deleteTask(Long) String
        +updateTask(Long, boolean) String
    }
    class SecurityConfig

    Task "1" <-- "many" TaskHistory : task_id
    TaskRepository ..> Task
    TaskHistoryRepository ..> TaskHistory
    TaskService --> TaskRepository
    TaskService --> TaskHistoryRepository
    TaskController --> TaskService
```

## Выводы

Spring Data JPA убирает необходимость писать SQL: таблицы создаются Hibernate по аннотациям, а репозитории сводятся к интерфейсам, запросы для которых строятся по именам методов. Связь `@ManyToOne` автоматически превращается во внешний ключ. `@Transactional` гарантирует, что изменение задачи и запись в истории сохраняются вместе или не сохраняются вовсе.
