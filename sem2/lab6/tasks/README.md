# Лабораторная работа 6

## Цель работы

Разработать Android-клиент на Java, который подключается к REST-серверу из лабораторной работы 5 и отображает список задач. Для сетевого взаимодействия используются Retrofit и Gson, а для отображения списка — `RecyclerView`.

## Постановка задачи

Необходимо создать Android-приложение с двумя экранами:

1. экран авторизации с полями логина и пароля;
2. экран списка задач, полученных от Spring-сервера.

Учётные данные передаются в HTTP-заголовке `Authorization` в формате Basic Auth. Android-эмулятор обращается к серверу на компьютере через специальный адрес `10.0.2.2`.

## Ход работы

### 1. Создание Android-проекта

Создан Gradle-проект в каталоге `tasks` с модулем `app`. Приложение использует Java и XML-разметку. Основные настройки находятся в [app/build.gradle](app/build.gradle).

Добавлены зависимости:

- AppCompat — совместимые компоненты Android;
- Material — элементы Material Design;
- ConstraintLayout — адаптивная разметка;
- Retrofit — отправка HTTP-запросов;
- Gson Converter — преобразование JSON в Java-объекты;
- RecyclerView — отображение списка задач.

### 2. Разрешение сетевого подключения

В [AndroidManifest.xml](app/src/main/AndroidManifest.xml) добавлено разрешение:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

В [network_security_config.xml](app/src/main/res/xml/network_security_config.xml) разрешён HTTP-трафик к `10.0.2.2`. Этот адрес используется Android-эмулятором для доступа к `localhost` компьютера.

Схема подключения:

```text
Android-эмулятор → 10.0.2.2:8080 → Spring REST API из lab5 → PostgreSQL
```

### 3. Экран авторизации

Разметка экрана находится в [activity_login.xml](app/src/main/res/layout/activity_login.xml), а логика — в [LoginActivity.java](app/src/main/java/ru/bsuedu/sem2/lab6/LoginActivity.java).

После нажатия кнопки «Войти» приложение объединяет логин и пароль в строку `username:password`, кодирует её в Base64 и передаёт на следующий экран в виде заголовка:

```text
Authorization: Basic <Base64(username:password)>
```

### 4. Описание API Retrofit

В [TaskApi.java](app/src/main/java/ru/bsuedu/sem2/lab6/TaskApi.java) описан запрос:

```java
@GET("api/tasks")
Call<List<Task>> getTasks(@Header("Authorization") String authHeader);
```

Модель ответа описана в [Task.java](app/src/main/java/ru/bsuedu/sem2/lab6/Task.java). Она соответствует JSON-объекту задачи сервера: `id`, `title`, `description`, `completed`.

### 5. Загрузка задач

В [TaskManagerActivity.java](app/src/main/java/ru/bsuedu/sem2/lab6/TaskManagerActivity.java) создаётся Retrofit с базовым адресом:

```text
http://10.0.2.2:8080/
```

Запрос выполняется асинхронно через `enqueue`. При успешном ответе список передаётся в `TaskAdapter` и отображается в `RecyclerView`. При ошибке соединения пользователю выводится сообщение «Сервер недоступен».

### 6. Отображение списка

Разметка экрана находится в [activity_task_manager.xml](app/src/main/res/layout/activity_task_manager.xml), отдельный элемент списка — в [item_task.xml](app/src/main/res/layout/item_task.xml). Класс [TaskAdapter.java](app/src/main/java/ru/bsuedu/sem2/lab6/TaskAdapter.java) выводит название, описание и статус каждой задачи.

### 7. Запуск и проверка

Сначала запускается сервер из lab5:

```bash
cd "sem2/lab5/tasks"
docker compose up -d postgres
mvn spring-boot:run
```

Затем в IntelliJ IDEA открывается папка `sem2/lab6/tasks`, устанавливается Android SDK и создаётся виртуальное устройство через Device Manager. Для запуска приложения выбирается эмулятор и нажимается Run.

На экране входа используются данные:

```text
Логин: user
Пароль: password
```

После авторизации Android-приложение отправляет запрос на сервер и показывает список задач из PostgreSQL.

![alt text](image.png)

## Вывод

Разработан Android-клиент на Java с двумя активностями. Приложение выполняет авторизацию, формирует Basic Auth, обращается к REST API Spring-сервера через Retrofit и отображает полученные задачи с помощью RecyclerView. Настроено сетевое соединение Android-эмулятора с локальным сервером через адрес `10.0.2.2`.