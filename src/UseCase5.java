import java.util.LinkedList;
import java.util.Queue;

// Reservation - represents a guest's booking intent
class UC5Reservation {
    private String guestName;
    private String roomType;
    private int nights;

    public UC5Reservation(String guestName, String roomType, int nights) {
        this.guestName = guestName;
        this.roomType = roomType;
        this.nights = nights;
    }

    public String getGuestName() { return guestName; }
    public String getRoomType() { return roomType; }
    public int getNights() { return nights; }

    @Override
    public String toString() {
        return "Guest: " + guestName +
                " | Room Type: " + roomType +
                " | Nights: " + nights;
    }
}

// Booking Request Queue - manages and orders incoming requests (FIFO)
class UC5BookingRequestQueue {
    private Queue<UC5Reservation> bookingQueue;

    public UC5BookingRequestQueue() {
        bookingQueue = new LinkedList<>();
    }

    // Add request to queue - preserves arrival order
    public void addRequest(UC5Reservation reservation) {
        bookingQueue.offer(reservation);
        System.out.println("Request added to queue --> " + reservation);
    }

    // Display all queued requests without modifying queue
    public void displayQueue() {
        System.out.println("\n===== Current Booking Request Queue (FIFO) =====");
        if (bookingQueue.isEmpty()) {
            System.out.println("No pending booking requests.");
        } else {
            int position = 1;
            for (UC5Reservation r : bookingQueue) {
                System.out.println("Position " + position++ + ": " + r);
            }
        }
        System.out.println("Total Requests in Queue: " + bookingQueue.size());
        System.out.println("================================================\n");
    }

    public Queue<UC5Reservation> getBookingQueue() {
        return bookingQueue;
    }
}

// Main
public class UseCase5 {
    public static void main(String[] args) {

        // Create Booking Request Queue
        UC5BookingRequestQueue requestQueue = new UC5BookingRequestQueue();

        System.out.println("===== Guests Submitting Booking Requests =====\n");

        // Guests submit booking requests
        requestQueue.addRequest(new UC5Reservation("Alice",   "Single", 3));
        requestQueue.addRequest(new UC5Reservation("Bob",     "Double", 2));
        requestQueue.addRequest(new UC5Reservation("Charlie", "Suite",  5));
        requestQueue.addRequest(new UC5Reservation("Diana",   "Deluxe", 1));
        requestQueue.addRequest(new UC5Reservation("Eve",     "Single", 4));

        // Display queued requests in arrival order
        requestQueue.displayQueue();

        // Confirm no inventory changes
        System.out.println("No inventory was modified. Requests are queued and awaiting processing.");
        System.out.println("Requests will be processed in FIFO order by the allocation system.");
    }
}