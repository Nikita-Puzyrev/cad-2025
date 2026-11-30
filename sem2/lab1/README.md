# Лабораторная работа № 1. Введение в Spring Boot

**Дисциплина** — «Разработка кроссплатформенных приложений», семестр 2

**Выполнила** — Столярова Альбина Вадимовна, группа 12002453

## Цель работы

Создать проект Spring Boot и реализовать REST-сервис для публикации, просмотра, изменения и удаления сообщений.

## Ход работы

1. Каркас Maven-проекта `messages` сгенерирован в Spring Initializr. Использованы Java 17 и Spring Boot 4.2.0. В проект подключён `spring-boot-starter-webmvc`, веб-стартер Spring Boot 4. Точка входа `MessagesApplication` запускает контекст и встроенный Tomcat. [Spring Initializr](https://start.spring.io/) · [Требования Spring Boot](https://docs.spring.io/spring-boot/system-requirements.html)
2. В классе `MessageController` использована аннотация `@RestController`. Аннотации `@GetMapping`, `@PostMapping`, `@PutMapping` и `@DeleteMapping` связывают HTTP-запросы с методами Java. Список хранится в памяти. Синхронизация обеспечивает согласованность операций чтения и изменения списка.
3. Из дополнительных заданий выбраны пункты 3 и 6. Метод `getMessageByIndex` возвращает одно сообщение по индексу, а `countMessages` — текущий размер списка. Индексация начинается с нуля. После удаления индексы последующих сообщений сдвигаются. При обращении к отсутствующему индексу возвращается HTTP 404.

## Маршруты

| Метод | Путь | Результат |
| --- | --- | --- |
| GET | `/` | `Hello, World!` |
| GET | `/messages` | Список сообщений в JSON |
| POST | `/messages` | Публикация сообщения, HTTP 201 |
| PUT | `/messages/{index}` | Замена текста сообщения |
| DELETE | `/messages/{index}` | Удаление сообщения |
| GET | `/messages/{index}` | Текст сообщения по индексу |
| GET | `/messages/count` | Текущее число сообщений |

## Запуск и проверка

Из папки `sem2/lab1` выполните `.\mvnw.cmd spring-boot:run` в PowerShell с JDK 17. Приложение открывается по адресу `http://127.0.0.1:8081`. Перезапуск очищает список сообщений.

Пример проверки после запуска:

```powershell
$url = 'http://127.0.0.1:8081'
Invoke-RestMethod "$url/"
Invoke-RestMethod "$url/messages" -Method Post -ContentType 'text/plain; charset=utf-8' -Body 'Первое сообщение'
Invoke-RestMethod "$url/messages/0"
Invoke-RestMethod "$url/messages/0" -Method Put -ContentType 'text/plain; charset=utf-8' -Body 'Обновлённое сообщение'
Invoke-RestMethod "$url/messages/count"
Invoke-RestMethod "$url/messages/0" -Method Delete
```

В сквозной проверке сервер вернул пустой список при первом обращении. После двух публикаций список содержал два сообщения с русским текстом. Чтение по индексу `0` вернуло первое сообщение, после `PUT` по тому же индексу появился новый текст. Для индекса `-1` сервер вернул 404. После удаления первого сообщения осталась одна запись, и счётчик вернул `1`.

## Вывод

Создан REST-сервис Spring Boot с основными операциями над сообщениями. Дополнительные методы чтения по индексу и подсчёта проверены на запущенном веб-сервере.
