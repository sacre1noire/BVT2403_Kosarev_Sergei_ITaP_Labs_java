# Spring Lab 4: полный разбор проекта `spring-lab3-notifications`

Этот файл объясняет проект так, как будто ты начинаешь с нуля: что за лабораторная, какая архитектура, где лежит каждый файл, что именно было реализовано по шагам и как это проверить.

---

## 1) Что это за лабораторная

Цель лабораторной: сделать REST-приложение на Spring Boot с базой PostgreSQL и Spring Data JPA.

Главные задачи:
- хранить пользователей (`User`) и уведомления (`Notification`) в БД;
- сделать CRUD API для обеих сущностей;
- добавить фильтрацию/поиск/сортировку через репозитории;
- использовать валидацию входных данных (Bean Validation);
- использовать транзакции (`@Transactional`);
- проверить поведение на ошибочных сценариях (например, несуществующий пользователь).

---

## 2) Где что находится (структура проекта)

Корень проекта:
- `pom.xml` - Maven-конфиг и зависимости.
- `src/main/resources/application.properties` - подключение к БД и JPA-настройки.
- `src/main/java/org/example/...` - основной код приложения.
- `src/test/java/org/example/...` - тесты.

Код по пакетам:
- `org.example` - точка входа приложения.
- `org.example.config` - конфигурация Spring.
- `org.example.controller` - REST-контроллеры (HTTP API).
- `org.example.service` - бизнес-логика.
- `org.example.repository` - доступ к БД через Spring Data JPA.
- `org.example.model.entity` - JPA-сущности (таблицы БД).
- `org.example.model.dto` - DTO для запросов/ответов API.
- `org.example.model.enums` - перечисления статусов/каналов.
- `org.example.exception` - кастомные исключения.

---

## 3) Архитектура простыми словами

Поток запроса:
1. Клиент (Postman) отправляет HTTP-запрос в контроллер.
2. Контроллер принимает DTO и передает в сервис.
3. Сервис выполняет бизнес-логику, обращается к репозиторию.
4. Репозиторий работает с БД (JPA/Hibernate).
5. Сервис возвращает сущность, контроллер мапит в DTO и отдает клиенту JSON.

Ключевая идея:
- Контроллеры не знают деталей БД.
- Репозитории не знают HTTP.
- Сервисы соединяют правила предметной области с хранилищем.

---

## 4) Подробно по каждому файлу

### 4.1 Точка входа и конфигурация

- `src/main/java/org/example/SpringLab3NotificationsApplication.java`
  - Главный класс с `@SpringBootApplication`.
  - Запускает приложение через `SpringApplication.run(...)`.
  - Находится в пакете `org.example`, поэтому сканируются все подпакеты (`controller`, `service`, `repository` и т.д.).

- `src/main/java/org/example/config/AppConfig.java`
  - Конфигурационный класс Spring.
  - `@ComponentScan("org.example.controller")` явно сканирует контроллеры.
  - Для этого проекта класс не критичен (так как `@SpringBootApplication` уже сканирует), но он есть в проекте.

### 4.2 Модель данных (Entity + Enum)

- `src/main/java/org/example/model/entity/User.java`
  - Сущность таблицы `users`.
  - Поля: `id`, `name`, `email`, `phone`, `deviceToken`, `telegramChatId`, `createdAt`.
  - Связь: `@OneToMany` с `Notification` (у пользователя много уведомлений).

- `src/main/java/org/example/model/entity/Notification.java`
  - Сущность таблицы `notifications`.
  - Поля: `id`, `title`, `message`, `channel`, `status`, `createdAt`, `sentAt`.
  - Связь: `@ManyToOne` на `User` через `recipient_id`.

- `src/main/java/org/example/model/enums/NotificationChannel.java`
  - Каналы отправки: `EMAIL`, `SMS`, `PUSH`, `TELEGRAM`.

- `src/main/java/org/example/model/enums/NotificationStatus.java`
  - Статусы: `CREATED`, `SENT`, `FAILED`.

### 4.3 DTO (контракт API)

