-- ============================================================
--  ExploreEasy - Full Database Schema
--  Database: MySQL 8.0+
-- ============================================================

CREATE DATABASE IF NOT EXISTS exploreeasy;
USE exploreeasy;

-- ============================================================
-- 1. USERS
-- ============================================================
CREATE TABLE users (
                       id            BIGINT AUTO_INCREMENT PRIMARY KEY,
                       name          VARCHAR(100)        NOT NULL,
                       email         VARCHAR(150)        NOT NULL UNIQUE,
                       password      VARCHAR(255)        NOT NULL,
                       role          ENUM('USER','ADMIN') DEFAULT 'USER',
                       budget_range  VARCHAR(50),                          -- 'LOW','MEDIUM','HIGH'
                       interests     TEXT,                                 -- comma-separated: 'beach,adventure,food'
                       profile_pic   VARCHAR(500),
                       is_active     BOOLEAN             DEFAULT TRUE,
                       created_at    TIMESTAMP           DEFAULT CURRENT_TIMESTAMP,
                       updated_at    TIMESTAMP           DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- ============================================================
-- 2. DESTINATIONS
-- ============================================================
CREATE TABLE destinations (
                              id            BIGINT AUTO_INCREMENT PRIMARY KEY,
                              name          VARCHAR(150)        NOT NULL,
                              country       VARCHAR(100)        NOT NULL,
                              city          VARCHAR(100),
                              description   TEXT,
                              image_url     VARCHAR(500),
                              tags          VARCHAR(300),                         -- 'beach,adventure,budget-friendly'
                              avg_cost_per_day DECIMAL(10,2),
                              currency      VARCHAR(10)         DEFAULT 'USD',
                              climate       VARCHAR(50),                          -- 'tropical','temperate','cold'
                              best_season   VARCHAR(100),                         -- 'Oct-Mar'
                              rating        FLOAT               DEFAULT 0.0,
                              review_count  INT                 DEFAULT 0,
                              latitude      DECIMAL(10,6),
                              longitude     DECIMAL(10,6),
                              is_trending   BOOLEAN             DEFAULT FALSE,
                              created_at    TIMESTAMP           DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- 3. TRIPS / BOOKINGS
-- ============================================================
CREATE TABLE bookings (
                          id              BIGINT AUTO_INCREMENT PRIMARY KEY,
                          user_id         BIGINT              NOT NULL,
                          destination_id  BIGINT              NOT NULL,
                          start_date      DATE                NOT NULL,
                          end_date        DATE                NOT NULL,
                          num_travelers   INT                 DEFAULT 1,
                          total_cost      DECIMAL(12,2),
                          status          ENUM('PENDING','CONFIRMED','CANCELLED','COMPLETED') DEFAULT 'PENDING',
                          special_notes   TEXT,
                          booked_at       TIMESTAMP           DEFAULT CURRENT_TIMESTAMP,
                          updated_at      TIMESTAMP           DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                          FOREIGN KEY (user_id)        REFERENCES users(id)        ON DELETE CASCADE,
                          FOREIGN KEY (destination_id) REFERENCES destinations(id) ON DELETE CASCADE
);

-- ============================================================
-- 4. ITINERARY
-- ============================================================
CREATE TABLE itineraries (
                             id          BIGINT AUTO_INCREMENT PRIMARY KEY,
                             booking_id  BIGINT NOT NULL,
                             day_number  INT    NOT NULL,
                             title       VARCHAR(200),
                             description TEXT,
                             activities  TEXT,                                   -- JSON string of activities
                             created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                             FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE
);

-- ============================================================
-- 5. REVIEWS
-- ============================================================
CREATE TABLE reviews (
                         id             BIGINT AUTO_INCREMENT PRIMARY KEY,
                         user_id        BIGINT  NOT NULL,
                         destination_id BIGINT  NOT NULL,
                         booking_id     BIGINT,
                         rating         INT     NOT NULL CHECK (rating BETWEEN 1 AND 5),
                         title          VARCHAR(200),
                         comment        TEXT,
                         created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                         FOREIGN KEY (user_id)        REFERENCES users(id)        ON DELETE CASCADE,
                         FOREIGN KEY (destination_id) REFERENCES destinations(id) ON DELETE CASCADE,
                         FOREIGN KEY (booking_id)     REFERENCES bookings(id)     ON DELETE SET NULL
);

-- ============================================================
-- 6. CHAT MESSAGES (AI Chatbot History)
-- ============================================================
CREATE TABLE chat_messages (
                               id          BIGINT AUTO_INCREMENT PRIMARY KEY,
                               user_id     BIGINT       NOT NULL,
                               sender      ENUM('USER','BOT') NOT NULL,
                               message     TEXT         NOT NULL,
                               session_id  VARCHAR(100),
                               created_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
                               FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ============================================================
-- 7. WISHLIST
-- ============================================================
CREATE TABLE wishlist (
                          id             BIGINT AUTO_INCREMENT PRIMARY KEY,
                          user_id        BIGINT NOT NULL,
                          destination_id BIGINT NOT NULL,
                          added_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                          UNIQUE KEY uq_user_dest (user_id, destination_id),
                          FOREIGN KEY (user_id)        REFERENCES users(id)        ON DELETE CASCADE,
                          FOREIGN KEY (destination_id) REFERENCES destinations(id) ON DELETE CASCADE
);

-- ============================================================
-- 8. SAMPLE DATA
-- ============================================================

INSERT INTO destinations (name, country, city, description, tags, avg_cost_per_day, climate, best_season, rating, review_count, is_trending) VALUES
                                                                                                                                                 ('Bali',         'Indonesia', 'Denpasar',  'Tropical paradise with temples, rice terraces and surf beaches.', 'beach,culture,adventure,budget-friendly', 45.00,  'tropical',   'Apr-Oct', 4.8, 1240, TRUE),
                                                                                                                                                 ('Paris',        'France',    'Paris',     'The city of love, art, cuisine and the iconic Eiffel Tower.',   'culture,luxury,food,romantic',           180.00, 'temperate',  'Jun-Sep', 4.7, 2310, TRUE),
                                                                                                                                                 ('Kyoto',        'Japan',     'Kyoto',     'Ancient temples, geisha districts, bamboo forests and zen gardens.','culture,history,food,nature',         120.00, 'temperate',  'Mar-May', 4.9, 980,  TRUE),
                                                                                                                                                 ('Santorini',    'Greece',    'Fira',      'Iconic blue-domed churches, volcanic beaches and sunsets.',     'romantic,luxury,beach,photography',      160.00, 'mediterranean','Jun-Aug',4.8, 870,  FALSE),
                                                                                                                                                 ('New York',     'USA',       'New York',  'The city that never sleeps — culture, food, finance and fashion.','culture,food,shopping,nightlife',       200.00, 'continental','Sep-Nov', 4.6, 3100, FALSE),
                                                                                                                                                 ('Goa',          'India',     'Panaji',    'Beach parties, Portuguese heritage, seafood and nightlife.',    'beach,adventure,budget-friendly,food',   30.00,  'tropical',   'Nov-Feb', 4.5, 760,  TRUE),
                                                                                                                                                 ('Machu Picchu', 'Peru',      'Aguas Calientes','Legendary Inca citadel high in the Andes mountains.',     'adventure,history,nature,hiking',        80.00,  'highland',   'Apr-Oct', 4.9, 540,  FALSE),
                                                                                                                                                 ('Dubai',        'UAE',       'Dubai',     'Ultra-modern skyline, luxury malls, desert safaris.',           'luxury,shopping,adventure,food',         250.00, 'desert',     'Nov-Mar', 4.6, 1450, TRUE);

INSERT INTO users (name, email, password, role, budget_range, interests) VALUES
                                                                             ('Admin User', 'admin@exploreeasy.com', '$2a$10$placeholder_hashed_password', 'ADMIN', 'HIGH', 'travel,food,culture'),
                                                                             ('Demo User',  'demo@exploreeasy.com',  '$2a$10$placeholder_hashed_password', 'USER',  'MEDIUM','beach,adventure');