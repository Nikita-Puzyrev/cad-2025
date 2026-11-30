# Лабораторная работа 4

## Тема

Разработка Spring-приложения с использованием PostgreSQL и Spring Data JPA.

## Цель работы

Перенести приложение списка задач из лабораторной работы 3 с хранения данных в памяти приложения на постоянное хранение в базе данных PostgreSQL. Научиться подключать PostgreSQL к Spring Boot, описывать таблицу с помощью JPA-сущности и выполнять операции с данными через `JpaRepository`.

## Постановка задачи

Необходимо сохранить функциональность приложения To-Do List из предыдущих лабораторных работ и заменить репозиторий, основанный на коллекции Java, на репозиторий Spring Data JPA. Пользователь должен иметь возможность просматривать и добавлять задачи. Пользователь с ролью `MODERATOR` или `ADMIN` может отмечать задачи выполненными и удалять их.

## Ход работы

### 1. Создание проекта

В каталоге `sem2/lab4/tasks` создан Maven-проект Spring Boot. В [pom.xml](pom.xml) добавлены зависимости для Spring MVC, Thymeleaf, Spring Security, Spring Data JPA, PostgreSQL, H2 и тестирования.

Главный класс приложения находится в [Lab4Application.java](src/main/java/ru/bsuedu/sem2/lab4/Lab4Application.java).

### 2. Запуск PostgreSQL

Для базы создан файл [docker-compose.yml](docker-compose.yml). В нём описан контейнер PostgreSQL со следующими параметрами:

```text
База данных: lab4
Пользователь: lab4
Пароль: lab4
Порт: 5432
```

Контейнер запускается командами:

```bash
docker compose up -d postgres
docker compose ps
```

### 3. Настройка подключения к базе

В [application.properties](src/main/resources/application.properties) настроено подключение к PostgreSQL:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/lab4
spring.datasource.username=lab4
spring.datasource.password=lab4
spring.jpa.hibernate.ddl-auto=update
```

Параметр `ddl-auto=update` позволяет Hibernate создать таблицу при первом запуске. Параметры подключения можно переопределить переменными `DB_URL`, `DB_USERNAME` и `DB_PASSWORD`.

### 4. Создание JPA-сущности

Класс [Task.java](src/main/java/ru/bsuedu/sem2/lab4/model/Task.java) помечен аннотациями `@Entity` и `@Table(name = "tasks")`. Поле `id` является первичным ключом и получает значение автоматически:

```java
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;
```

Остальные поля сущности соответствуют данным задачи: название, описание и признак выполнения.

### 5. Создание репозитория

Вместо собственного списка создан интерфейс [TaskRepository.java](src/main/java/ru/bsuedu/sem2/lab4/repository/TaskRepository.java):

```java
public interface TaskRepository extends JpaRepository<Task, Long> {
}
```

Благодаря `JpaRepository` приложение получает готовые операции `save`, `findAll`, `findById` и `deleteById`.

### 6. Реализация сервисного слоя

В [TaskService.java](src/main/java/ru/bsuedu/sem2/lab4/service/TaskService.java) оставлена бизнес-логика приложения. Сервис получает репозиторий через конструктор и использует его для добавления, чтения, изменения статуса и удаления задач.

### 7. Подключение контроллеров и безопасности

В [TaskController.java](src/main/java/ru/bsuedu/sem2/lab4/controller/TaskController.java) сохранены маршруты:

| Метод | URL | Назначение |
|---|---|---|
| `GET` | `/` | отображение задач |
| `POST` | `/addTask` | добавление задачи |
| `POST` | `/updateTask/{id}` | изменение статуса |
| `POST` | `/deleteTask/{id}` | удаление задачи |

В [SecurityConfig.java](src/main/java/ru/bsuedu/sem2/lab4/config/SecurityConfig.java) сохранены роли из лабораторной работы 3. Изменение и удаление доступны только ролям `MODERATOR` и `ADMIN`. Все POST-формы содержат CSRF-токен.

### 8. Добавление начальных данных

Класс [DataInitializer.java](src/main/java/ru/bsuedu/sem2/lab4/config/DataInitializer.java) добавляет демонстрационную задачу только в том случае, если таблица пуста. При перезапуске уже сохранённые задачи не дублируются.

### 9. Запуск и проверка приложения

Из каталога `sem2/lab4/tasks` выполнены команды:

```bash
docker compose up -d postgres
mvn spring-boot:run
```

После запуска открыта страница [http://localhost:8080](http://localhost:8080). Вход выполнен с учётной записью `moderator/password`.

Проверены следующие действия:

1. отображение начальной задачи, загруженной из PostgreSQL;
2. добавление новой задачи через HTML-форму;
3. отметка задачи выполненной;
4. удаление задачи;
5. выход из приложения и повторное отображение страницы входа;
6. отсутствие кнопок изменения и удаления у пользователя `user`;
7. наличие этих кнопок у `moderator` и `admin`.

### 10. Проверка автоматическим тестом

В [TaskRepositoryTest.java](src/test/java/ru/bsuedu/sem2/lab4/TaskRepositoryTest.java) проверяется сохранение сущности, создание идентификатора и чтение задачи обратно через JPA-репозиторий. Для теста используется H2, поэтому внешний PostgreSQL при выполнении теста не требуется.

Команда проверки:

```bash
mvn test
```

Результат выполнения теста:

![Результат автоматического теста](image.png)

## Работа приложения

![alt text](image-1.png)
Запущенный контейнер PostgreSQL

![alt text](image-2.png)
Страница входа в приложение

![alt text](image-3.png)
Список задач под пользователем `user`

![alt text](image-4.png)
Cписок задач под `moderator`

![alt text](image-5.png)
Результат добавления новой задачи

## Вывод

В ходе лабораторной работы приложение списка задач подключено к PostgreSQL. In-memory репозиторий заменён на Spring Data JPA, поэтому данные сохраняются между перезапусками приложения. Настроены автоматическое создание таблицы, начальная загрузка данных, роли пользователей и проверка операций через тестовый репозиторий.
