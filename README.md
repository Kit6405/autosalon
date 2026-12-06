# Вебзастосунок автосалону

Навчальний проєкт з дисципліни «Технології створення прикладного програмного забезпечення» (варіант 4).
Каталог автомобілів, заявки на тест-драйв і купівлю, облік угод та звіт про продажі за період.

## Ролі та тестові облікові записи

| Роль | Email | Пароль | Можливості |
|---|---|---|---|
| Адміністратор | admin@autosalon.ua | Admin123! | користувачі, довідники (марки, моделі, комплектації) |
| Менеджер | manager@autosalon.ua, manager2@autosalon.ua | Manager123! | обробка заявок, угоди, авто, звіт про продажі |
| Клієнт | client@autosalon.ua, client2@autosalon.ua | Client123! | каталог, заявки, скасування власних заявок |

Облікові записи створює `sql/data.sql`. Паролі в БД зберігаються як BCrypt-хеші (cost 12).
**Змініть їх перед будь-яким публічним розгортанням.**

## Технології

| Компонент | Версія |
|---|---|
| Java (JDK) | 17 |
| Apache Tomcat | 10.1 (Servlet 6.0, JSP 3.1, `jakarta.*`) |
| JSTL | 3.0 (`jakarta.tags.*`) |
| MySQL | 8.4 LTS |
| Maven | 3.9+ |
| Пул з'єднань | HikariCP 5.1 |
| Хешування паролів | BCrypt (at.favre.lib) |
| Логування | SLF4J + Logback |
| Тести | JUnit 5, Mockito |

Архітектура: MVC (сервлети → сервіси → DAO), JSP + JSTL без скриплетів, JDBC з `PreparedStatement`.

## Отримання коду

```bash
git clone https://github.com/Kit6405/autosalon.git
cd autosalon
```

## Швидкий запуск (демонстрація)

Потрібен лише Docker Desktop. Скрипт сам запускає Docker, створює `.env`, збирає контейнери,
чекає готовності й відкриває застосунок у браузері:

```bash
./start.sh          # запустити → http://localhost:8080/
./start.sh stop     # зупинити
./start.sh reset    # почати з чистою базою (тестові дані заново)
./start.sh logs     # логи застосунку
```

## Налаштування бази даних

```bash
mysql -u root -p < sql/schema.sql   # створює БД autosalon і таблиці
mysql -u root -p < sql/data.sql     # довідники, користувачі, авто, заявки, угоди
```

Рекомендовано створити окремого користувача БД:

```sql
CREATE USER 'autosalon'@'%' IDENTIFIED BY 'змініть_пароль';
GRANT SELECT, INSERT, UPDATE, DELETE ON autosalon.* TO 'autosalon'@'%';
```

## Конфігурація

Параметри читаються зі змінних середовища (мають пріоритет) або з `src/main/resources/app.properties`.

| Змінна | Призначення | Приклад |
|---|---|---|
| `DB_URL` | JDBC URL | `jdbc:mysql://localhost:3306/autosalon?useUnicode=true&characterEncoding=UTF-8&connectionTimeZone=Europe/Kiev` |
| `DB_USER` | користувач БД | `autosalon` |
| `DB_PASSWORD` | пароль БД | — |

Паролі в репозиторій не комітяться. Для Docker Compose шаблон змінних — `.env.example` (`DB_ROOT_PASSWORD`, `DB_PASSWORD`).

## Збірка та тести

```bash
mvn clean package        # компіляція, юніт-тести, autosalon.war у target/
mvn test                 # лише тести
```

## Розгортання

### Tomcat 10.1

1. Задайте змінні `DB_URL`, `DB_USER`, `DB_PASSWORD` для процесу Tomcat (наприклад, у `bin/setenv.sh`).
2. Скопіюйте `target/autosalon.war` у `webapps/` (або як `ROOT.war` для кореневого контексту).
3. Запустіть Tomcat і відкрийте `http://localhost:8080/autosalon/`.

Застосунок потребує Tomcat 10 або новішого: на Tomcat 9 і старіших він не запуститься (простір імен `jakarta.*`).

### Docker

```bash
cp .env.example .env     # за потреби змініть паролі
docker compose up --build
```

Застосунок буде на `http://localhost:8080/`. MySQL ініціалізується скриптами з `sql/`.

## Структура проєкту

```
autosalon/
├── pom.xml
├── Dockerfile, docker-compose.yml, .env.example
├── sql/                    schema.sql, data.sql
└── src/
    ├── main/
    │   ├── java/ua/ntu/autosalon/
    │   │   ├── controller/   сервлети (public, client, manager, admin)
    │   │   ├── filter/       кодування, заголовки безпеки, CSRF, автентифікація, ролі
    │   │   ├── service/      бізнес-логіка і транзакції
    │   │   ├── dao/          інтерфейси та dao/jdbc — реалізації на JDBC
    │   │   ├── model/        сутності, перелічення, DTO
    │   │   ├── util/         конфігурація, пул, JDBC-допоміжні класи, валідація
    │   │   ├── exception/    власні винятки
    │   │   └── listener/     ініціалізація застосунку
    │   ├── resources/        app.properties, logback.xml
    │   └── webapp/           WEB-INF/views (JSP), WEB-INF/tags, css, img, web.xml
    └── test/java/            юніт-тести
```

## Безпека (коротко)

BCrypt-хеші паролів; перевірка ролей на сервері (`AuthFilter`, `RoleFilter`); CSRF-токени для всіх POST;
захист від фіксації сесії; `PreparedStatement` скрізь, білий список полів сортування; екранування виводу (`c:out`);
CSP та інші заголовки безпеки без inline-скриптів і стилів; `HttpOnly` + `SameSite=Lax` для cookie сесії;
захист від open redirect; нейтралізація формул у CSV-експорті.

## Автор

Студент: ____________________  Група: ____________________  Науковий керівник: ____________________
