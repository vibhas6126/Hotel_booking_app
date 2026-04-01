import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

// =====================
// Reservation
// =====================
class UC10Reservation {
    private String reservationID;
    private String guestName;
    private String roomType;
    private String roomID;
    private int    nights;
    private double roomPricePerNight;
    private boolean cancelled;

    public UC10Reservation(String reservationID, String guestName,
                           String roomType, String roomID,
                           int nights, double roomPricePerNight) {
        this.reservationID     = reservationID;
        this.guestName         = guestName;
        this.roomType          = roomType;
        this.roomID            = roomID;
        this.nights            = nights;
        this.roomPricePerNight = roomPricePerNight;
        this.cancelled         = false;
    }

    public String  getReservationID()    { return reservationID; }
    public String  getGuestName()        { return guestName; }
    public String  getRoomType()         { return roomType; }
    public String  getRoomID()           { return roomID; }
    public int     getNights()           { return nights; }
    public double  getRoomPricePerNight(){ return roomPricePerNight; }
    public boolean isCancelled()         { return cancelled; }
    public void    setCancelled()        { this.cancelled = true; }

    public double getTotalCost() {
        return roomPricePerNight * nights;
    }

    @Override
    public String toString() {
        return "Reservation ID: " + reservationID +
                " | Guest: "       + guestName      +
                " | Room Type: "   + roomType        +
                " | Room ID: "     + roomID          +
                " | Nights: "      + nights          +
                " | Total Cost: $" + getTotalCost()  +
                " | Status: "      + (cancelled ? "CANCELLED" : "CONFIRMED");
    }
}

// =====================
// Inventory Service
// =====================
class UC10InventoryService {
    private Map<String, Integer> availabilityMap;

    public UC10InventoryService() {
        availabilityMap = new HashMap<>();
    }

    public void addRooms(String roomType, int count) {
        availabilityMap.put(roomType, count);
    }

    public int getAvailability(String roomType) {
        return availabilityMap.getOrDefault(roomType, 0);
    }

    // Decrement on booking
    public boolean decrementRoom(String roomType) {
        int current = getAvailability(roomType);
        if (current <= 0) return false;
        availabilityMap.put(roomType, current - 1);
        return true;
    }

    // Increment on cancellation - Inventory Restoration
    public void incrementRoom(String roomType) {
        availabilityMap.put(roomType,
                availabilityMap.getOrDefault(roomType, 0) + 1);
        System.out.println("  ♻️  Inventory restored for room type: " +
                roomType + " | New availability: " +
                getAvailability(roomType));
    }

    public void displayInventory() {
        System.out.println("\n===== Current Inventory =====");
        for (Map.Entry<String, Integer> entry : availabilityMap.entrySet()) {
            System.out.println("  Room Type: " + entry.getKey() +
                    " | Available: " + entry.getValue());
        }
        System.out.println("=============================\n");
    }
}

// =====================
// Booking Registry
// =====================
class UC10BookingRegistry {
    private Map<String, UC10Reservation> reservations;

    public UC10BookingRegistry() {
        reservations = new HashMap<>();
    }

    public void registerBooking(UC10Reservation reservation) {
        reservations.put(reservation.getReservationID(), reservation);
    }

    public UC10Reservation getReservation(String reservationID) {
        return reservations.get(reservationID);
    }

    public boolean exists(String reservationID) {
        return reservations.containsKey(reservationID);
    }

    public void displayAllBookings() {
        System.out.println("\n===== Booking Registry =====");
        if (reservations.isEmpty()) {
            System.out.println("  No bookings found.");
        } else {
            for (UC10Reservation r : reservations.values()) {
                System.out.println("  " + r);
            }
        }
        System.out.println("============================\n");
    }
}

// =====================
// Cancellation Service
// =====================
class UC10CancellationService {
    private UC10InventoryService inventory;
    private UC10BookingRegistry  registry;

    // Stack - LIFO rollback tracking of released room IDs
    private Stack<String> rollbackStack;

    public UC10CancellationService(UC10InventoryService inventory,
                                   UC10BookingRegistry  registry) {
        this.inventory     = inventory;
        this.registry      = registry;
        this.rollbackStack = new Stack<>();
    }

