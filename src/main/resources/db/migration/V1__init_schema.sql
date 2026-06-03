-- V1: Schema inițial Tourism App

CREATE TABLE users (
    id          BIGSERIAL PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    full_name   VARCHAR(100) NOT NULL,
    phone       VARCHAR(20),
    role        VARCHAR(20)  NOT NULL DEFAULT 'TOURIST',
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE tour_packages (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(100)   NOT NULL,
    description     TEXT,
    tour_type       VARCHAR(30)    NOT NULL,
    destination     VARCHAR(100)   NOT NULL,
    base_price      NUMERIC(10,2)  NOT NULL,
    capacity        INT            NOT NULL,
    available_seats INT            NOT NULL,
    start_date      DATE           NOT NULL,
    end_date        DATE           NOT NULL,
    is_template     BOOLEAN        NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP      NOT NULL DEFAULT NOW()
);

CREATE TABLE itinerary_items (
    id              BIGSERIAL PRIMARY KEY,
    tour_package_id BIGINT         NOT NULL REFERENCES tour_packages(id) ON DELETE CASCADE,
    parent_id       BIGINT         REFERENCES itinerary_items(id),
    item_type       VARCHAR(20)    NOT NULL,
    title           VARCHAR(150)   NOT NULL,
    description     TEXT,
    day_number      INT,
    sort_order      INT            NOT NULL DEFAULT 0
);

CREATE TABLE bookings (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT         NOT NULL REFERENCES users(id),
    tour_package_id BIGINT         NOT NULL REFERENCES tour_packages(id),
    status          VARCHAR(20)    NOT NULL DEFAULT 'PENDING',
    participants    INT            NOT NULL DEFAULT 1,
    base_amount     NUMERIC(10,2)  NOT NULL,
    final_amount    NUMERIC(10,2)  NOT NULL,
    pricing_strategy VARCHAR(30)   NOT NULL,
    extras          VARCHAR(255),
    booked_at       TIMESTAMP      NOT NULL DEFAULT NOW(),
    cancelled_at    TIMESTAMP
);

CREATE TABLE booking_commands (
    id              BIGSERIAL PRIMARY KEY,
    booking_id      BIGINT         NOT NULL REFERENCES bookings(id),
    command_type    VARCHAR(20)    NOT NULL,
    command_data    TEXT           NOT NULL,
    executed_at     TIMESTAMP      NOT NULL DEFAULT NOW(),
    undone_at       TIMESTAMP
);

CREATE TABLE notifications (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT         NOT NULL REFERENCES users(id),
    booking_id      BIGINT         REFERENCES bookings(id),
    channel         VARCHAR(10)    NOT NULL,
    subject         VARCHAR(200),
    message         TEXT           NOT NULL,
    sent_at         TIMESTAMP,
    status          VARCHAR(10)    NOT NULL DEFAULT 'PENDING'
);

CREATE INDEX idx_tour_packages_type  ON tour_packages(tour_type);
CREATE INDEX idx_tour_packages_dates ON tour_packages(start_date, end_date);
CREATE INDEX idx_bookings_user       ON bookings(user_id);
CREATE INDEX idx_bookings_status     ON bookings(status);
CREATE INDEX idx_itinerary_tour      ON itinerary_items(tour_package_id);
CREATE INDEX idx_itinerary_parent    ON itinerary_items(parent_id);
