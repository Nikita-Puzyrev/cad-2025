# Отчёт о лабораторной работе 3. Spring Security

## Цель работы

Получить практические навыки работы с Spring Security: добавить аутентификацию в приложение из лабораторной работы 2 и разграничить доступ по ролям. Дополнительное задание: добавить роль, которая использует функционал из прошлой работы (поиск по заметкам).

## Выполнение работы

### 1. Зависимости

К проекту лабораторной работы 2 добавлены:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
<dependency>
    <groupId>org.thymeleaf.extras</groupId>
    <artifactId>thymeleaf-extras-springsecurity6</artifactId>
</dependency>
```

После подключения стартера все страницы требуют входа — неавторизованный пользователь перенаправляется на `/login`.

### 2. SecurityConfig

Пользователи хранятся в `InMemoryUserDetailsManager`. Префикс `{noop}` означает, что пароль хранится без хеширования.

```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public InMemoryUserDetailsManager userDetailsService() {
        UserDetails user = User.withUsername("user")
                .password("{noop}password")
                .roles("USER")
                .build();
        ...
        return new InMemoryUserDetailsManager(user, moderator, analyst);
    }
}
```

В Spring Security 6+ аннотация `@EnableGlobalMethodSecurity` из методички удалена, вместо неё используется `@EnableMethodSecurity` — она по умолчанию включает `@PreAuthorize`.

### 3. Роли и права доступа

Дополнительно к `USER` и `MODERATOR` добавлена роль `ANALYST` — она работает с поиском задач, но не может их изменять.

| Логин | Пароль | Роль | Просмотр | Добавление | Поиск | Изменение / удаление |
|---|---|---|---|---|---|---|
| `user` | `password` | USER | + | + | − | − |
| `moderator` | `password` | MODERATOR | + | + | + | + |
| `analyst` | `password` | ANALYST | + | − | + | − |

### 4. Ограничение доступа к методам контроллера

```java
@PreAuthorize("hasAnyRole('MODERATOR', 'ANALYST')")
@GetMapping("/search")
public String search(@RequestParam(required = false) String query, Model model) { ... }

@PreAuthorize("hasAnyRole('USER', 'MODERATOR')")
@PostMapping("/addTask")
public String addTask(@ModelAttribute Task task) { ... }

@PreAuthorize("hasRole('MODERATOR')")
@PostMapping("/deleteTask/{id}")
public String deleteTask(@PathVariable Long id) { ... }

@PreAuthorize("hasRole('MODERATOR')")
@PostMapping("/updateTask/{id}")
public String updateTask(@PathVariable Long id, @RequestParam boolean completed) { ... }
```

При попытке вызвать метод без нужной роли сервер возвращает 403 Forbidden.

### 5. Изменения в index.html

С помощью `thymeleaf-extras-springsecurity6` на странице выводится имя и роль пользователя. Формы поиска и добавления показываются согласно правам, а кнопки удаления и смены статуса видит только модератор.

```html
<b sec:authentication="name"></b>
<span sec:authentication="principal.authorities"></span>

<form th:action="@{/search}" method="get" sec:authorize="hasAnyRole('MODERATOR', 'ANALYST')">
<div sec:authorize="hasAnyRole('USER', 'MODERATOR')">
```

Выход, удаление и смена статуса выполняются через POST. Thymeleaf добавляет CSRF-токен в формы с `th:action`.

### 6. Проверка работы

| Действие | user | moderator | analyst |
|---|---|---|---|
| Добавить задачу | 302 (успешно) | 302 | 403 |
| Поиск `/search?query=spring` | 403 | 200 | 200 |
| Изменить статус | 403 | 302 | 403 |
| Удалить задачу | 403 | 302 | 403 |

Пользователь `analyst` нашёл по запросу «ЛАБА» задачу «Учеба — Лаба по Spring», добавленную пользователем `user`. У `user` на странице нет формы поиска, у `analyst` — формы добавления.

## UML-диаграмма классов

```mermaid
classDiagram
    class SecurityConfig {
        +userDetailsService() InMemoryUserDetailsManager
    }
    class TaskController {
        +index(Model) String
        +search(String, Model) String
        +addTask(Task) String
        +deleteTask(Long) String
        +updateTask(Long, boolean) String
    }
    class TaskService {
        +addTask(Task)
        +getAllTasks() List~Task~
        +deleteTask(Long)
        +updateStatus(Long, boolean)
        +searchTasks(String) List~Task~
    }
    class TaskRepository
    class Task {
        -Long id
        -String title
        -String description
        -boolean completed
    }
    TaskController --> TaskService
    TaskService --> TaskRepository
    TaskRepository "1" --> "many" Task
    SecurityConfig ..> TaskController : protects
```

## Выводы

Spring Security подключается одним стартером и сразу закрывает приложение формой входа. `@PreAuthorize` позволяет описывать права прямо на методах контроллера, а `sec:authorize` в шаблоне скрывает недоступные элементы интерфейса. Новая роль добавляется без изменения бизнес-логики — достаточно создать пользователя и указать роль в выражениях доступа.
