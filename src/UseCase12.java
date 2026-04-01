import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// =====================
// Reservation
// =====================
class UC12Reservation {
    private String reservationID;
    private String guestName;
    private String roomType;
    private String roomID;
    private int    nights;
    private double roomPricePerNight;
    private String status; // CONFIRMED or CANCELLED

    public UC12Reservation(String reservationID, String guestName,
                           String roomType,       String roomID,
                           int nights,            double roomPricePerNight,
                           String status) {
        this.reservationID     = reservationID;
        this.guestName         = guestName;
        this.roomType          = roomType;
        this.roomID            = roomID;
        this.nights            = nights;
        this.roomPricePerNight = roomPricePerNight;
        this.status            = status;
    }

    public String getReservationID()     { return reservationID; }
    public String getGuestName()         { return guestName; }
    public String getRoomType()          { return roomType; }
    public String getRoomID()            { return roomID; }
    public int    getNights()            { return nights; }
    public double getRoomPricePerNight() { return roomPricePerNight; }
    public String getStatus()            { return status; }
    public double getTotalCost()         { return roomPricePerNight * nights; }

    // Serialize to CSV line
    public String serialize() {
        return reservationID + "," +
                guestName     + "," +
                roomType      + "," +
                roomID        + "," +
                nights        + "," +
                roomPricePerNight + "," +
                status;
    }

    // Deserialize from CSV line
    public static UC12Reservation deserialize(String line) {
        String[] parts = line.split(",");
        return new UC12Reservation(
                parts[0],                        // reservationID
                parts[1],                        // guestName
                parts[2],                        // roomType
                parts[3],                        // roomID
                Integer.parseInt(parts[4]),      // nights
                Double.parseDouble(parts[5]),    // roomPricePerNight
                parts[6]                         // status
        );
    }

    @Override
    public String toString() {
        return "Reservation ID: " + reservationID +
                " | Guest: "       + guestName      +
                " | Room Type: "   + roomType        +
                " | Room ID: "     + roomID          +
                " | Nights: "      + nights          +
                " | Total Cost: $" + getTotalCost()  +
                " | Status: "      + status;
    }
}

// =====================
// Inventory Snapshot
// =====================
class UC12InventorySnapshot {
    private Map<String, Integer> availabilityMap;

    public UC12InventorySnapshot() {
        availabilityMap = new HashMap<>();
    }

    public void setAvailability(String roomType, int count) {
        availabilityMap.put(roomType, count);
    }

    public int getAvailability(String roomType) {
        return availabilityMap.getOrDefault(roomType, 0);
    }

    public Map<String, Integer> getAvailabilityMap() {
        return availabilityMap;
    }

    public void displayInventory() {
        System.out.println("\n===== Inventory State =====");
        for (Map.Entry<String, Integer> entry : availabilityMap.entrySet()) {
            System.out.println("  Room Type: " + entry.getKey() +
                    " | Available: " + entry.getValue());
        }
        System.out.println("===========================\n");
    }
}

// =====================
// Persistence Service
// =====================
class UC12PersistenceService {

    private static final String BOOKING_FILE   = "bookings.txt";
    private static final String INVENTORY_FILE = "inventory.txt";

    // ---- SAVE ----

