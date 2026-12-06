-- Test data. Run after schema.sql:  mysql -u root -p autosalon < sql/data.sql
-- Test accounts (change these passwords before any real deployment!):
--   admin@autosalon.ua     / Admin123!
--   manager@autosalon.ua   / Manager123!   (also manager2@autosalon.ua)
--   client@autosalon.ua    / Client123!    (also client2@autosalon.ua)
SET NAMES utf8mb4;
USE autosalon;

INSERT INTO users (id, email, password_hash, full_name, phone, role) VALUES
 (1, 'admin@autosalon.ua',    '$2a$12$x6vKgYnkLA605jlpHliQO.k24Jjf1fX9swVtkpi97FQh4aKlQUTkG', 'Олександр Адміненко', '+380501110001', 'ADMIN'),
 (2, 'manager@autosalon.ua',  '$2a$12$WlEHHHfN5Bh8PABA/Uimfu99hiqxrhqfqKwdT6TAU1uEtR0LUDCHy', 'Марія Менеджерівна',  '+380501110002', 'MANAGER'),
 (3, 'client@autosalon.ua',   '$2a$12$Nrw/oL8IPJYLsw0fRB8W8O35CVSySR9WJfDjbuLfV2R.agQGgqeKi', 'Петро Клієнтенко',    '+380501110003', 'CLIENT'),
 (4, 'client2@autosalon.ua',  '$2a$12$Nrw/oL8IPJYLsw0fRB8W8O35CVSySR9WJfDjbuLfV2R.agQGgqeKi', 'Ірина Мельник',       '+380501110004', 'CLIENT'),
 (5, 'manager2@autosalon.ua', '$2a$12$WlEHHHfN5Bh8PABA/Uimfu99hiqxrhqfqKwdT6TAU1uEtR0LUDCHy', 'Андрій Продажний',    '+380501110005', 'MANAGER');

INSERT INTO brand (id, name, country) VALUES
 (1, 'Toyota', 'Японія'), (2, 'Skoda', 'Чехія'), (3, 'Volkswagen', 'Німеччина'),
 (4, 'BMW', 'Німеччина'), (5, 'Hyundai', 'Південна Корея'), (6, 'Tesla', 'США'),
 (7, 'Kia', 'Південна Корея');

INSERT INTO car_model (id, brand_id, name, body_type) VALUES
 (1, 1, 'Camry', 'SEDAN'), (2, 1, 'RAV4', 'SUV'),
 (3, 2, 'Octavia', 'HATCHBACK'), (4, 2, 'Kodiaq', 'SUV'),
 (5, 3, 'Golf', 'HATCHBACK'), (6, 3, 'Tiguan', 'SUV'),
 (7, 4, '3 Series', 'SEDAN'), (8, 4, 'X5', 'SUV'),
 (9, 5, 'Tucson', 'SUV'), (10, 5, 'Elantra', 'SEDAN'),
 (11, 6, 'Model 3', 'SEDAN'), (12, 7, 'Sportage', 'SUV');

INSERT INTO trim_level (id, model_id, name, engine_volume, power_hp, fuel_type, transmission, drive_type, equipment) VALUES
 (1,  1, 'Comfort',      2.5, 181, 'PETROL',   'AUTOMATIC', 'FWD', 'Кліматконтроль, камера заднього виду, адаптивний круїз-контроль, 17" диски'),
 (2,  1, 'Prestige',     2.5, 181, 'PETROL',   'AUTOMATIC', 'FWD', 'Шкіряний салон, панорамний люк, JBL, 18" диски, підігрів сидінь'),
 (3,  2, 'Hybrid Style', 2.5, 222, 'HYBRID',   'AUTOMATIC', 'AWD', 'Гібридна установка, електропривід багажника, LED-оптика, мультимедіа 10.5"'),
 (4,  3, 'Ambition',     1.5, 150, 'PETROL',   'MANUAL',    'FWD', 'Кліматконтроль, Apple CarPlay / Android Auto, датчики паркування'),
 (5,  3, 'Style',        2.0, 150, 'DIESEL',   'AUTOMATIC', 'FWD', 'Матричні фари, віртуальна панель, бездротова зарядка'),
 (6,  4, 'Sportline',    2.0, 190, 'PETROL',   'AUTOMATIC', 'AWD', 'Спортивні сидіння, 7 місць, Canton Audio, 19" диски'),
 (7,  5, 'Life',         1.5, 130, 'PETROL',   'MANUAL',    'FWD', 'Digital Cockpit, LED-фари, асистент утримання смуги'),
 (8,  6, 'Elegance',     2.0, 150, 'DIESEL',   'AUTOMATIC', 'AWD', 'Повний привід 4Motion, шкіряний салон, електропривід багажника'),
 (9,  7, '320i Sport',   2.0, 184, 'PETROL',   'AUTOMATIC', 'RWD', 'M Sport пакет, Live Cockpit Professional, підігрів керма'),
 (10, 8, 'xDrive30d',    3.0, 298, 'DIESEL',   'AUTOMATIC', 'AWD', 'Пневмопідвіска, Harman Kardon, панорамний дах, адаптивні фари'),
 (11, 9, 'Comfort',      1.6, 215, 'HYBRID',   'AUTOMATIC', 'AWD', 'Гібрид, Bose, камери 360°, бездротова зарядка'),
 (12, 11, 'Long Range',  NULL, 498, 'ELECTRIC','AUTOMATIC', 'AWD', 'Autopilot, скляний дах, запас ходу до 629 км'),
 (13, 12, 'Premium',     1.6, 150, 'PETROL',   'AUTOMATIC', 'FWD', 'Клімат-контроль, Smart Key, 12.3" дисплей'),
 (14, 10, 'Style',       1.6, 123, 'PETROL',   'AUTOMATIC', 'FWD', 'Камера, підігрів сидінь, Apple CarPlay');

