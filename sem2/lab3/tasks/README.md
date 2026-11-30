# Лабораторная работа 3 — Spring Security

## Цель работы

Добавить авторизацию и разграничение прав доступа в приложение To-Do List из лабораторной работы 2 с помощью Spring Security.

## Реализовано

- добавлены зависимости Spring Security;
- настроена авторизация через форму входа;
- добавлена явная страница `/login`, в том числе корректное отображение после выхода;
- пользователи хранятся в памяти приложения;
- роли `USER`, `MODERATOR`, `ADMIN` и `AUDITOR`;
- `USER` может просматривать список и добавлять задачи;
- `MODERATOR` может дополнительно отмечать задачи выполненными и удалять их;
- `ADMIN` имеет права `ADMIN` и `MODERATOR`;
- `AUDITOR` имеет права только на просмотр и добавление задач;
- изменение и удаление защищены одновременно правилами URL и `@PreAuthorize`;
- POST-формы содержат CSRF-токен;
- дополнительное задание выполнено: добавлены роли `ADMIN` и `AUDITOR`;
- добавлены тесты сервисного слоя.

## Учётные записи

|    Логин    |   Пароль   |         Роли         |
|-------------|------------|----------------------|
|   `user`    | `password` | `USER`               |
| `moderator` | `password` | `MODERATOR`          |
|   `admin`   | `password` | `ADMIN`, `MODERATOR` |
|  `auditor`  | `password` | `AUDITOR`            |

Пароли используются только для учебного примера. В реальном приложении они должны храниться безопасно и не находиться в исходном коде.

## Структура проекта

```text
tasks/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/ru/bsuedu/sem2/lab3/
    │   │   ├── Lab3Application.java
    │   │   ├── config/SecurityConfig.java
    │   │   ├── controller/TaskController.java
    │   │   ├── model/Task.java
    │   │   ├── repository/TaskRepository.java
    │   │   └── service/TaskService.java
    │   └── resources/templates/index.html
    └── test/java/ru/bsuedu/sem2/lab3/TaskServiceTest.java
```

## Запуск

Из каталога `sem2/lab3/tasks` выполнить:

```bash
mvn clean test
mvn spring-boot:run
```

Открыть в браузере:

```text
http://localhost:8080/
```

## Проверка прав

1. Войти как `user/password`: список и добавление доступны, кнопки изменения и удаления отсутствуют.

![alt text](image.png)

![alt text](image-1.png)

2. Войти как `moderator/password`: доступны изменение статуса и удаление.

![alt text](image-3.png)

3. Войти как `admin/password`: доступны права модератора.

![alt text](image-5.png)

4. Войти как `auditor/password`: доступен только просмотр и добавление задач.

![alt text](image-6.png)

## Вывод

В приложение добавлены аутентификация, роли и авторизация на уровне URL и методов. Изменение состояния задач разрешено модератору и администратору, а пользователь и аудитор могут работать только с доступными операциями просмотра и добавления.
