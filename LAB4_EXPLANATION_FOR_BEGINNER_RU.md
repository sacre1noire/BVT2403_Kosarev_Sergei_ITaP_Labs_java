

## 1) Главная идея лабораторной простыми словами

### Что было «до»
В прошлой лабе приложение могло работать без реальной БД или с упрощенным слоем данных.

### Что делаем в этой лабе
Подключаем **настоящую PostgreSQL** и учим приложение:
- сохранять пользователей и уведомления в таблицы;
- получать, обновлять, удалять данные;
- искать по фильтрам;
- проверять входные данные (валидация);
- защищать операции записи транзакциями;
- корректно обрабатывать ошибки.

### Почему это важно
Потому что любой реальный backend:
1. принимает HTTP-запросы;
2. применяет бизнес-правила;
3. работает с постоянным хранилищем;
4. возвращает предсказуемый ответ (или понятную ошибку).

Именно это ты здесь и тренируешь.

---

## 2) Мини-словарь (без него всё выглядит магией)

- **Spring Boot**: фреймворк, который быстро поднимает Java веб-приложение.
- **REST API**: набор HTTP-эндпоинтов, куда отправляют запросы (Postman, фронтенд).
- **Controller**: принимает HTTP-запрос и отдает HTTP-ответ.
- **Service**: бизнес-логика (правила приложения).
- **Repository**: работа с БД.
- **Entity**: Java-класс, который отображается на таблицу БД.
- **DTO**: объект для запроса/ответа API (удобный контракт, не равный Entity).
- **JPA**: спецификация ORM в Java.
- **Hibernate**: реализация JPA (реально выполняет работу).
- **ORM**: преобразование «объектов Java» в «строки таблиц БД» и обратно.
- **Transaction**: либо все операции коммитятся, либо при ошибке откатываются.
- **Validation**: проверка входных данных до выполнения бизнес-логики.

---

## 3) Цель лабораторной из PDF

Сформулировано в PDF так: научиться использовать Spring Data JPA + Hibernate для работы с PostgreSQL, реализовать CRUD, связи таблиц, транзакции, валидацию и обработку ошибок.

То есть по сути: построить нормальный backend-скелет, близкий к реальным задачам.

---

## 4) Что находится в вашем проекте

Ключевые пути:
- `src/main/java/org/example/controller` — REST-контроллеры
- `src/main/java/org/example/service` — бизнес-логика
- `src/main/java/org/example/repository` — доступ к БД
- `src/main/java/org/example/model/entity` — сущности БД
- `src/main/java/org/example/model/dto` — DTO для API
- `src/main/java/org/example/model/enums` — перечисления
- `src/main/java/org/example/exception` — кастомные исключения
- `src/main/resources/application.properties` — конфигурация приложения
- `pom.xml` — Maven-зависимости

Главный класс запуска:
- `src/main/java/org/example/SpringLab3NotificationsApplication.java`

---

## 5) Зависимости в `pom.xml`: зачем каждая

В вашей лабе используются ключевые зависимости:

1. `spring-boot-starter-webmvc`  
Нужен для REST-контроллеров, HTTP-маршрутов, JSON-сериализации.

2. `spring-boot-starter-data-jpa`  
Даёт JPA + интеграцию с Hibernate + `JpaRepository`.

3. `postgresql`  
JDBC-драйвер для подключения к PostgreSQL.

4. `spring-boot-starter-validation`  
Подключает Bean Validation (`@NotBlank`, `@Email`, `@Pattern`, `@Valid`).

5. `lombok`  
Убирает шаблонный код (`get/set`, конструкторы, builder).

6. `spring-boot-devtools` и тестовая зависимость webmvc-test  
Для удобства разработки и тестирования.

---

## 6) Конфигурация БД: что просит лаба и что у вас сейчас

### Что требует PDF
Вынести данные подключения в переменные окружения:
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

И в `application.properties` оставить ссылки на них:
- `spring.datasource.url=${DB_URL}`
- `spring.datasource.username=${DB_USERNAME}`
- `spring.datasource.password=${DB_PASSWORD}`

### Что сейчас в проекте
Сейчас в `application.properties` значения захардкожены напрямую (URL, логин, пароль).

