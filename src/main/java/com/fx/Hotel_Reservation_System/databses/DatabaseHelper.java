

package com.fx.Hotel_Reservation_System.databses;

import com.fx.Hotel_Reservation_System.models.*;

import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

import com.fx.Hotel_Reservation_System.models.Billing;

public class DatabaseHelper {
    private static final String DB_URL = "jdbc:sqlite:hotel_reservation.db";
    private static final Logger logger = Logger.getLogger(DatabaseHelper.class.getName());
    static {
        try {
            Class.forName("org.sqlite.JDBC");

            // Setup file handler for logger
            FileHandler fileHandler = new FileHandler("hotel_db_logs.log", true); // append=true
            fileHandler.setFormatter(new SimpleFormatter());
            logger.addHandler(fileHandler);
            logger.setLevel(Level.ALL);

        } catch (ClassNotFoundException e) {
            logger.log(Level.SEVERE, "SQLite driver not found", e);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to setup logger file handler", e);
        }
    }
    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            logger.log(Level.SEVERE, "SQLite driver not found", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    // Guest
    public static boolean saveGuest(Guest guest) {
        String sql = "INSERT INTO Guest (name, phoneNumber, email, address) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, guest.getName());
            stmt.setString(2, guest.getPhoneNumber());
            stmt.setString(3, guest.getEmail());
            stmt.setString(4, guest.getAddress());
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                ResultSet keys = stmt.getGeneratedKeys();
                if (keys.next()) {
                    guest.setGuestID(keys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to save guest", e);
        }
        return false;
    }

    public static Optional<Integer> getGuestIdByNameAndPhone(String name, String phone) {
        String sql = "SELECT guestID FROM Guest WHERE name = ? AND phoneNumber = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setString(2, phone);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return Optional.of(rs.getInt("guestID"));
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to get guest ID", e);
        }
        return Optional.empty();
    }

    // Room
    public static List<Room> getAvailableRooms(int numAdults) {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM Room WHERE status = 'Available'";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Room room = new Room(
                        rs.getInt("roomID"),
                        RoomType.valueOf(rs.getString("roomType")),
                        rs.getInt("numBeds"),
                        rs.getDouble("price"),
                        rs.getString("status")
                );
                int capacity = switch (room.getRoomType()) {
                    case SINGLE, DELUXE, PENTHOUSE -> 2;
                    case DOUBLE -> 4;
                };
                if (numAdults <= capacity) rooms.add(room);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to fetch available rooms", e);
        }
        return rooms;
    }
    public static List<Room> getAllAvailableRooms() {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM Room WHERE status = 'Available'";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Room room = new Room(
                        rs.getInt("roomID"),
                        RoomType.valueOf(rs.getString("roomType")),
                        rs.getInt("numBeds"),
                        rs.getDouble("price"),
                        rs.getString("status")
                );
                rooms.add(room);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to fetch available rooms", e);
        }
        return rooms;
    }


    public static void updateRoomStatus(int roomId, String newStatus) {
        String sql = "UPDATE Room SET status = ? WHERE roomID = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newStatus);
            stmt.setInt(2, roomId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to update room status", e);
        }
    }

    // Reservation
    public static int saveReservation(Reservation reservation) {
        String sql = "INSERT INTO Reservation (guestID, roomID, checkInDate, checkOutDate, numberOfGuests, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, reservation.getGuestID());
            stmt.setInt(2, reservation.getRoomID());
            stmt.setString(3, reservation.getCheckInDate().toString());
            stmt.setString(4, reservation.getCheckOutDate().toString());
            stmt.setInt(5, reservation.getNumberOfGuests());
            stmt.setString(6, reservation.getStatus());
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                ResultSet keys = stmt.getGeneratedKeys();
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to save reservation", e);
        }
        return -1;
    }

    public static boolean cancelReservation(int reservationID) {
        String sql = "UPDATE Reservation SET status = 'Cancelled' WHERE reservationID = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, reservationID);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to cancel reservation", e);
        }
        return false;
    }

    public static boolean checkOutReservation(int reservationID) {
        String checkSql = "SELECT status FROM Reservation WHERE reservationID = ?";
        String updateSql = "UPDATE Reservation SET status = 'CheckedOut' WHERE reservationID = ?";

        try (Connection conn = getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            checkStmt.setInt(1, reservationID);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    String status = rs.getString("status");
                    if ("CheckedOut".equalsIgnoreCase(status)) {
                        // Already checked out
                        return false;  // or handle differently if needed
                    }
                } else {
                    // Reservation not found
                    return false;
                }
            }

            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setInt(1, reservationID);
                return updateStmt.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to check out", e);
        }
        return false;
    }


    public static int getReservationIdByGuestId(int guestId) {
        String sql = "SELECT reservationID FROM Reservation WHERE guestID = ? AND status = 'CheckedOut' ORDER BY reservationID DESC LIMIT 1";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, guestId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("reservationID");
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to get reservation ID", e);
        }
        return -1;
    }

    public static int getRoomIdByReservationId(int reservationID) {
        String sql = "SELECT roomID FROM Reservation WHERE reservationID = ? ";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, reservationID);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("roomID");
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to get room ID", e);
        }
        return -1;
    }

    public static List<Reservation> searchReservationsByGuest(String nameOrPhone) {
        List<Reservation> reservations = new ArrayList<>();
        String sql = """
            SELECT r.* FROM Reservation r
            JOIN Guest g ON r.guestID = g.guestID
            WHERE g.name LIKE ? OR g.phoneNumber LIKE ?
        """;
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + nameOrPhone + "%");
            stmt.setString(2, "%" + nameOrPhone + "%");
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Reservation r = new Reservation(
                        rs.getInt("reservationID"),
                        rs.getInt("guestID"),
                        rs.getInt("roomID"),
                        LocalDate.parse(rs.getString("checkInDate")),
                        LocalDate.parse(rs.getString("checkOutDate")),
                        rs.getInt("numberOfGuests"),
                        rs.getString("status"),
                        rs.getString("specialRequest")
                );
                reservations.add(r);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Search failed", e);
        }
        return reservations;
    }

    // Feedback
    public static boolean isGuestEligibleForFeedback(String name, String phone) {
        String sql = "SELECT r.status FROM Guest g JOIN Reservation r ON g.guestID = r.guestID WHERE g.name = ? AND g.phoneNumber = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setString(2, phone);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                if ("CheckedOut".equalsIgnoreCase(rs.getString("status"))) return true;
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Eligibility check failed", e);
        }
        return false;
    }

    public static boolean saveFeedback(Feedback feedback) {
        String sql = "INSERT INTO Feedback (guestID, reservationID, comments, rating) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, feedback.getGuestID());
            stmt.setInt(2, feedback.getReservationID());
            stmt.setString(3, feedback.getComments());
            stmt.setInt(4, feedback.getRating());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to save feedback", e);
        }
        return false;
    }


    public static boolean validateAdminCredentials(String username, String password) {
        String sql = "SELECT * FROM Admin WHERE username = ? AND password = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            return rs.next(); // Returns true if a matching record is found
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to validate admin credentials", e);
            return false;
        }
    }

    public static Guest getGuestIdByReservationId(int reservationId) {
        String sql = """
        SELECT g.*
        FROM Guest g
        JOIN Reservation r ON g.guestID = r.guestID
        WHERE r.reservationID = ?
    """;

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, reservationId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Guest guest = new Guest();
                guest.setGuestID(rs.getInt("guestID"));
                guest.setName(rs.getString("name"));
                guest.setPhoneNumber(rs.getString("phoneNumber"));
                guest.setEmail(Optional.ofNullable(rs.getString("email")).orElse(""));
                guest.setAddress(Optional.ofNullable(rs.getString("address")).orElse(""));
                guest.setCity(Optional.ofNullable(rs.getString("city")).orElse(""));
                guest.setPostalCode(Optional.ofNullable(rs.getString("postalCode")).orElse(""));
                guest.setCountry(Optional.ofNullable(rs.getString("country")).orElse(""));

                String dobStr = rs.getString("dob");
                guest.setDob((dobStr != null && !dobStr.isEmpty()) ? LocalDate.parse(dobStr) : null);

                return guest;
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to get guest by reservation ID", e);
        }

        return null;
    }

    // Get Guest by guestID
    public static Guest getGuestById(int guestID) {
        String sql = "SELECT * FROM Guest WHERE guestID = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, guestID);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Guest guest = new Guest();
                guest.setGuestID(guestID);
                guest.setName(rs.getString("name"));
                guest.setPhoneNumber(rs.getString("phoneNumber"));

                // Optional fields default to ""
                guest.setEmail(Optional.ofNullable(rs.getString("email")).orElse(""));
                guest.setAddress(Optional.ofNullable(rs.getString("address")).orElse(""));
                guest.setCity(Optional.ofNullable(rs.getString("city")).orElse(""));
                guest.setPostalCode(Optional.ofNullable(rs.getString("postalCode")).orElse(""));
                guest.setCountry(Optional.ofNullable(rs.getString("country")).orElse(""));

                // dob optional
                String dobStr = rs.getString("dob");
                guest.setDob((dobStr != null && !dobStr.isEmpty()) ? LocalDate.parse(dobStr) : null);

                return guest;
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to get guest by ID", e);
        }
        return null;
    }


    // Get Reservation by reservationID
    public static Reservation getReservationById(int reservationID) {
        String sql = "SELECT * FROM Reservation WHERE reservationID = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, reservationID);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Reservation(
                        reservationID,
                        rs.getInt("guestID"),
                        rs.getInt("roomID"),
                        LocalDate.parse(rs.getString("checkInDate")),
                        LocalDate.parse(rs.getString("checkOutDate")),
                        rs.getInt("numberOfGuests"),
                        rs.getString("status"),
                        rs.getString("specialRequest")
                );
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to get reservation by ID", e);
        }
        return null;
    }

    // Get Room by roomID
    public static Room getRoomById(int roomID) {
        String sql = "SELECT * FROM Room WHERE roomID = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, roomID);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Room(
                        roomID,
                        RoomType.valueOf(rs.getString("roomType")),
                        rs.getInt("numBeds"),
                        rs.getDouble("price"),
                        rs.getString("status")
                );
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to get room by ID", e);
        }
        return null;
    }


    // Update Guest
    public static boolean updateGuest(Guest guest) {
        String sql = """
        UPDATE Guest SET
            name = ?, phoneNumber = ?, email = ?, address = ?,
            city = ?, postalCode = ?, country = ?, dob = ?
        WHERE guestID = ?
    """;
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, guest.getName());
            stmt.setString(2, guest.getPhoneNumber());
            stmt.setString(3, guest.getEmail());
            stmt.setString(4, guest.getAddress());
            stmt.setString(5, guest.getCity());
            stmt.setString(6, guest.getPostalCode());
            stmt.setString(7, guest.getCountry());
            stmt.setString(8, guest.getDob() != null ? guest.getDob().toString() : null);
            stmt.setInt(9, guest.getGuestID());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to update guest", e);
        }
        return false;
    }

    // Update Reservation
    public static boolean updateReservation(Reservation reservation) {
        String sql = """
        UPDATE Reservation SET
            roomID = ?, checkInDate = ?, checkOutDate = ?, numberOfGuests = ?, status = ?
        WHERE reservationID = ?
    """;
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, reservation.getRoomID());
            stmt.setString(2, reservation.getCheckInDate().toString());
            stmt.setString(3, reservation.getCheckOutDate().toString());
            stmt.setInt(4, reservation.getNumberOfGuests());
            stmt.setString(5, reservation.getStatus());
            stmt.setInt(6, reservation.getReservationID());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to update reservation", e);
        }
        return false;
    }


    public static boolean deleteReservationById(int reservationID) {
        String sql = "DELETE FROM Reservation WHERE reservationID = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, reservationID);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to delete reservation with ID: " + reservationID, e);
        }
        return false;
    }


    public static Integer getReservationIdByPhone(String phone) {
        String sql = "SELECT r.reservationID FROM Reservation r JOIN Guest g ON r.guestID = g.guestID WHERE g.phoneNumber =  ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, phone);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("reservationID");
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error fetching reservation by phone", e);
        }

        return null; // Not found
    }

    public static boolean generateBillForReservation(int reservationID, double discount) {
        String query = """
        SELECT r.roomID, rm.price, r.checkInDate, r.checkOutDate
        FROM Reservation r
        JOIN Room rm ON r.roomID = rm.roomID
        WHERE r.reservationID = ?
    """;

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, reservationID);
            ResultSet rs = stmt.executeQuery();

            if (!rs.next()) {
                logger.warning("Reservation ID not found: " + reservationID);
                return false;
            }

            double pricePerNight = rs.getDouble("price");
            LocalDate checkIn = LocalDate.parse(rs.getString("checkInDate"));
            LocalDate checkOut = LocalDate.parse(rs.getString("checkOutDate"));
            long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
            if (nights <= 0) nights = 1; // Fallback in case of bad data

            double amount = pricePerNight * nights;
            double tax = amount * 0.13;
            double total = amount + tax - discount;

            // Insert billing info
            String insert = """
            INSERT INTO Billing (reservationID, amount, tax, discount, totalAmount)
            VALUES (?, ?, ?, ?, ?)
        """;

            try (PreparedStatement insertStmt = conn.prepareStatement(insert)) {
                insertStmt.setInt(1, reservationID);
                insertStmt.setDouble(2, amount);
                insertStmt.setDouble(3, tax);
                insertStmt.setDouble(4, discount);
                insertStmt.setDouble(5, total);
                int rows = insertStmt.executeUpdate();
                return rows > 0;
            }

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error generating bill for reservation ID: " + reservationID, e);
            return false;
        }
    }

    public static Billing getBillByReservationId(int reservationId) {
        String sql = "SELECT * FROM Billing WHERE reservationId = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, reservationId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int billId = rs.getInt("billID");
                double amount = rs.getInt("amount");
                double tax = rs.getDouble("tax");
                double totalAmount = rs.getDouble("totalAmount");
                double discount = rs.getDouble("discount");

                return new Billing(billId, reservationId, totalAmount, discount,tax,amount);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error loading bill for reservation ID: " + reservationId, e);
            return null;
        }
        return null;

    }

    public static long calculateNights(LocalDate checkIn, LocalDate checkOut) {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }


}