- `src/main/java/org/example/model/dto/UserDto.java`
  - DTO для пользователя.
  - Валидация:
    - `name`: `@NotBlank`, `@Size(max = 100)`.
    - `email`: `@NotBlank`, `@Email`, `@Pattern(...)`.
    - `phone`: `@Pattern("^(\\+7|8)?\\d{10}$")`.

- `src/main/java/org/example/model/dto/NotificationDto.java`
  - DTO для уведомления.
  - Валидация:
    - `title`: `@NotBlank`, `@Size(max = 255)`.
    - `message`: `@NotBlank`, `@Size(max = 5000)`.
    - `channel`: `@NotNull`.
    - `recipientId`: `@NotNull`.

### 4.4 Репозитории (доступ к БД)

- `src/main/java/org/example/repository/UserRepository.java`
  - `JpaRepository<User, Long>`.
  - Базовые CRUD-операции дает Spring Data автоматически.

- `src/main/java/org/example/repository/NotificationRepository.java`
  - `JpaRepository<Notification, Long>`.
  - Реализованы методы:
    - `findByStatus(...)`
    - `findByChannel(...)`
    - `findByRecipientId(...)`
    - `findByStatusAndChannel(...)`
    - `findByStatusOrderByCreatedAtAsc(...)`
    - `findAllByOrderByCreatedAtDesc()`
    - JPQL: `findByStatusAndChannelCustom(...)`
    - Native SQL: `findNativeByStatusAndChannel(...)`
    - JPQL: `findByRecipientIdAndStatus(...)`

### 4.5 Сервисы (бизнес-логика)

- `src/main/java/org/example/service/UserService.java`
  - CRUD для пользователей.
  - `createUser`, `updateUser`, `deleteUser` - под `@Transactional`.
  - `getUserById` кидает `UserNotFoundException`, если пользователя нет.

- `src/main/java/org/example/service/NotificationService.java`
  - CRUD для уведомлений.
  - При создании всегда ставится статус `CREATED` и `createdAt = now()`.
  - При обновлении, если статус становится `SENT` и `sentAt` пустой, автоматически ставится `sentAt = now()`.
  - Есть методы фильтрации/сортировки:
    - по статусу, каналу, recipientId,
    - по статусу+каналу,
    - по recipientId+status,
    - сортировка по дате создания (desc).
  - В текущем коде есть отдельный метод `markNotificationAsSent(Long id)`.

- `src/main/java/org/example/service/MessageService.java`
  - Интерфейс отправки сообщений `sendMessage(...)`.

- `src/main/java/org/example/service/EmailService.java`
- `src/main/java/org/example/service/SmsService.java`
- `src/main/java/org/example/service/PushService.java`
- `src/main/java/org/example/service/TelegramService.java`
  - Реализации `MessageService`, сейчас просто печатают в консоль.

- `src/main/java/org/example/service/NotificationManager.java`
  - Получает список всех `MessageService` через DI.
  - Метод `notify(...)` вызывает `sendMessage(...)` у каждого канала.

### 4.6 Контроллеры (REST API)

- `src/main/java/org/example/controller/UserController.java`
  - Эндпоинты:
    - `POST /users/add`
    - `GET /users/all`
    - `GET /users/{id}`
    - `PUT /users/{id}`
    - `DELETE /users/{id}`
  - Использует `@Valid` для валидации DTO.

- `src/main/java/org/example/controller/NotificationController.java`
  - Эндпоинты:
    - `POST /notifications/add`
    - `GET /notifications/all`
    - `GET /notifications/{id}`
    - `PUT /notifications/{id}`
    - `DELETE /notifications/{id}`
    - `GET /notifications/status/{status}`
    - `GET /notifications/channel/{channel}`
    - `GET /notifications/recipient/{recipientId}`
    - `GET /notifications/status-and-channel/{status}/{channel}`
    - `GET /notifications/sorted-by-date`
    - `GET /notifications/recipient/{recipientId}/status/{status}`
    - `PUT /notifications/{id}/mark-as-sent` (сейчас присутствует в коде)
  - Вынесен метод `mapToDto(...)`, чтобы не дублировать маппинг.

- `src/main/java/org/example/controller/HelloController.java`
  - Учебные эндпоинты `/hello`, `/greet`, `/welcome`.