### Почему лучше через env
- безопаснее (пароль не хранится в явном виде в гите);
- удобнее для разных сред (локалка, тест, прод);
- соответствует требованиям PDF.

---

## 7) Сущности (Entity): как устроена модель данных

## 7.1 `User`
Поля:
- `id`
- `name`
- `email`
- `phone`
- `deviceToken`
- `telegramChatId`
- `createdAt`
- `notifications`

Аннотации:
- `@Entity`, `@Table(name = "users")` — это таблица `users`.
- `@Id`, `@GeneratedValue` — первичный ключ с автоинкрементом.
- `@OneToMany(mappedBy = "recipient", cascade = CascadeType.ALL)` — у одного пользователя много уведомлений.

Важно: `cascade = ALL` означает, что операции над User могут каскадно применяться к связанным Notification.

## 7.2 `Notification`
Поля:
- `id`
- `title`
- `message`
- `channel` (enum)
- `status` (enum)
- `createdAt`
- `sentAt`
- `recipient` (ссылка на User)

Аннотации:
- `@Entity`, `@Table(name = "notifications")`
- `@Enumerated(EnumType.STRING)` для `channel` и `status` (в БД хранятся строки, а не числа)
- `@ManyToOne(fetch = FetchType.LAZY)` + `@JoinColumn(name = "recipient_id", nullable = false)`

Это связь многие-к-одному: много уведомлений принадлежат одному пользователю.

---

## 8) Перечисления (Enums)

- `NotificationChannel`: `EMAIL`, `SMS`, `PUSH`, `TELEGRAM`
- `NotificationStatus`: `CREATED`, `SENT`, `FAILED`

Зачем enum:
- ограничивает набор допустимых значений;
- уменьшает риск «случайных строк»;
- делает код читаемее и безопаснее.

---

## 9) DTO и валидация

### Почему вообще DTO, если уже есть Entity
DTO нужны как контракт API:
- скрывают лишние детали Entity;
- удобны для валидации;
- позволяют менять внутреннюю модель независимо от внешнего API.

### `UserDto`
В вашем проекте есть валидация:
- `name`: `@NotBlank`, `@Size(max = 100)`
- `email`: `@NotBlank`, `@Email`, `@Pattern(...)`
- `phone`: `@Pattern("^(\\+7|8)?\\d{10}$")`

### `NotificationDto`
- `title`: `@NotBlank`, `@Size(max = 255)`
- `message`: `@NotBlank`, `@Size(max = 5000)`
- `channel`: `@NotNull`
- `recipientId`: `@NotNull`

### Как это включается
В контроллере используется `@Valid`:
- если входные данные плохие, Spring вернет `400 Bad Request`;
- метод контроллера не выполнится.

---

## 10) Репозитории: как Spring сам генерирует запросы

`UserRepository extends JpaRepository<User, Long>` — уже даёт:
- `save`, `findById`, `findAll`, `delete`, и т.д.

`NotificationRepository` содержит дополнительные методы:
- `findByStatus(...)`
- `findByChannel(...)`
- `findByRecipientId(...)`
- `findByStatusAndChannel(...)`
- `findByStatusOrderByCreatedAtAsc(...)`
- `findAllByOrderByCreatedAtDesc()`
- `findByStatusAndChannelCustom(...)` (JPQL)
- `findNativeByStatusAndChannel(...)` (native SQL)
- `findByRecipientIdAndStatus(...)` (JPQL)

### Важная идея
Spring Data JPA умеет «читать» имена методов и строить SQL автоматически.
Например, `findByStatusAndChannel` превращается в SQL-фильтрацию по двум полям.

---

## 11) JPQL vs native SQL (очень частый вопрос)

### JPQL
Пишется через имена сущностей и их полей (Java-уровень).

Плюсы:
- переносимее;
- ближе к модели приложения;
- менее хрупко при смене таблиц.

### Native SQL
Пишется прямо по таблицам/колонкам БД.

Плюсы:
- полный контроль;
- можно использовать специфические фичи СУБД.

Минус:
- сильнее привязывает код к конкретной БД и схеме.

---

## 12) Сервисный слой: где живут правила

## 12.1 `UserService`
Методы:
- `createUser`
- `getAllUsers`
- `getUserById`
- `updateUser`
- `deleteUser`

