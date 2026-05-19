-- Enable foreign key support
PRAGMA foreign_keys = ON;

-- Drop tables if they exist (for testing purposes)
DROP TABLE IF EXISTS Feedback;
DROP TABLE IF EXISTS Billing;
DROP TABLE IF EXISTS Reservation;
DROP TABLE IF EXISTS Guest;
DROP TABLE IF EXISTS Room;
DROP TABLE IF EXISTS Admin;

-- Admin Table
CREATE TABLE Admin (
    adminID INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT NOT NULL UNIQUE,
    password TEXT NOT NULL
);

-- Guest Table
CREATE TABLE Guest (
    guestID INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    phoneNumber TEXT NOT NULL,
    email TEXT,
    address TEXT,
    feedback TEXT,
    postalCode TEXT,
    country TEXT,
    dob TEXT,
    city TEXT
);

-- Room Table
CREATE TABLE Room (
    roomID INTEGER PRIMARY KEY AUTOINCREMENT,
    roomType TEXT NOT NULL CHECK (roomType IN ('SINGLE', 'DOUBLE', 'DELUXE', 'PENTHOUSE')),
    numBeds INTEGER NOT NULL,
    price REAL NOT NULL,
    status TEXT NOT NULL CHECK (status IN ('Available', 'Booked'))
);

-- Reservation Table
CREATE TABLE Reservation (
    reservationID INTEGER PRIMARY KEY AUTOINCREMENT,
    guestID INTEGER NOT NULL,
    roomID INTEGER NOT NULL,
    checkInDate TEXT NOT NULL,
    checkOutDate TEXT NOT NULL,
    numberOfGuests INTEGER NOT NULL,
    status TEXT NOT NULL CHECK (status IN ('Booked', 'CheckedOut', 'Cancelled')),
    specialRequest TEXT,
    FOREIGN KEY (guestID) REFERENCES Guest(guestID),
    FOREIGN KEY (roomID) REFERENCES Room(roomID)
);

-- Billing Table
CREATE TABLE Billing (
    billID INTEGER PRIMARY KEY AUTOINCREMENT,
    reservationID INTEGER NOT NULL,
    amount REAL NOT NULL,
    tax REAL NOT NULL,
    discount REAL DEFAULT 0,
    totalAmount REAL NOT NULL,
    FOREIGN KEY (reservationID) REFERENCES Reservation(reservationID)
);

-- Feedback Table
CREATE TABLE Feedback (
    feedbackID INTEGER PRIMARY KEY AUTOINCREMENT,
    guestID INTEGER NOT NULL,
    reservationID INTEGER NOT NULL,
    comments TEXT,
    rating INTEGER CHECK (rating BETWEEN 1 AND 5),
    FOREIGN KEY (guestID) REFERENCES Guest(guestID),
    FOREIGN KEY (reservationID) REFERENCES Reservation(reservationID)
);

-- Sample Admins
INSERT INTO Admin (username, password) VALUES ('admin1', 'admin123');
INSERT INTO Admin (username, password) VALUES ('admin2', 'admin456');

-- Sample Rooms (20 total)
INSERT INTO Room (roomType, numBeds, price, status) VALUES
('SINGLE', 1, 100.00, 'Available'),
('DOUBLE', 2, 180.00, 'Available'),
('DELUXE', 1, 250.00, 'Available'),
('PENTHOUSE', 1, 400.00, 'Available'),
('SINGLE', 1, 105.00, 'Available'),
('SINGLE', 1, 110.00, 'Available'),
('SINGLE', 1, 95.00, 'Booked'),
('DOUBLE', 2, 190.00, 'Available'),
('DOUBLE', 2, 175.00, 'Available'),
('DOUBLE', 2, 185.00, 'Booked'),
('DELUXE', 1, 260.00, 'Available'),
('DELUXE', 1, 255.00, 'Booked'),
('DELUXE', 1, 270.00, 'Available'),
('PENTHOUSE', 1, 420.00, 'Available'),
('PENTHOUSE', 1, 450.00, 'Booked'),
('PENTHOUSE', 1, 430.00, 'Available'),
('DOUBLE', 2, 195.00, 'Available'),
('SINGLE', 1, 98.00, 'Available'),
('DELUXE', 1, 265.00, 'Available'),
('DOUBLE', 2, 200.00, 'Booked');

-- Sample Guest
INSERT INTO Guest (name, phoneNumber, email, address) VALUES
('John Doe', '+12345678908', 'john@example.com', '123 Maple Street');

-- Sample Reservation
INSERT INTO Reservation (guestID, roomID, checkInDate, checkOutDate, numberOfGuests, status) VALUES
(1, 1, '2025-08-10', '2025-08-12', 2, 'Booked');
