-- 1. Schema setup
-- Ensures the dedicated schema for the project exists
CREATE SCHEMA IF NOT EXISTS "hotelNova";

-- 2. Users Table
-- Stores authentication and access level information
CREATE TABLE "hotelNova".users (
   user_id SERIAL PRIMARY KEY,
   user_name VARCHAR(50) NOT NULL UNIQUE,
   pass_hash TEXT NOT NULL,
   account_type VARCHAR(20) NOT NULL DEFAULT 'GUEST', -- e.g., ADMIN, GUEST, STAFF
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. Rooms Table (Updated with capacity)
-- Defines physical rooms and their specifications
CREATE TABLE "hotelNova".rooms (
   room_id SERIAL PRIMARY KEY,
   number_room INT NOT NULL UNIQUE,
   type_room VARCHAR(20),              -- Maps to private Integer typeRoom
   capacity INT NOT NULL DEFAULT 1,     -- Maps to private Integer capacity (NEW FIELD)
   price_per_night NUMERIC(10, 2) NOT NULL,
   status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
   is_active BOOLEAN NOT NULL DEFAULT TRUE, -- Maps to private boolean isActive
   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,    -- Maps to private LocalDate createdAT

-- Constraints
   CONSTRAINT chk_status CHECK (status IN ('AVAILABLE', 'OCCUPIED', 'MAINTENANCE', 'RESERVED')),
   CONSTRAINT chk_capacity_positive CHECK (capacity > 0) -- Ensures valid capacity
);

-- 4. Guests Table
-- Stores personal information of hotel customers
CREATE TABLE "hotelNova".guests (
    id_person SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone_number VARCHAR(20),
    address TEXT
);

-- 5. Reservations Table
-- Links Users and Rooms to handle the booking logic
CREATE TABLE "hotelNova".reservations (
    reservation_id SERIAL PRIMARY KEY,
    guest_id INT NOT NULL,
    room_id INT NOT NULL,
    check_in_date DATE NOT NULL,
    check_out_date DATE NOT NULL,
    total_amount NUMERIC(12, 2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_user FOREIGN KEY (guest_id)
      REFERENCES "hotelNova".guests(id_person) ON DELETE CASCADE,
    CONSTRAINT fk_room FOREIGN KEY (room_id)
      REFERENCES "hotelNova".rooms(room_id) ON DELETE RESTRICT,

    -- Business Logic: Check-out must be after Check-in
    CONSTRAINT chk_dates CHECK (check_out_date > check_in_date)
);