Особенности:
- на создание ставится `createdAt = now()`;
- операции записи отмечены `@Transactional`;
- для отсутствующего пользователя есть `UserNotFoundException`.

## 12.2 `NotificationService`
Методы:
- CRUD для уведомлений
- фильтрации/поиск
- сортировка
- `markNotificationAsSent`

Ключевые правила:
- при создании `status` принудительно `CREATED`, а `createdAt = now()`;
- при обновлении, если статус стал `SENT` и `sentAt` пустой, `sentAt` проставляется автоматически;
- отдельный метод `markNotificationAsSent(id)` тоже выставляет `SENT` + `sentAt`.

Это прямо покрывает самостоятельное задание из PDF про автозаполнение `sentAt`.

---

## 13) Контроллеры: какие HTTP ручки есть

## `UserController`
- `POST /users/add`
- `GET /users/all`
- `GET /users/{id}`
- `PUT /users/{id}`
- `DELETE /users/{id}`

## `NotificationController`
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
- `PUT /notifications/{id}/mark-as-sent`

Важно: у вас уже сделано улучшение из самостоятельных заданий PDF: повторяющийся маппинг вынесен в `mapToDto(...)`.

---

## 14) Транзакции на пальцах

Идея `@Transactional`:
- метод отработал полностью без исключения -> commit;
- случилось исключение -> rollback.

Для операций записи это критически важно, чтобы не было «полудописанных» данных.

Пример из PDF: искусственно бросить ошибку после `save` и посмотреть, что без транзакции запись может остаться, а с транзакцией откатится.

---

## 15) Ошибки и исключения в вашем проекте

Есть классы:
- `UserNotFoundException`
- `NotificationNotFoundException`

Фактически в коде:
- для пользователя кастомная ошибка используется;
- для уведомления чаще стоит `orElseThrow()` без кастомного исключения.

Что это значит:
- логика работает, но формат ошибок можно улучшить;
- хорошо добавить глобальный обработчик (`@RestControllerAdvice`) и единый JSON-ответ об ошибке.

---

## 16) Проверка в Postman: полный учебный сценарий

## 16.1 Создание пользователя
`POST /users/add`

Пример body:
```json
{
  "name": "Иван Иванов",
  "email": "ivan@example.com",
  "phone": "+79990001122",
  "deviceToken": "device-token-123",
  "telegramChatId": "123456789"
}
```

Ожидаешь:
- 200/201;
- в ответе данные пользователя;
- в таблице `users` новая строка.

## 16.2 Создание уведомления
`POST /notifications/add`

```json
{
  "title": "Напоминание",
  "message": "Завтра занятие по Spring Data",
  "channel": "EMAIL",
  "recipientId": 1
}
```

Ожидаешь:
- статус `CREATED`;
- `createdAt` заполнен;
- `recipient_id` ссылается на существующего пользователя.

## 16.3 Поиск/фильтры
Проверяешь:
- `/notifications/status/CREATED`
- `/notifications/channel/EMAIL`
- `/notifications/recipient/1`
- `/notifications/status-and-channel/CREATED/EMAIL`
- `/notifications/sorted-by-date`
- `/notifications/recipient/1/status/CREATED`

## 16.4 Обновление до SENT
`PUT /notifications/{id}` или `PUT /notifications/{id}/mark-as-sent`

Ожидаешь:
- статус `SENT`;
- `sentAt` автоматически заполнен.

## 16.5 Негативный сценарий (из задания №7)
Попробуй создать уведомление на несуществующего пользователя (`recipientId`, которого нет в БД).

Ожидаемое поведение по бизнес-логике:
- уведомление **не должно** создаться.

У вас это соблюдается: поиск пользователя идет через `findById(...).orElseThrow()`.

---

## 17) Что уже выполнено относительно PDF

Сверка по пунктам:

1. Подключены JPA + PostgreSQL + Validation + Lombok: да.
2. Созданы `User`, `Notification`, enum-ы: да.
3. Созданы DTO и репозитории: да.
4. Реализован CRUD для `User`: да.
5. Реализован CRUD для `Notification`: да.
6. Доп. запросы репозитория (комбинированные, сортировка, `@Query`, native): да.
7. Транзакции: да (`@Transactional` на записи).
8. Валидация DTO + `@Valid`: да.
9. Самостоятельные задания (в основном): да, включая mapToDto и sentAt.

