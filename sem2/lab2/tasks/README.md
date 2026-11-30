# Лабораторная работа 2 

## Вариант 3

## Цель работы

Создать веб-приложение Spring MVC для управления списком задач с использованием Thymeleaf. Приложение разделено на модель, контроллер, сервисный и репозиторный слои.

## Реализовано

- создан Maven-проект Spring Boot;
- добавлены модель `Task`, `TaskRepository`, `TaskService` и `TaskController`;
- реализована главная страница списка задач;
- реализовано добавление задачи с названием и описанием;
- реализована смена статуса задачи на «выполнена»;
- реализовано удаление задачи;
- добавлено представление `index.html` на Thymeleaf;
- выполнено дополнительное задание: перед удалением показывается подтверждение `confirm`;
- добавлены модульные тесты сервисного слоя.

## Структура проекта

```text
tasks/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/ru/bsuedu/sem2/lab2/
    │   │   ├── Lab2Application.java
    │   │   ├── controller/TaskController.java
    │   │   ├── model/Task.java
    │   │   ├── repository/TaskRepository.java
    │   │   └── service/TaskService.java
    │   └── resources/templates/index.html
    └── test/java/ru/bsuedu/sem2/lab2/TaskServiceTest.java
```

## Запуск

Из каталога `sem2/lab2/tasks` выполнить:

```bash
mvn clean test
mvn spring-boot:run
```

После запуска открыть в браузере:

```text
http://localhost:8080/
```

## Работа программы

1. Главная страница

![alt text](image.png)

2. Добавление задачи через форму

![alt text](image-1.png)

![alt text](image-2.png)

3. При удалении задачи высвечивается подверждающее окно.

![alt text](image-3.png)

Нажать «Отмена» — задача остается.
Нажать «ОК» — задача удаляется.

## Вывод

Разработано Spring MVC-приложение с Thymeleaf-представлением и разделением на модель, контроллер, сервис и репозиторий. Реализовано подтверждение удаления задачи перед отправкой POST-запроса на сервер.
