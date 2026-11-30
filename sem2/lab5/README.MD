# Отчёт о лабораторной работе 5. Разработка клиента

## Цель работы

Получить практические навыки разработки клиент-серверных приложений: добавить в серверное приложение REST-метод и разработать десктопный клиент на Java Swing, который получает список задач по HTTP с Basic-аутентификацией. Дополнительное задание (вариант 5): улучшить пользовательский интерфейс.

## Выполнение работы

### 1. Структура

```
lab5
├── server   — приложение из лабораторной работы 4 + REST-метод
└── client   — Swing-клиент (Maven, Java 21)
```

### 2. Серверная часть — REST-метод

В `TaskController` добавлен метод, возвращающий задачи в формате JSON. Доступ — для всех трёх ролей:

```java
@PreAuthorize("hasAnyRole('USER', 'MODERATOR', 'ANALYST')")
@GetMapping("/api")
@ResponseBody
public ResponseEntity<List<Task>> getAllTasks() {
    return ResponseEntity.ok(taskService.getAllTasks());
}
```

Так как контроллер помечен `@Controller`, а не `@RestController`, для метода указана `@ResponseBody` — без неё Spring искал бы шаблон. Конфигурация Spring Boot по умолчанию поддерживает HTTP Basic, поэтому клиент может передавать логин и пароль в заголовке `Authorization`.

Проверка через curl:

```
user:password    -> 200 [{"title":"Учеба","description":"Лаба по Spring","completed":false,"id":1,...}, ...]
analyst:password -> 200
user:wrong       -> 401
```

### 3. Клиент — структура

```
com.example.client
├── LoginForm         — окно входа, точка запуска
├── TaskManagerForm   — главное окно со списком задач
├── TaskTableModel    — модель данных для JTable
├── TaskApiClient     — обращение к серверу
└── Task              — модель задачи
```

Для разбора JSON подключена библиотека Jackson (`jackson-databind`) — она заменяет ручной разбор строки из примера, который ломается, если в тексте задачи есть запятая или двоеточие.

### 4. TaskApiClient

Формирует заголовок `Authorization: Basic <base64(login:password)>`, выполняет GET `/api` и преобразует ответ в `List<Task>`. Коды ответа превращаются в понятные сообщения:

```java
if (responseCode == HttpURLConnection.HTTP_UNAUTHORIZED) {
    throw new IOException("Неверный логин или пароль");
}
if (responseCode == HttpURLConnection.HTTP_FORBIDDEN) {
    throw new IOException("Недостаточно прав для просмотра задач");
}
```

### 5. Дополнительное задание — улучшение интерфейса

**Окно входа (LoginForm):**
- компоновка `GridBagLayout` с заголовком и подписями на русском;
- логин и пароль проверяются запросом к серверу до открытия главного окна — при ошибке окно не закрывается, под полями выводится сообщение («Неверный логин или пароль», «Сервер недоступен»);
- вход по клавише Enter (`setDefaultButton`);
- запрос выполняется в `SwingWorker`, поэтому интерфейс не зависает.

**Главное окно (TaskManagerForm):**
- вместо `JList` со строками — таблица `JTable` со столбцами «№», «Название», «Описание», «Статус»;
- статус выделен цветом: «Выполнена» — зелёный, «В работе» — оранжевый;
- в шапке — имя пользователя, кнопки «Обновить» и «Выйти» (возврат к окну входа);
- строка состояния внизу: количество задач, выполненных, в работе и время последнего обновления;
- системный Look and Feel вместо стандартного Metal.

```java
table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setHorizontalAlignment(SwingConstants.CENTER);
        if (!isSelected) {
            setForeground("Выполнена".equals(value) ? DONE_COLOR : PENDING_COLOR);
        }
        setFont(getFont().deriveFont(Font.BOLD));
        return this;
    }
});
```

### 6. Запуск

1. В терминале из каталога `server` запустить `.\mvnw.cmd spring-boot:run`. Нужна БД `todo_db` из лабораторной работы 4.
2. В другом терминале из каталога `client` запустить `.\mvnw.cmd compile exec:java`. Из IDE можно запустить `LoginForm.main()`.

Результат: после входа под `user` / `password` открывается таблица с двумя задачами из БД, внизу — «Всего задач: 2  Выполнено: 1  В работе: 1». При вводе неверного пароля в окне входа появляется сообщение «Неверный логин или пароль».

## UML-диаграмма классов

```mermaid
classDiagram
    class LoginForm {
        -JTextField usernameField
        -JPasswordField passwordField
        -JLabel errorLabel
        -login()
        +main(String[])
    }
    class TaskManagerForm {
        -TaskApiClient client
        -TaskTableModel tableModel
        -JTable table
        -JLabel statusLabel
        -showTasks(List~Task~)
        -loadTasks()
        -logout()
    }
    class TaskTableModel {
        -List~Task~ tasks
        +setTasks(List~Task~)
        +getValueAt(int, int) Object
    }
    class TaskApiClient {
        -String username
        -String authHeader
        +getTasks() List~Task~
    }
    class Task {
        -Long id
        -String title
        -String description
        -boolean completed
    }
    class TaskController {
        +getAllTasks() ResponseEntity
    }

    LoginForm --> TaskApiClient
    LoginForm ..> TaskManagerForm : opens
    TaskManagerForm --> TaskApiClient
    TaskManagerForm --> TaskTableModel
    TaskTableModel --> Task
    TaskApiClient ..> TaskController : GET /api (Basic Auth)
```

## Выводы

Добавив в контроллер метод, возвращающий JSON, сервер можно использовать не только из браузера, но и из любого клиента. HTTP Basic передаёт логин и пароль в каждом запросе, поэтому клиенту не нужна сессия. В Swing длительные операции, такие как сетевые запросы, нужно выполнять вне потока обработки событий (через `SwingWorker`), иначе окно перестаёт отвечать. `JTable` с собственной моделью и рендерером удобнее для табличных данных, чем `JList` со строками.
