import java.util.LinkedList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

// =====================
// Booking Request
// =====================
class UC11BookingRequest {
    private String guestName;
    private String roomType;
    private int    nights;

    public UC11BookingRequest(String guestName, String roomType, int nights) {
        this.guestName = guestName;
        this.roomType  = roomType;
        this.nights    = nights;
    }

    public String getGuestName() { return guestName; }
    public String getRoomType()  { return roomType; }
    public int    getNights()    { return nights; }

    @Override
    public String toString() {
        return "Guest: " + guestName +
                " | Room Type: " + roomType +
                " | Nights: "    + nights;
    }
}

// =====================
// Shared Inventory
// =====================
class UC11SharedInventory {
    private Map<String, Integer> availabilityMap;
    private Set<String>          allocatedRoomIDs;
    private Map<String, Integer> roomCounters;

    public UC11SharedInventory() {
        availabilityMap  = new HashMap<>();
        allocatedRoomIDs = new HashSet<>();
        roomCounters     = new HashMap<>();
    }

    public void addRooms(String roomType, int count) {
        availabilityMap.put(roomType, count);
    }

    // Synchronized - Critical Section
    // Only one thread can allocate at a time - prevents double booking
    public synchronized String allocateRoom(String roomType) {
        int available = availabilityMap.getOrDefault(roomType, 0);

        if (available <= 0) {
            return null; // No rooms available
        }

        // Generate unique room ID
        int counter = roomCounters.getOrDefault(roomType, 100) + 1;
        roomCounters.put(roomType, counter);
        String roomID = roomType.toUpperCase() + "-" + counter;

        // Uniqueness check via Set
        if (allocatedRoomIDs.contains(roomID)) {
            return null; // Double booking prevented
        }

        // Atomic allocation + inventory update
        allocatedRoomIDs.add(roomID);
        availabilityMap.put(roomType, available - 1);

        return roomID;
    }

    public synchronized int getAvailability(String roomType) {
        return availabilityMap.getOrDefault(roomType, 0);
    }

    public synchronized void displayInventory() {
        System.out.println("\n===== Final Inventory =====");
        for (Map.Entry<String, Integer> entry : availabilityMap.entrySet()) {
            System.out.println("  Room Type: " + entry.getKey() +
                    " | Remaining: " + entry.getValue());
        }
        System.out.println("  Total Rooms Allocated: " + allocatedRoomIDs.size());
        System.out.println("===========================\n");
    }
}

// =====================
// Shared Booking Queue
// =====================
class UC11SharedBookingQueue {
    // Synchronized queue - shared mutable state
    private Queue<UC11BookingRequest> queue;

    public UC11SharedBookingQueue() {
        queue = new LinkedList<>();
    }

    // Synchronized add - thread safe enqueue
    public synchronized void addRequest(UC11BookingRequest request) {
        queue.offer(request);
    }

    // Synchronized poll - thread safe dequeue
    public synchronized UC11BookingRequest pollRequest() {
        return queue.poll();
    }

    public synchronized boolean isEmpty() {
        return queue.isEmpty();
    }

    public synchronized int size() {
        return queue.size();
    }
}

// =====================
// Booking Processor Thread
// =====================
class UC11BookingProcessor implements Runnable {
    private String                  processorName;
    private UC11SharedBookingQueue  sharedQueue;
    private UC11SharedInventory     sharedInventory;

    public UC11BookingProcessor(String processorName,
                                UC11SharedBookingQueue sharedQueue,
                                UC11SharedInventory    sharedInventory) {
        this.processorName   = processorName;
        this.sharedQueue     = sharedQueue;
        this.sharedInventory = sharedInventory;
    }

    @Override
    public void run() {
        while (true) {
            // Synchronized dequeue from shared queue
            UC11BookingRequest request = sharedQueue.pollRequest();

            if (request == null) break; // Queue exhausted

            String roomType = request.getRoomType();
            String guest    = request.getGuestName();

            // Critical section - synchronized allocation
            String roomID = sharedInventory.allocateRoom(roomType);

            if (roomID != null) {
                System.out.println("[" + processorName + "] " +
                        "✅ CONFIRMED | Guest: "  + guest +
                        " | Room ID: "            + roomID +
                        " | Nights: "             + request.getNights());
            } else {
                System.out.println("[" + processorName + "] " +
                        "❌ FAILED    | Guest: "  + guest +
                        " | Room Type: "          + roomType +
                        " - No availability.");
            }

            // Simulate processing delay to show concurrency
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        System.out.println("[" + processorName + "] Queue exhausted. Thread finishing.");
    }
}

// =====================
// Main
// =====================
public class UseCase11 {
    public static void main(String[] args) throws InterruptedException {

        // Step 1: Setup Shared Inventory
        UC11SharedInventory sharedInventory = new UC11SharedInventory();
        sharedInventory.addRooms("Single", 3);
        sharedInventory.addRooms("Double", 2);
        sharedInventory.addRooms("Suite",  1);
        sharedInventory.addRooms("Deluxe", 2);

        System.out.println("===== Initial Inventory =====");
        sharedInventory.displayInventory();

        // Step 2: Setup Shared Booking Queue
        UC11SharedBookingQueue sharedQueue = new UC11SharedBookingQueue();

        // Step 3: Simulate concurrent guest requests
        System.out.println("===== Guests Submitting Concurrent Booking Requests =====\n");

        sharedQueue.addRequest(new UC11BookingRequest("Alice",   "Single", 3));
        sharedQueue.addRequest(new UC11BookingRequest("Bob",     "Double", 2));
        sharedQueue.addRequest(new UC11BookingRequest("Charlie", "Suite",  5));
        sharedQueue.addRequest(new UC11BookingRequest("Diana",   "Single", 1));
        sharedQueue.addRequest(new UC11BookingRequest("Eve",     "Deluxe", 4));
        sharedQueue.addRequest(new UC11BookingRequest("Frank",   "Single", 2));
        sharedQueue.addRequest(new UC11BookingRequest("Grace",   "Double", 3));
        sharedQueue.addRequest(new UC11BookingRequest("Henry",   "Deluxe", 1));
        sharedQueue.addRequest(new UC11BookingRequest("Iris",    "Single", 2));  // Should fail
        sharedQueue.addRequest(new UC11BookingRequest("Jack",    "Suite",  3));  // Should fail

        System.out.println("Total Requests Queued: " + sharedQueue.size());

        // Step 4: Create processor threads - concurrent access
        System.out.println("\n===== Concurrent Booking Processing Started =====\n");

        Thread processor1 = new Thread(
                new UC11BookingProcessor("Processor-1", sharedQueue, sharedInventory));
        Thread processor2 = new Thread(
                new UC11BookingProcessor("Processor-2", sharedQueue, sharedInventory));
        Thread processor3 = new Thread(
                new UC11BookingProcessor("Processor-3", sharedQueue, sharedInventory));

        // Step 5: Start all threads simultaneously
        processor1.start();
        processor2.start();
        processor3.start();

        // Step 6: Wait for all threads to finish
        processor1.join();
        processor2.join();
        processor3.join();

        // Step 7: Display final state
        System.out.println("\n===== Concurrent Booking Processing Complete =====");
        sharedInventory.displayInventory();

        System.out.println("System state is consistent.");
        System.out.println("No double bookings occurred due to synchronized access.");
    }
}
