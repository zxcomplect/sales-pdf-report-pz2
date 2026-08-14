# ПЗ-2. Генератор PDF-звітів з email-розсилкою

Spring Boot Maven застосунок для обліку продажів, генерації красивого PDF-звіту з кирилицею, email-розсилки PDF-вкладенням і щомісячного cron-запуску.

## Що реалізовано на 25 балів + бонуси

- `POST /sales` — додавання продажу.
- `GET /sales` — список продажів з фільтрами `region`, `from`, `to`.
- Валідація DTO та коректні HTTP-коди помилок.
- Дані зберігаються в пам'яті через `ConcurrentHashMap`, без JPA і без БД.
- `GET /reports/sales.pdf?month=2026-09` — PDF-звіт за місяць.
- Бонус: `GET /reports/sales.pdf?from=2026-09-01&to=2026-09-30` — довільний період.
- Таблиця продажів у PDF.
- Підсумки: загальна сума, розбивка по регіонах, топ менеджерів.
- Кирилиця в PDF через TTF-шрифт: `DejaVuSans.ttf`, `LiberationSans-Regular.ttf` або системний Arial/DejaVu.
- Бонус: стовпчикова діаграма по регіонах у PDF.
- `POST /reports/send?month=2026-09` — email-розсилка PDF як вкладення.
- `@Scheduled` — автоматична розсилка 1-го числа кожного місяця за попередній місяць.
- Бонус: `GET /reports/sales.xlsx?...` — Excel-версія звіту.
- Тести: підрахунок підсумків, порожній PDF-звіт, генерація непорожнього PDF.
- Код поділено на шари: `domain`, `port`, `adapter`, `application`, `web`.
- SMTP-секрети не лежать у git.

## Архітектура

```text
src/main/java/com/example/sales
├── adapter
│   ├── mail
│   ├── persistence
│   └── report
├── application
├── config
├── domain
├── port
└── web
    ├── dto
    └── error
```

## Запуск

```cmd
mvn test
mvn spring-boot:run
```

Якщо Maven не встановлено глобально, відкрий проєкт в IntelliJ IDEA як Maven-проєкт і запускай `SalesApplication` зеленою кнопкою.

## Налаштування пошти без секретів у git

У `application.yml` пароль не зберігається напряму:

```yml
spring:
  mail:
    username: ${MAIL_USERNAME:}
    password: ${MAIL_PASSWORD:}
```

У IntelliJ відкрий `Edit Configurations -> Environment variables` і додай:

```text
MAIL_USERNAME=your_email@gmail.com;MAIL_PASSWORD=your_app_password_without_spaces;REPORT_RECIPIENTS=recipient@example.com
```

Для Gmail потрібен саме **App Password**, а не звичайний пароль.

## TTF-шрифт для кирилиці

Код автоматично шукає TTF-шрифт у такому порядку:

1. шлях з `REPORT_FONT_PATH` або `app.report.font-path`;
2. `src/main/resources/fonts/DejaVuSans.ttf`;
3. системні шрифти Windows/Linux/macOS: Arial, DejaVu Sans, Liberation Sans.

Для максимально правильної здачі можна вручну покласти файл `DejaVuSans.ttf` сюди:

```text
src/main/resources/fonts/DejaVuSans.ttf
```

## Приклади REST-запитів

### Додати продаж

```http
POST http://localhost:8080/sales
Content-Type: application/json

{
  "manager": "Іваненко Іван",
  "product": "Ноутбук Lenovo",
  "amount": 42000.50,
  "date": "2026-09-12",
  "region": "Київ"
}
```

### Отримати продажі

```http
GET http://localhost:8080/sales
GET http://localhost:8080/sales?region=Київ
GET http://localhost:8080/sales?from=2026-09-01&to=2026-09-30
```

### Згенерувати PDF

```http
GET http://localhost:8080/reports/sales.pdf?month=2026-09
GET http://localhost:8080/reports/sales.pdf?from=2026-09-01&to=2026-09-30
```

### Згенерувати Excel

```http
GET http://localhost:8080/reports/sales.xlsx?month=2026-09
```

### Надіслати PDF на email

```http
POST http://localhost:8080/reports/send?month=2026-09
POST http://localhost:8080/reports/send?from=2026-09-01&to=2026-09-30
```

## Що говорити на захисті коротко

Це Spring Boot застосунок, який має REST API для продажів, зберігає дані в пам'яті, формує PDF-звіт з таблицею продажів і підсумками по регіонах та менеджерах, додає діаграму по регіонах, підтримує кирилицю через TTF-шрифт, надсилає PDF вкладенням на email і має щомісячний cron-запуск. Код розділено на шари, секрети не зберігаються в git, є тести для підрахунків і PDF.