    // Cancel a booking - controlled rollback
    public void cancelBooking(String reservationID) {
        System.out.println("\nCancellation Request --> Reservation ID: " + reservationID);

        // Step 1: Validate reservation exists
        if (!registry.exists(reservationID)) {
            System.out.println("  ❌ Cancellation FAILED: Reservation ID '" +
                    reservationID + "' does not exist.");
            return;
        }

        UC10Reservation reservation = registry.getReservation(reservationID);

        // Step 2: Validate not already cancelled
        if (reservation.isCancelled()) {
            System.out.println("  ❌ Cancellation FAILED: Reservation ID '" +
                    reservationID +
                    "' has already been cancelled.");
            return;
        }

        // Step 3: Push room ID onto rollback stack - LIFO tracking
        String roomID    = reservation.getRoomID();
        String roomType  = reservation.getRoomType();
        rollbackStack.push(roomID);
        System.out.println("  📥 Room ID pushed to rollback stack: " + roomID);

        // Step 4: Restore inventory immediately
        inventory.incrementRoom(roomType);

        // Step 5: Mark reservation as cancelled - Controlled Mutation
        reservation.setCancelled();

        System.out.println("  ✅ Cancellation CONFIRMED for Guest: " +
                reservation.getGuestName()                 +
                " | Room ID: "   + roomID                  +
                " | Room Type: " + roomType);
    }

    // Display rollback stack - LIFO order
    public void displayRollbackStack() {
        System.out.println("\n===== Rollback Stack (LIFO) =====");
        if (rollbackStack.isEmpty()) {
            System.out.println("  Rollback stack is empty.");
        } else {
            System.out.println("  Released Room IDs (top = most recent):");
            Stack<String> temp = (Stack<String>) rollbackStack.clone();
            int position = 1;
            while (!temp.isEmpty()) {
                System.out.println("  " + position++ + ". " + temp.pop());
            }
        }
        System.out.println("=================================\n");
    }
}

// =====================
// Main
// =====================
public class UseCase10 {
    public static void main(String[] args) {

        // Step 1: Setup Inventory
        UC10InventoryService inventory = new UC10InventoryService();
        inventory.addRooms("Single", 1);
        inventory.addRooms("Double", 1);
        inventory.addRooms("Suite",  1);
        inventory.addRooms("Deluxe", 1);

        System.out.println("===== Initial Inventory =====");
        inventory.displayInventory();

        // Step 2: Register confirmed bookings (simulating UseCase6 output)
        UC10BookingRegistry registry = new UC10BookingRegistry();

        registry.registerBooking(new UC10Reservation(
                "RES-001", "Alice",   "Single", "SINGLE-101", 3, 80.0));
        registry.registerBooking(new UC10Reservation(
                "RES-002", "Bob",     "Double", "DOUBLE-101", 2, 120.0));
        registry.registerBooking(new UC10Reservation(
                "RES-003", "Charlie", "Suite",  "SUITE-101",  5, 250.0));
        registry.registerBooking(new UC10Reservation(
                "RES-004", "Diana",   "Deluxe", "DELUXE-101", 1, 180.0));

        // Decrement inventory to reflect confirmed bookings
        inventory.decrementRoom("Single");
        inventory.decrementRoom("Double");
        inventory.decrementRoom("Suite");
        inventory.decrementRoom("Deluxe");

        System.out.println("===== Inventory After Bookings =====");
        inventory.displayInventory();

        System.out.println("===== Initial Booking Registry =====");
        registry.displayAllBookings();

        // Step 3: Cancellation Service
        UC10CancellationService cancellationService =
                new UC10CancellationService(inventory, registry);

        System.out.println("===== Processing Cancellation Requests =====");

        // ✅ Valid cancellation
        cancellationService.cancelBooking("RES-002");

        // ✅ Valid cancellation
        cancellationService.cancelBooking("RES-004");

        // ❌ Already cancelled
        cancellationService.cancelBooking("RES-002");

        // ❌ Non-existent reservation
        cancellationService.cancelBooking("RES-999");

        // ✅ Valid cancellation
        cancellationService.cancelBooking("RES-001");

        // Step 4: Display rollback stack
        cancellationService.displayRollbackStack();

        // Step 5: Display updated registry
        System.out.println("===== Updated Booking Registry =====");
        registry.displayAllBookings();

        // Step 6: Display restored inventory
        System.out.println("===== Inventory After Cancellations =====");
        inventory.displayInventory();
    }
}