    // Serialize and write bookings to file
    public void saveBookings(List<UC12Reservation> bookings) {
        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(BOOKING_FILE))) {
            for (UC12Reservation r : bookings) {
                writer.write(r.serialize());
                writer.newLine();
            }
            System.out.println("💾 Booking history saved to '" +
                    BOOKING_FILE + "' (" +
                    bookings.size() + " records).");
        } catch (IOException e) {
            System.out.println("❌ Error saving bookings: " + e.getMessage());
        }
    }

    // Serialize and write inventory to file
    public void saveInventory(UC12InventorySnapshot snapshot) {
        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(INVENTORY_FILE))) {
            for (Map.Entry<String, Integer> entry :
                    snapshot.getAvailabilityMap().entrySet()) {
                writer.write(entry.getKey() + "," + entry.getValue());
                writer.newLine();
            }
            System.out.println("💾 Inventory state saved to '" +
                    INVENTORY_FILE + "' (" +
                    snapshot.getAvailabilityMap().size() +
                    " room types).");
        } catch (IOException e) {
            System.out.println("❌ Error saving inventory: " + e.getMessage());
        }
    }

    // ---- LOAD ----

    // Deserialize bookings from file - Failure Tolerant
    public List<UC12Reservation> loadBookings() {
        List<UC12Reservation> bookings = new ArrayList<>();
        try (BufferedReader reader =
                     new BufferedReader(new FileReader(BOOKING_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    bookings.add(UC12Reservation.deserialize(line));
                }
            }
            System.out.println("📂 Booking history loaded from '" +
                    BOOKING_FILE + "' (" +
                    bookings.size() + " records).");
        } catch (IOException e) {
            // Failure Tolerance - handle missing file gracefully
            System.out.println("⚠️  Booking file not found. " +
                    "Starting with empty booking history.");
        }
        return bookings;
    }

    // Deserialize inventory from file - Failure Tolerant
    public UC12InventorySnapshot loadInventory() {
        UC12InventorySnapshot snapshot = new UC12InventorySnapshot();
        try (BufferedReader reader =
                     new BufferedReader(new FileReader(INVENTORY_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    String[] parts = line.split(",");
                    snapshot.setAvailability(parts[0],
                            Integer.parseInt(parts[1]));
                }
            }
            System.out.println("📂 Inventory state loaded from '" +
                    INVENTORY_FILE + "' (" +
                    snapshot.getAvailabilityMap().size() +
                    " room types).");
        } catch (IOException e) {
            // Failure Tolerance - handle missing file gracefully
            System.out.println("⚠️  Inventory file not found. " +
                    "Starting with default inventory.");
            // Default inventory on missing file
            snapshot.setAvailability("Single", 5);
            snapshot.setAvailability("Double", 3);
            snapshot.setAvailability("Suite",  2);
            snapshot.setAvailability("Deluxe", 2);
        }
        return snapshot;
    }
}

// =====================
// System State Manager
// =====================
class UC12SystemStateManager {
    private List<UC12Reservation>  bookingHistory;
    private UC12InventorySnapshot  inventorySnapshot;
    private UC12PersistenceService persistenceService;

    public UC12SystemStateManager() {
        this.bookingHistory     = new ArrayList<>();
        this.inventorySnapshot  = new UC12InventorySnapshot();
        this.persistenceService = new UC12PersistenceService();
    }

    // Add a confirmed booking to history
    public void addBooking(UC12Reservation reservation) {
        bookingHistory.add(reservation);
        // Update inventory snapshot
        int current = inventorySnapshot.getAvailability(
                reservation.getRoomType());
        inventorySnapshot.setAvailability(
                reservation.getRoomType(),
                Math.max(0, current - 1));
    }

    public void setInitialInventory(UC12InventorySnapshot snapshot) {
        this.inventorySnapshot = snapshot;
    }

    // Simulate system shutdown - save state
    public void shutdown() {
        System.out.println("\n===== System Shutdown - Saving State =====");
        persistenceService.saveBookings(bookingHistory);
        persistenceService.saveInventory(inventorySnapshot);
        System.out.println("✅ System state saved successfully.");
        System.out.println("==========================================\n");
    }

    // Simulate system startup - restore state
    public void startup() {
        System.out.println("\n===== System Startup - Restoring State =====");
        bookingHistory    = persistenceService.loadBookings();
        inventorySnapshot = persistenceService.loadInventory();
        System.out.println("✅ System state restored successfully.");
        System.out.println("============================================\n");
    }

    public void displayBookingHistory() {
        System.out.println("===== Restored Booking History =====");
        if (bookingHistory.isEmpty()) {
            System.out.println("  No bookings found.");
        } else {
            for (UC12Reservation r : bookingHistory) {
                System.out.println("  " + r);
            }
        }
        System.out.println("====================================\n");
    }

