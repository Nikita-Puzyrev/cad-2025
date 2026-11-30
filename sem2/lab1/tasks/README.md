# Лабораторная работа 1

## Цель работы

Изучить создание простого REST-приложения на Spring Boot, обработку HTTP-запросов и выполнение CRUD-операций над коллекцией сообщений.

## Ход работы

- создан Spring Boot-проект на Maven;
- добавлен REST-контроллер `MessageController`;
- реализованы базовые операции:
  - `GET /` — приветственное сообщение не требуется для хранения сообщений;
  - `GET /messages` — получить все сообщения;
  - `POST /messages` — добавить сообщение;
  - `PUT /messages/{index}` — изменить сообщение;
  - `DELETE /messages/{index}` — удалить сообщение;
- выполнено задание: `GET /messages/{index}` возвращает сообщение по индексу;

- добавлена проверка пустого сообщения;
- для отсутствующего индекса возвращается HTTP 404;
- написаны модульные тесты контроллера.

## Структура

```text
tasks/
├── pom.xml
├── README.md
└── src/
    ├── main/java/ru/bsuedu/sem2/lab1/
    │   ├── Lab1Application.java
    │   ├── HomeController.java
    │   └── MessageController.java
    └── test/java/ru/bsuedu/sem2/lab1/
        └── MessageControllerTest.java
```

## Запуск и проверка

Из каталога `tasks` выполнить:

```bash
mvn clean test
mvn spring-boot:run
```

После запуска приложение доступно по адресу `http://localhost:8080`.

### Примеры запросов

```bash
# приветственное сообщение
curl http://localhost:8080/

# получить список
curl http://localhost:8080/messages

# добавить сообщения
curl -X POST http://localhost:8080/messages \
  -H 'Content-Type: text/plain' \
  --data 'Первое сообщение'

curl -X POST http://localhost:8080/messages \
  -H 'Content-Type: text/plain' \
  --data 'Второе сообщение'

# вариант 3: получить сообщение по индексу
curl -i http://localhost:8080/messages/0

# изменить сообщение
curl -X PUT http://localhost:8080/messages/0 \
  -H 'Content-Type: text/plain' \
  --data 'Обновленное сообщение'

# удалить сообщение
curl -X DELETE http://localhost:8080/messages/0
```

Индексация начинается с нуля. Для несуществующего индекса контроллер возвращает `404 Not Found`, для пустого сообщения — `400 Bad Request`.