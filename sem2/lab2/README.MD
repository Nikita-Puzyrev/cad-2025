# Отчёт о лабораторной работе 2. Spring MVC

## Цель работы

Получить практические навыки работы с Spring MVC: разработать веб-приложение для управления задачами (to-do list) с разделением на модель, представление и контроллер. Дополнительное задание (вариант 5): добавить поиск по заметкам.

## Выполнение работы

### 1. Создание проекта

Проект создан в Spring Initializr: Maven, Java 21, Spring Boot 4.1.1, зависимости Spring Web и Thymeleaf.

### 2. Структура приложения

```
com.example.demo
├── DemoApplication   — точка входа
├── Task              — модель задачи
├── TaskRepository    — хранение задач в памяти
├── TaskService       — бизнес-логика
└── TaskController    — обработка HTTP-запросов
resources/templates
└── index.html        — представление (Thymeleaf)
```

### 3. Модель Task

Поля: `id`, `title`, `description`, `completed`. Идентификатор генерируется статическим счётчиком в синхронизированном методе `generateId()`. Пустой конструктор нужен для привязки данных формы через `@ModelAttribute`.

### 4. Слои приложения

`TaskRepository` (`@Repository`) хранит задачи в памяти в `CopyOnWriteArrayList` и предоставляет методы добавления, получения, поиска по id и удаления.

`TaskService` (`@Service`) получает репозиторий через конструктор и содержит логику работы с задачами, в том числе смену статуса и поиск.

`TaskController` (`@Controller`) обращается только к сервису:

| Метод | URL | Описание |
|---|---|---|
| GET | `/` | Список задач |
| GET | `/search?query=...` | Поиск задач |
| POST | `/addTask` | Добавление задачи |
| GET | `/deleteTask/{id}` | Удаление задачи |
| POST | `/updateTask/{id}` | Отметка о выполнении |

После операций изменения контроллер возвращает `redirect:/`, чтобы пользователь увидел обновлённый список.

### 5. Дополнительное задание — поиск по заметкам

Поиск выполняется по названию и описанию задачи без учёта регистра:

```java
public List<Task> searchTasks(String query) {
    if (query == null || query.isBlank()) {
        return getAllTasks();
    }
    String text = query.strip().toLowerCase(Locale.ROOT);
    List<Task> result = new ArrayList<>();
    for (Task task : taskRepository.getAllTasks()) {
        if (contains(task.getTitle(), text) || contains(task.getDescription(), text)) {
            result.add(task);
        }
    }
    return result;
}
```

Результат отображается тем же шаблоном `index.html`, в модель дополнительно передаётся строка запроса:

```java
@GetMapping("/search")
public String search(@RequestParam(required = false) String query, Model model) {
    model.addAttribute("tasks", taskService.searchTasks(query));
    model.addAttribute("query", query);
    return "index";
}
```

### 6. Представление index.html

На странице добавлена форма поиска (GET-запрос на `/search`). Если поиск выполнен, поле сохраняет введённый текст, выводится количество найденных задач и ссылка «Reset» для возврата к полному списку:

```html
<form th:action="@{/search}" method="get">
    <input type="text" name="query" th:value="${query}" placeholder="Поиск по задачам">
    <button type="submit">Search</button>
    <a th:href="@{/}" th:if="${query != null}">Reset</a>
</form>

<p th:if="${query != null}" th:text="'Найдено задач: ' + ${tasks.size()}"></p>
```

### 7. Проверка работы

Добавлены задачи «Учеба — Сделать лабу по Spring», «Покупки — Купить молоко», «Работа — Отчет по SPRING MVC».

| Запрос | Результат |
|---|---|
| `spring` | 2 задачи: «Учеба», «Работа» (регистр не учитывается) |
| `МОЛОКО` | 1 задача: «Покупки» |
| `xyz` | Найдено задач: 0 |

## UML-диаграмма классов

```mermaid
classDiagram
    class Task {
        -Long id
        -String title
        -String description
        -boolean completed
    }
    class TaskRepository {
        -List~Task~ taskList
        +addTask(Task)
        +getAllTasks() List~Task~
        +getTaskById(Long) Task
        +deleteTask(Long)
    }
    class TaskService {
        +addTask(Task)
        +getAllTasks() List~Task~
        +deleteTask(Long)
        +updateStatus(Long, boolean)
        +searchTasks(String) List~Task~
    }
    class TaskController {
        +index(Model) String
        +search(String, Model) String
        +addTask(Task) String
        +deleteTask(Long) String
        +updateTask(Long, boolean) String
    }
    TaskController --> TaskService
    TaskService --> TaskRepository
    TaskRepository "1" --> "many" Task
```

## Выводы

Spring MVC разделяет приложение на модель, представление и контроллер, а Spring Boot настраивает Thymeleaf автоматически — достаточно положить шаблон в `templates`. Вынос логики в сервис и репозиторий упрощает доработку: поиск добавлен одним методом сервиса и одним обработчиком, а для вывода результатов повторно используется существующий шаблон.