    public void displayInventory() {
        inventorySnapshot.displayInventory();
    }
}

// =====================
// Main
// =====================
public class UseCase12 {
    public static void main(String[] args) {

        // ============================================
        // PHASE 1: System Running - Build State
        // ============================================
        System.out.println("============================================");
        System.out.println("  PHASE 1: System Running - Building State  ");
        System.out.println("============================================\n");

        UC12SystemStateManager systemManager = new UC12SystemStateManager();

        // Set up initial inventory
        UC12InventorySnapshot initialInventory = new UC12InventorySnapshot();
        initialInventory.setAvailability("Single", 5);
        initialInventory.setAvailability("Double", 3);
        initialInventory.setAvailability("Suite",  2);
        initialInventory.setAvailability("Deluxe", 2);
        systemManager.setInitialInventory(initialInventory);

        System.out.println("===== Initial Inventory =====");
        systemManager.displayInventory();

        // Simulate confirmed bookings
        System.out.println("===== Confirming Bookings =====\n");

        UC12Reservation r1 = new UC12Reservation(
                "RES-001", "Alice",   "Single", "SINGLE-101", 3, 80.0,  "CONFIRMED");
        UC12Reservation r2 = new UC12Reservation(
                "RES-002", "Bob",     "Double", "DOUBLE-101", 2, 120.0, "CONFIRMED");
        UC12Reservation r3 = new UC12Reservation(
                "RES-003", "Charlie", "Suite",  "SUITE-101",  5, 250.0, "CONFIRMED");
        UC12Reservation r4 = new UC12Reservation(
                "RES-004", "Diana",   "Deluxe", "DELUXE-101", 1, 180.0, "CANCELLED");
        UC12Reservation r5 = new UC12Reservation(
                "RES-005", "Eve",     "Single", "SINGLE-102", 4, 80.0,  "CONFIRMED");

        systemManager.addBooking(r1);
        System.out.println("  ✅ Booking added: " + r1.getReservationID() +
                " | " + r1.getGuestName());
        systemManager.addBooking(r2);
        System.out.println("  ✅ Booking added: " + r2.getReservationID() +
                " | " + r2.getGuestName());
        systemManager.addBooking(r3);
        System.out.println("  ✅ Booking added: " + r3.getReservationID() +
                " | " + r3.getGuestName());
        systemManager.addBooking(r4);
        System.out.println("  ✅ Booking added: " + r4.getReservationID() +
                " | " + r4.getGuestName());
        systemManager.addBooking(r5);
        System.out.println("  ✅ Booking added: " + r5.getReservationID() +
                " | " + r5.getGuestName());

        System.out.println("\n===== Inventory Before Shutdown =====");
        systemManager.displayInventory();

        // Simulate shutdown - serialize and persist
        systemManager.shutdown();

        // ============================================
        // PHASE 2: System Restart - Recover State
        // ============================================
        System.out.println("============================================");
        System.out.println("  PHASE 2: System Restart - Recovering State");
        System.out.println("============================================");

        UC12SystemStateManager recoveredManager = new UC12SystemStateManager();

        // Simulate startup - deserialize and restore
        recoveredManager.startup();

        // Display recovered state
        recoveredManager.displayBookingHistory();

        System.out.println("===== Recovered Inventory =====");
        recoveredManager.displayInventory();

        // ============================================
        // PHASE 3: Failure Tolerance Test
        // ============================================
        System.out.println("============================================");
        System.out.println("  PHASE 3: Failure Tolerance - Missing File  ");
        System.out.println("============================================");

        // Delete files to simulate missing persistence data
        new java.io.File("bookings.txt").delete();
        new java.io.File("inventory.txt").delete();
        System.out.println("\n⚠️  Persistence files deleted to simulate crash.\n");

        UC12SystemStateManager freshManager = new UC12SystemStateManager();
        freshManager.startup();

        System.out.println("===== Default Inventory After Recovery =====");
        freshManager.displayInventory();

        System.out.println("System started safely with default state.");
        System.out.println("No crash occurred due to missing files.");
    }
}