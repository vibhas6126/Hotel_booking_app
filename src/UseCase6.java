import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

// Reservation - Guest's booking intent
class UC6Reservation {
    private String guestName;
    private String roomType;
    private int nights;

    public UC6Reservation(String guestName, String roomType, int nights) {
        this.guestName = guestName;
        this.roomType  = roomType;
        this.nights    = nights;
    }

    public String getGuestName() { return guestName; }
    public String getRoomType()  { return roomType; }
    public int getNights()       { return nights; }

    @Override
    public String toString() {
        return "Guest: " + guestName +
                " | Room Type: " + roomType +
                " | Nights: " + nights;
    }
}

// Inventory Service - maintains room availability
class UC6InventoryService {
    private Map<String, Integer> availabilityMap;

    public UC6InventoryService() {
        availabilityMap = new HashMap<>();
    }

    public void addRooms(String roomType, int count) {
        availabilityMap.put(roomType, count);
    }

    public int getAvailability(String roomType) {
        return availabilityMap.getOrDefault(roomType, 0);
    }

    // Decrement inventory immediately after allocation
    public boolean decrementRoom(String roomType) {
        int current = getAvailability(roomType);
        if (current > 0) {
            availabilityMap.put(roomType, current - 1);
            return true;
        }
        return false;
    }

    public void displayInventory() {
        System.out.println("\n===== Current Inventory =====");
        for (Map.Entry<String, Integer> entry : availabilityMap.entrySet()) {
            System.out.println("Room Type: " + entry.getKey() +
                    " | Remaining: " + entry.getValue());
        }
        System.out.println("=============================\n");
    }
}

// Booking Service - processes queue & allocates rooms
class UC6BookingService {
    private UC6InventoryService inventoryService;

    // Set to enforce uniqueness of room IDs - prevents double booking
    private Set<String> allocatedRoomIDs;

    // Map each room type to its allocated room IDs
    private Map<String, Set<String>> roomTypeAllocations;

    // Counter per room type for generating unique IDs
    private Map<String, Integer> roomCounters;

    public UC6BookingService(UC6InventoryService inventoryService) {
        this.inventoryService    = inventoryService;
        this.allocatedRoomIDs    = new HashSet<>();
        this.roomTypeAllocations = new HashMap<>();
        this.roomCounters        = new HashMap<>();
    }

    // Generate unique room ID e.g. SINGLE-101, DOUBLE-101
    private String generateRoomID(String roomType) {
        int counter = roomCounters.getOrDefault(roomType, 100) + 1;
        roomCounters.put(roomType, counter);
        return roomType.toUpperCase() + "-" + counter;
    }

    // Process a single booking request - Atomic Logical Operation
    public void processRequest(UC6Reservation reservation) {
        String roomType = reservation.getRoomType();
        String guest    = reservation.getGuestName();

        System.out.println("\nProcessing --> " + reservation);

        // Step 1: Check availability
        if (inventoryService.getAvailability(roomType) <= 0) {
            System.out.println("❌ Booking FAILED for " + guest +
                    " - No availability for " + roomType);
            return;
        }

        // Step 2: Generate unique room ID
        String roomID = generateRoomID(roomType);

        // Step 3: Uniqueness check via Set
        if (allocatedRoomIDs.contains(roomID)) {
            System.out.println("❌ Booking FAILED for " + guest +
                    " - Room ID " + roomID + " already allocated!");
            return;
        }

        // Step 4: Record room ID in Set - prevents reuse
        allocatedRoomIDs.add(roomID);

        // Step 5: Track allocation per room type
        roomTypeAllocations
                .computeIfAbsent(roomType, k -> new HashSet<>())
                .add(roomID);

        // Step 6: Decrement inventory immediately
        inventoryService.decrementRoom(roomType);

        System.out.println("✅ Booking CONFIRMED for " + guest +
                " | Assigned Room ID: " + roomID +
                " | Nights: " + reservation.getNights());
    }

    // Process all requests from the queue in FIFO order
    public void processQueue(Queue<UC6Reservation> bookingQueue) {
        System.out.println("\n===== Processing Booking Request Queue =====");
        while (!bookingQueue.isEmpty()) {
            UC6Reservation reservation = bookingQueue.poll(); // Dequeue FIFO
            processRequest(reservation);
        }
        System.out.println("\n===== All Requests Processed =====");
    }

    public void displayAllocations() {
        System.out.println("\n===== Room Allocations Summary =====");
        for (Map.Entry<String, Set<String>> entry : roomTypeAllocations.entrySet()) {
            System.out.println("Room Type: " + entry.getKey() +
                    " | Allocated IDs: " + entry.getValue());
        }
        System.out.println("Total Rooms Allocated: " + allocatedRoomIDs.size());
        System.out.println("====================================\n");
    }
}

// Main
public class UseCase6 {
    public static void main(String[] args) {

        // Step 1: Setup Inventory
        UC6InventoryService inventoryService = new UC6InventoryService();
        inventoryService.addRooms("Single", 2);
        inventoryService.addRooms("Double", 1);
        inventoryService.addRooms("Suite",  1);
        inventoryService.addRooms("Deluxe", 0); // Unavailable

        System.out.println("===== Initial Inventory =====");
        inventoryService.displayInventory();

        // Step 2: Setup Booking Request Queue (FIFO - from UseCase5)
        Queue<UC6Reservation> bookingQueue = new LinkedList<>();
        bookingQueue.offer(new UC6Reservation("Alice",   "Single", 3));
        bookingQueue.offer(new UC6Reservation("Bob",     "Double", 2));
        bookingQueue.offer(new UC6Reservation("Charlie", "Suite",  5));
        bookingQueue.offer(new UC6Reservation("Diana",   "Deluxe", 1)); // Should fail
        bookingQueue.offer(new UC6Reservation("Eve",     "Single", 4));
        bookingQueue.offer(new UC6Reservation("Frank",   "Single", 2)); // Should fail - no availability

        System.out.println("Booking Requests Queued: " + bookingQueue.size());

        // Step 3: Process Queue
        UC6BookingService bookingService = new UC6BookingService(inventoryService);
        bookingService.processQueue(bookingQueue);

        // Step 4: Display Results
        bookingService.displayAllocations();

        System.out.println("===== Updated Inventory After Allocation =====");
        inventoryService.displayInventory();
    }
}