- `src/main/java/org/example/controller/ByeController.java`
  - Учебный эндпоинт `/goodbye` и `/bye`.

### 4.7 Исключения

- `src/main/java/org/example/exception/UserNotFoundException.java`
  - Кастомная ошибка "пользователь не найден".
  - Используется в `UserService#getUserById`.

- `src/main/java/org/example/exception/NotificationNotFoundException.java`
  - Кастомная ошибка "уведомление не найдено".
  - В текущей версии кода класс есть, но `NotificationService` пока использует `orElseThrow()` без этого исключения.

### 4.8 Тесты

- `src/test/java/org/example/SpringLab3NotificationsApplicationTests.java`
  - Базовый smoke-test `contextLoads()`.

---

## 5) Конфигурация и запуск

- `src/main/resources/application.properties`
  - `spring.datasource.url`
  - `spring.datasource.username`
  - `spring.datasource.password`
  - `spring.jpa.hibernate.ddl-auto=update`
  - `spring.jpa.show-sql=true`

- `pom.xml`
  - основные зависимости: Web MVC, Data JPA, PostgreSQL, Validation, Lombok.
  - Java 21.

Запуск:

```bash
cd /home/sacre1noire/IdeaProjects/spring-lab3-notifications
./mvnw spring-boot:run
```

---

## 6) Что было сделано по частям лабораторной

Ниже - логика выполнения лабораторной (в порядке работы):

1. Организована структура пакетов по слоям (`controller/service/repository/model/exception/config`).
2. Настроены зависимости Maven для JPA + PostgreSQL + Validation + Lombok.
3. Созданы сущности `User` и `Notification` и их связь (`OneToMany/ManyToOne`).
4. Созданы DTO с валидацией.
5. Созданы репозитории и базовые CRUD-операции через `JpaRepository`.
6. Реализованы сервисы и контроллеры для CRUD.
7. Добавлены расширенные запросы:
   - по нескольким параметрам,
   - JPQL,
   - native SQL,
   - сортировка.
8. Добавлены `@Transactional` на операции записи.
9. Улучшена валидация (`@NotBlank`, `@Email`, `@Pattern`, `@Size`).
10. Убран дублирующийся маппинг в `NotificationController` через `mapToDto(...)`.
11. Реализовано правило: при `status = SENT` проставлять `sentAt` автоматически.
12. Проверен кейс с несуществующим пользователем (ошибка при создании уведомления).

---

## 7) Как выполняется пункт 7 лабораторной (проверка несуществующего пользователя)

Суть пункта: убедиться, что система не создаст уведомление, если `recipientId` отсутствует в БД.

Пример запроса:

```bash
curl -X POST http://localhost:8080/notifications/add \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Тестовое уведомление",
    "message": "Проверка поведения",
    "channel": "EMAIL",
    "status": "CREATED",
    "recipientId": 9999
  }'
```

Ожидаемо: ошибка (в текущей реализации обычно `500` и `No value present`), потому что:
- `NotificationService#createNotification(...)` вызывает `userRepository.findById(...).orElseThrow()`;
- если `User` не найден, выбрасывается исключение.

Это означает, что бизнес-правило соблюдается: уведомление нельзя привязать к несуществующему получателю.

---

## 8) Что можно улучшить (следующий шаг, если захочешь)

1. Добавить глобальный обработчик ошибок `@RestControllerAdvice`, чтобы вместо сырого `500` возвращать аккуратный `404`/`400` JSON.
2. В `NotificationService` заменить `orElseThrow()` на `NotificationNotFoundException`, чтобы использовать уже созданный класс.
3. Добавить полноценные unit/integration тесты для `UserController` и `NotificationController`.
4. Убрать секреты БД из `application.properties` и перейти на переменные окружения.

---

## 9) Краткая шпаргалка по слоям

- Controller = принимает HTTP и отдает JSON.
- Service = бизнес-правила.
- Repository = SQL/БД доступ (через JPA).
- Entity = таблицы БД.
- DTO = формат API.
- Exception = осмысленные ошибки.

Если коротко: у тебя уже собран рабочий Spring Boot CRUD-проект с PostgreSQL, валидацией, транзакциями и кастомными запросами.

