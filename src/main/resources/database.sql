CREATE TABLE customers (
                           id BIGINT PRIMARY KEY AUTO_INCREMENT,
                           first_name VARCHAR(100) NOT NULL,
                           last_name VARCHAR(100) NOT NULL,
                           email VARCHAR(255) NOT NULL UNIQUE,
                           phone VARCHAR(50),
                           created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE hotels (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                        name VARCHAR(255) NOT NULL,
                        city VARCHAR(100) NOT NULL,
                        address VARCHAR(255),
                        rating DECIMAL(2,1),
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE rooms (
                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                       hotel_id BIGINT NOT NULL,
                       room_number VARCHAR(20) NOT NULL,
                       room_type VARCHAR(50) NOT NULL,
                       price_per_night DECIMAL(10,2) NOT NULL,
                       capacity INT NOT NULL,
                       available BOOLEAN DEFAULT TRUE,

                       CONSTRAINT fk_rooms_hotel
                           FOREIGN KEY (hotel_id)
                               REFERENCES hotels(id),

                       CONSTRAINT uq_room_number_per_hotel
                           UNIQUE (hotel_id, room_number)
);

CREATE TABLE bookings (
                          id BIGINT PRIMARY KEY AUTO_INCREMENT,
                          customer_id BIGINT NOT NULL,
                          room_id BIGINT NOT NULL,

                          check_in DATE NOT NULL,
                          check_out DATE NOT NULL,

                          total_price DECIMAL(10,2) NOT NULL,

                          status VARCHAR(30) DEFAULT 'CREATED',

                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                          CONSTRAINT fk_bookings_customer
                              FOREIGN KEY (customer_id)
                                  REFERENCES customers(id),

                          CONSTRAINT fk_bookings_room
                              FOREIGN KEY (room_id)
                                  REFERENCES rooms(id)
);

CREATE TABLE payments (
                          id BIGINT PRIMARY KEY AUTO_INCREMENT,

                          booking_id BIGINT NOT NULL,

                          amount DECIMAL(10,2) NOT NULL,

                          payment_method VARCHAR(50),

                          payment_status VARCHAR(30) DEFAULT 'PENDING',

                          paid_at TIMESTAMP NULL,

                          CONSTRAINT fk_payments_booking
                              FOREIGN KEY (booking_id)
                                  REFERENCES bookings(id)
);

INSERT INTO hotels(name, city, address, rating)
VALUES
    ('Hilton Podgorica', 'Podgorica', 'Bulevar Svetog Petra', 4.7),
    ('Sea View Resort', 'Budva', 'Slovenska Obala', 4.5);

INSERT INTO customers(first_name, last_name, email, phone)
VALUES
    ('John', 'Doe', 'john@example.com', '+38267000111'),
    ('Ana', 'Ivanovic', 'ana@example.com', '+38267000222');

INSERT INTO rooms(hotel_id, room_number, room_type, price_per_night, capacity)
VALUES
    (1, '101', 'STANDARD', 120.00, 2),
    (1, '102', 'DELUXE', 180.00, 3),
    (2, '201', 'SUITE', 250.00, 4);

INSERT INTO bookings(customer_id, room_id, check_in, check_out, total_price, status)
VALUES
    (1, 1, '2026-06-01', '2026-06-05', 480.00, 'CONFIRMED'),
    (2, 3, '2026-07-10', '2026-07-15', 1250.00, 'CREATED');

INSERT INTO payments(booking_id, amount, payment_method, payment_status, paid_at)
VALUES
    (1, 480.00, 'CARD', 'PAID', NOW());

-- additional data:

INSERT INTO customers(first_name, last_name, email, phone)
VALUES
    ('Marko', 'Petrovic', 'marko@example.com', '+38267000333'),
    ('Jelena', 'Markovic', 'jelena@example.com', '+38267000444'),
    ('Nikola', 'Jovanovic', 'nikola@example.com', '+38267000555');

INSERT INTO hotels(name, city, address, rating)
VALUES
    ('Mountain Lodge', 'Kolasin', 'Ski Center BB', 4.9),
    ('Lake Hotel', 'Niksic', 'Lake Road 15', 4.3);

INSERT INTO rooms(hotel_id, room_number, room_type, price_per_night, capacity)
VALUES
    (1, '103', 'SUITE', 250.00, 4),
    (1, '104', 'STANDARD', 100.00, 2),

    (2, '202', 'STANDARD', 110.00, 2),
    (2, '203', 'DELUXE', 170.00, 3),

    (3, '301', 'STANDARD', 140.00, 2),
    (3, '302', 'DELUXE', 220.00, 3),

    (4, '401', 'STANDARD', 90.00, 2),
    (4, '402', 'SUITE', 280.00, 5);

INSERT INTO bookings
(customer_id, room_id, check_in, check_out, total_price, status)
VALUES

    (1, 2, '2026-08-01', '2026-08-04', 540.00, 'CONFIRMED'),

    (3, 4, '2026-07-05', '2026-07-10', 500.00, 'CONFIRMED'),

    (4, 5, '2026-07-12', '2026-07-16', 440.00, 'CONFIRMED'),

    (5, 6, '2026-08-15', '2026-08-20', 1100.00, 'CREATED'),

    (2, 7, '2026-09-01', '2026-09-04', 420.00, 'CONFIRMED'),

    (3, 8, '2026-09-10', '2026-09-15', 1400.00, 'PAID');

INSERT INTO payments
(booking_id, amount, payment_method, payment_status, paid_at)
VALUES

    (2, 1250.00, 'CARD', 'PAID', NOW()),
    (3, 540.00, 'CARD', 'PAID', NOW()),
    (4, 500.00, 'CASH', 'PAID', NOW()),
    (5, 440.00, 'CARD', 'PAID', NOW()),
    (6, 1100.00, 'BANK_TRANSFER', 'PENDING', NULL),
    (7, 420.00, 'CARD', 'PAID', NOW());