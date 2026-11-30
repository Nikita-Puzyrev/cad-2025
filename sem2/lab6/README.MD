# Отчёт о лабораторной работе 6. Разработка клиента под Android

## Цель работы

Создать Android-приложение для входа на сервер Spring и просмотра задач через REST API.

## Выполнение работы

### 1. Проект и зависимости

Для сборки использованы JDK 21 и Android SDK 35. Исходный код компилируется с уровнем Java 11. Параметры приложения: `compileSdk = 35`, `targetSdk = 35` и `minSdk = 26`. Экран входа и экран списка описаны в `activity_login.xml` и `activity_task_manager.xml`. Разметка строки списка находится в `item_task.xml`.

Для HTTP-запросов используется Retrofit с Gson-конвертером, для списка — RecyclerView.

### 2. Подключение к серверу

Сервер из лабораторной работы 5 (`../lab5/server`) предоставляет `GET /api`. Адрес `10.0.2.2` в эмуляторе соответствует локальному компьютеру. В `AndroidManifest.xml` добавлено разрешение `INTERNET`, а в `network_security_config.xml` разрешён HTTP для `10.0.2.2`.

```java
public interface TaskApi {
    @GET("/api")
    Call<List<Task>> getTasks(@Header("Authorization") String authHeader);
}
```

### 3. Вход и вывод задач

`LoginActivity` получает логин и пароль, кодирует их через Base64 и передаёт в `TaskManagerActivity` через `Intent`. `TaskManagerActivity` отправляет запрос с заголовком `Authorization: Basic …` через `enqueue()`. При ответе `401` приложение сообщает об ошибке и возвращает пользователя на экран входа.

`TaskAdapter` выводит описание задачи. Если описание пустое, в строке списка выводится название.

### 4. Проверка работы

1. Запустить PostgreSQL и сервер лабораторной работы 5 на порту 8080.
2. Подключить Android SDK в IDE или указать его путь в `ANDROID_HOME`. Собрать приложение командой `.\gradlew.bat :app:assembleDebug` и запустить его на Android-эмуляторе.
3. Ввести `user` / `password`. На экране появляется список задач из базы данных.
4. Повторить вход с неверным паролем. Приложение показывает сообщение «Неверный логин или пароль» и возвращается к форме входа.

На эмуляторе API 35 проверены оба сценария входа. В списке отображались данные из PostgreSQL, в том числе название задачи без описания.

## UML-диаграмма классов

```mermaid
classDiagram
    class LoginActivity {
        #onCreate(Bundle)
    }
    class TaskManagerActivity {
        #onCreate(Bundle)
        -loadTasks(String)
    }
    class TaskApi {
        <<interface>>
        +getTasks(String) Call~List~Task~~
    }
    class TaskAdapter {
        +onBindViewHolder(TaskViewHolder, int)
        +getItemCount() int
    }
    class Task {
        -String title
        -String description
    }
    LoginActivity ..> TaskManagerActivity : Intent
    TaskManagerActivity --> TaskApi
    TaskManagerActivity --> TaskAdapter
    TaskApi ..> Task
    TaskAdapter --> Task
```

## Выводы

Android-клиент использует тот же REST-метод, что и десктопное приложение. Retrofit выполняет сетевой запрос в фоне, а RecyclerView отображает полученные задачи.