Что стоит подтянуть до идеала:
- вынести креды БД в env-переменные (по PDF это желательно);
- дооформить обработку ошибок в единый стиль API.

---

## 18) Как это всё работает вместе (полный путь запроса)

Пусть приходит `POST /notifications/add`.

1. Контроллер получает JSON и маппит в `NotificationDto`.
2. `@Valid` проверяет поля DTO.
3. Контроллер зовет `NotificationService.createNotification(...)`.
4. Сервис проверяет, существует ли пользователь (`recipientId`).
5. Если существует: создаёт сущность `Notification`, выставляет поля и сохраняет.
6. Репозиторий через Hibernate генерирует SQL `INSERT`.
7. БД PostgreSQL сохраняет запись.
8. Сервис возвращает сущность, контроллер формирует DTO-ответ.
9. Клиент получает JSON.

Если на шаге 4 пользователь не найден -> бросается исключение, запись не сохраняется.

---

## 19) Почему этот подход правильный (архитектурно)

- Контроллеры не перегружены SQL-логикой.
- Сервисы централизуют правила предметной области.
- Репозитории изолируют доступ к данным.
- DTO защищают API-контракт.
- Валидация отсекает мусорные данные заранее.
- Транзакции защищают целостность данных.

Это базовая классическая слоистая архитектура, и на ней строятся огромные корпоративные системы.

---

## 20) Частые ошибки новичков (и как не попасть)

1. Писать всё в контроллере.  
Правильно: контроллер тонкий, логика в сервисе.

2. Валидировать entity напрямую.  
Лучше валидировать DTO на входе API.

3. Забывать `@Transactional` на записи.  
Риск: частично сохраненные данные при исключении.

4. Хранить пароль БД в репозитории.  
Лучше env-переменные.

5. Путать JPQL и SQL.  
JPQL: сущности; SQL: таблицы.

6. Не тестировать негативные сценарии.  
Нужно проверять не только «happy path», но и ошибки.

---

## 21) Короткие ответы на контрольные вопросы из PDF

1. **Что такое Spring Data JPA?**  
Инструмент Spring для удобной работы с БД через репозитории и минимум шаблонного кода.

2. **Роль Hibernate?**  
ORM-движок: маппит объекты Java на таблицы БД и выполняет SQL.

3. **Что делает JpaRepository?**  
Даёт готовые CRUD-операции и поддержку производных запросов.

4. **Как реализована связь User -> Notification?**  
`@OneToMany` в `User` и `@ManyToOne` в `Notification`.

5. **Что делает @ManyToOne?**  
Указывает, что много сущностей текущего типа относятся к одной сущности другого типа.

6. **Как работает @Transactional?**  
Коммитит изменения только при успешном выполнении метода, иначе откатывает.

7. **JPQL vs native SQL?**  
JPQL — по сущностям Java; native SQL — напрямую по таблицам/колонкам БД.

8. **Что делает @Valid?**  
Запускает проверку DTO перед выполнением метода контроллера.

9. **Зачем @NotBlank/@Email/@Pattern?**  
Ограничивают входные данные и предотвращают сохранение некорректных значений.

10. **Почему валидировать DTO удобнее, чем Entity?**  
Потому что DTO — граница API, можно гибко задавать правила для конкретных входных сценариев.

---

## 22) Если ты «вообще ничего не знал» до этого момента

Нормально, что сначала это кажется тяжёлым. Главное, что ты уже понял базовую цепочку:

`HTTP -> Controller -> Service -> Repository -> PostgreSQL -> Response`

Эта лабораторная именно про то, как превратить эту цепочку из теории в рабочий код.

И в твоем проекте это уже сделано: CRUD, связь сущностей, валидация, транзакции, фильтры, сортировка и дополнительные запросы.

---

## 23) Практический минимум, который стоит запомнить навсегда

1. Сначала проектируешь сущности и связи.
2. Потом создаешь репозитории.
3. Сервисом описываешь правила.
4. Контроллером публикуешь API.
5. DTO + валидация защищают вход.
6. Транзакции защищают данные.
7. Postman проверяет, что всё живое.

Если держать эту последовательность, Spring становится понятным и предсказуемым.

---

Конец подробного объяснения.
