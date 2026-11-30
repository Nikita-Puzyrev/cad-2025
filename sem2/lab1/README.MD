# Отчёт о лабораторной работе 1. Введение в Spring Boot

## Цель работы

Получить практические навыки работы с Spring Framework: создать проект Spring Boot и разработать простое REST-приложение для хранения заметок. Дополнительное задание (вариант 5): реализовать получение сообщений, опубликованных после определённой даты и времени.

## Выполнение работы

### 1. Создание проекта

Проект сгенерирован в Spring Initializr (https://start.spring.io/):

- Project: Maven
- Language: Java 21
- Spring Boot: 4.1.1
- Group: `com.example`, Artifact: `demo`
- Dependencies: Spring Web

Класс `DemoApplication` оставлен без изменений — аннотация `@SpringBootApplication` включает автоконфигурацию и сканирование компонентов, `SpringApplication.run()` запускает встроенный Tomcat на порту 8080.

### 2. Структура проекта

```
lab1
├── src/main/java/com/example/demo
│   ├── DemoApplication.java
│   ├── Message.java
│   └── MessageController.java
├── src/main/resources/application.properties
├── src/test/java/com/example/demo/DemoApplicationTests.java
├── mvnw, mvnw.cmd
└── pom.xml
```

### 3. Контроллер MessageController

`@RestController` хранит сообщения в списке и обрабатывает CRUD-запросы:

| Метод | URL | Описание |
|---|---|---|
| GET | `/` | Приветствие `Hello, World!` |
| GET | `/messages` | Список всех сообщений |
| GET | `/messages/after?dateTime=...` | Сообщения, опубликованные после указанного времени |
| POST | `/messages` | Публикация сообщения (тело запроса — текст) |
| PUT | `/messages/{index}` | Изменение сообщения по индексу |
| DELETE | `/messages/{index}` | Удаление сообщения по индексу |

### 4. Дополнительное задание — выборка по дате

У сообщения два поля: `text` и `publishedAt`. Время проставляется при публикации. При редактировании создаётся сообщение с новым текстом и исходным временем. `getMessagesAfter` обрабатывает HTTP-запрос, а `wasPublishedAfter` сравнивает отметки времени.

```java
@PostMapping("/messages")
public synchronized String publishMessage(@RequestBody String message) {
    userMessages.add(new Message(message, LocalDateTime.now()));
    return "Message published successfully!";
}
```

Метод выборки принимает дату в формате ISO (`2026-10-22T20:00:00`). При неверном формате Spring возвращает 400 Bad Request.

```java
@GetMapping("/messages/after")
public synchronized List<Message> getMessagesAfter(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateTime) {
    List<Message> result = new ArrayList<>();
    for (Message message : userMessages) {
        if (message.wasPublishedAfter(dateTime)) {
            result.add(message);
        }
    }
    return result;
}
```

### 5. Проверка работы

Запуск: `./mvnw spring-boot:run`. Запросы выполнялись в PowerShell:

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/messages" -Method Post -Body "first" -ContentType "text/plain"
Invoke-RestMethod -Uri "http://localhost:8080/messages" -Method Post -Body "second" -ContentType "text/plain"
Invoke-RestMethod -Uri "http://localhost:8080/messages"
```

```json
[
  {"text":"first","publishedAt":"2026-10-22T20:42:25.2282631"},
  {"text":"second","publishedAt":"2026-10-22T20:42:28.3354069"}
]
```

Сообщения после 20:42:27:

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/messages/after?dateTime=2026-10-22T20:42:27"
```

```json
[
  {"text":"second","publishedAt":"2026-10-22T20:42:28.3354069"}
]
```

Изменение и удаление:

```
PUT /messages/0     -> Message updated successfully!
DELETE /messages/5  -> Message not found at index 5
```

## UML-диаграмма классов

```mermaid
classDiagram
    class DemoApplication {
        +main(String[] args)
    }
    class Message {
        -String text
        -LocalDateTime publishedAt
        +getText() String
        +getPublishedAt() LocalDateTime
        ~wasPublishedAfter(LocalDateTime) boolean
    }
    class MessageController {
        -List~Message~ userMessages
        +helloWorld() String
        +getAllMessages() List~Message~
        +getMessagesAfter(LocalDateTime) List~Message~
        +publishMessage(String) String
        +updateMessage(int, String) String
        +deleteMessage(int) String
    }
    MessageController "1" --> "many" Message : stores
```

## Выводы

Spring Boot позволяет получить работающее веб-приложение практически без конфигурации: стартер `spring-boot-starter-webmvc` подключает Spring MVC и встроенный Tomcat, а `@RestController` автоматически сериализует ответы в JSON. Для выборки по дате достаточно хранить время публикации в объекте сообщения, а преобразование строки запроса в `LocalDateTime` выполняет аннотация `@DateTimeFormat`.
