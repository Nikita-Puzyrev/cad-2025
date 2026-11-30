# Лабораторная работа 5

## Цель работы

Разделить приложение списка задач на серверную и клиентскую части. Сервер предоставляет REST API, работает с PostgreSQL и проверяет права пользователей. Клиентская HTML-страница отправляет HTTP-запросы к API и отображает полученные данные.

## Что реализовано

- REST API сервера по адресу `/api/tasks`;
- получение списка задач через `GET`;
- добавление задачи через `POST`;
- изменение статуса через `PATCH`;
- удаление через `DELETE`;
- клиент [client.html](src/main/resources/static/client.html), работающий через `fetch`;
- хранение данных в PostgreSQL из лабораторной работы 4;
- роли `USER`, `MODERATOR`, `ADMIN`, `AUDITOR`;
- изменение и удаление доступны только `MODERATOR` и `ADMIN`;
- автоматический тест JPA-репозитория.

## Ход работы

### 1. Подготовка базы данных

Из каталога `tasks` запускается PostgreSQL:

```bash
docker compose up -d postgres
docker compose ps
```

### 2. Запуск сервера

```bash
mvn spring-boot:run
```

Сервер запускается на `http://localhost:8080`.

### 3. Авторизация

Открыть [http://localhost:8080/login](http://localhost:8080/login) и войти под одной из учётных записей

### 4. Работа REST-сервера

Контроллер [TaskRestController.java](src/main/java/ru/bsuedu/sem2/lab4/controller/TaskRestController.java) обрабатывает HTTP-запросы:

| Метод | URL | Результат |
|---|---|---|
| `GET` | `/api/tasks` | список задач в JSON |
| `POST` | `/api/tasks` | создание задачи |
| `PATCH` | `/api/tasks/{id}` | изменение статуса |
| `DELETE` | `/api/tasks/{id}` | удаление задачи |

Пример добавления задачи:

```bash
curl -X POST http://localhost:8080/api/tasks \
  -H 'Content-Type: application/json' \
  -d '{"title":"REST-задача","description":"Проверка клиента и сервера"}'
```

### 5. Работа клиента

После входа открыть [http://localhost:8080/client.html](http://localhost:8080/client.html). Страница отправляет запрос `GET /api/tasks`, получает JSON и строит список задач. Форма добавления использует `POST`, кнопка выполнения — `PATCH`, кнопка удаления — `DELETE`.

Таким образом, браузерный клиент не обращается напрямую к базе данных. Все операции идут через серверный REST API:

```text
Браузерный клиент → HTTP/REST API → Spring-сервис → JPA-репозиторий → PostgreSQL
```

## Вывод

В ходе лабораторной работы реализовано клиент-серверное взаимодействие. Сервер предоставляет защищённый REST API, клиент получает и изменяет данные через HTTP-запросы, а PostgreSQL используется для постоянного хранения задач.