INSERT INTO car (id, trim_id, vin, production_year, color, mileage, price, status, description) VALUES
 (1,  1,  'JTNB11HK5P3000101', 2024, 'Білий',     0,     32500.00, 'AVAILABLE', 'Новий автомобіль з гарантією виробника 3 роки.'),
 (2,  2,  'JTNB11HK7P3000102', 2024, 'Чорний',    0,     36900.00, 'AVAILABLE', 'Максимальна комплектація, наявний у салоні.'),
 (3,  3,  'JTMRWRFV4PD000103', 2024, 'Сірий',     0,     42500.00, 'AVAILABLE', 'Економічний гібрид із повним приводом.'),
 (4,  4,  'TMBJG7NE5P0000104', 2024, 'Синій',     0,     27900.00, 'AVAILABLE', 'Практичний ліфтбек для сім''ї.'),
 (5,  5,  'TMBJG7NE9P0000105', 2023, 'Сріблястий', 2300, 28900.00, 'AVAILABLE', 'Демонстраційний автомобіль.'),
 (6,  6,  'TMBLK9NS8P8000106', 2024, 'Зелений',   0,     45900.00, 'AVAILABLE', 'Семимісний кросовер, повний привід.'),
 (7,  7,  'WVWZZZCDZPW000107', 2023, 'Червоний',  5400,  24800.00, 'AVAILABLE', 'Автомобіль із тест-драйвів.'),
 (8,  8,  'WVGZZZ5NZPW000108', 2024, 'Сірий',     0,     41200.00, 'AVAILABLE', 'Дизель, повний привід 4Motion.'),
 (9,  9,  'WBA5R1C05PF000109', 2024, 'Синій',     0,     47500.00, 'RESERVED',  'Автомобіль зарезервовано за клієнтом.'),
 (10, 10, 'WBACV610X0L000110', 2024, 'Чорний',    0,     89900.00, 'AVAILABLE', 'Преміальний позашляховик.'),
 (11, 11, 'KMHJ3815BPU000111', 2024, 'Білий',     0,     38700.00, 'AVAILABLE', 'Гібридний кросовер.'),
 (12, 12, '5YJ3E1EA7PF000112', 2024, 'Білий',     0,     44900.00, 'AVAILABLE', 'Електромобіль із запасом ходу до 629 км.'),
 (13, 13, 'U5YPH81CAPL000113', 2024, 'Червоний',  0,     34900.00, 'AVAILABLE', 'Новий Sportage у наявності.'),
 (14, 14, 'KMHLN41CAPU000114', 2023, 'Сірий',     8200,  21900.00, 'AVAILABLE', 'Демонстраційний автомобіль.'),
 (15, 1,  'JTNB11HK2N3000115', 2023, 'Сріблястий', 15000, 29900.00, 'SOLD',      'Продано.'),
 (16, 7,  'WVWZZZCDZPW000116', 2024, 'Синій',     0,     25600.00, 'SOLD',      'Продано.'),
 (17, 4,  'TMBJG7NE1P0000117', 2023, 'Білий',     0,     27400.00, 'SOLD',      'Продано.');

INSERT INTO car_request (id, client_id, car_id, type, preferred_at, comment, status, manager_id, manager_comment) VALUES
 (1, 3, 1,  'TEST_DRIVE', TIMESTAMP(DATE_ADD(CURDATE(), INTERVAL 2 DAY), '11:00:00'), 'Хочу оцінити динаміку.', 'NEW', NULL, NULL),
 (2, 3, 12, 'PURCHASE',   NULL, 'Цікавить оплата карткою.', 'NEW', NULL, NULL),
 (3, 4, 9,  'PURCHASE',   NULL, 'Готовий оформити угоду цього тижня.', 'APPROVED', 2, 'Автомобіль зарезервовано.'),
 (4, 3, 15, 'PURCHASE',   NULL, NULL, 'COMPLETED', 2, 'Угоду укладено.'),
 (5, 4, 16, 'PURCHASE',   NULL, NULL, 'COMPLETED', 5, 'Угоду укладено.'),
 (6, 4, 17, 'PURCHASE',   NULL, NULL, 'COMPLETED', 2, 'Угоду укладено.');

INSERT INTO deal (id, request_id, final_price, payment_method, deal_date, note) VALUES
 (1, 4, 29500.00, 'CARD',   DATE_SUB(CURDATE(), INTERVAL 5 DAY),  'Знижка 400 USD за trade-in.'),
 (2, 5, 25100.00, 'CASH',   DATE_SUB(CURDATE(), INTERVAL 20 DAY), NULL),
 (3, 6, 27400.00, 'CREDIT', DATE_SUB(CURDATE(), INTERVAL 40 DAY), 'Автокредит на 36 місяців.');
