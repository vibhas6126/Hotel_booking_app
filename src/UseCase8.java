import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Reservation - Confirmed booking record
class UC8Reservation {
    private String reservationID;
    private String guestName;
    private String roomType;
    private String roomID;
    private int    nights;
    private double roomPricePerNight;
    private List<UC8AddOnService> addOnServices;

    public UC8Reservation(String reservationID, String guestName,
                          String roomType, String roomID,
                          int nights, double roomPricePerNight) {
        this.reservationID     = reservationID;
        this.guestName         = guestName;
        this.roomType          = roomType;
        this.roomID            = roomID;
        this.nights            = nights;
        this.roomPricePerNight = roomPricePerNight;
        this.addOnServices     = new ArrayList<>();
    }

    public void addService(UC8AddOnService service) {
        addOnServices.add(service);
    }

    public String getReservationID()          { return reservationID; }
    public String getGuestName()              { return guestName; }
    public String getRoomType()               { return roomType; }
    public String getRoomID()                 { return roomID; }
    public int    getNights()                 { return nights; }
    public double getRoomPricePerNight()      { return roomPricePerNight; }
    public List<UC8AddOnService> getServices(){ return addOnServices; }

    public double getRoomCost() {
        return roomPricePerNight * nights;
    }

    public double getAddOnCost() {
        double total = 0;
        for (UC8AddOnService s : addOnServices) total += s.getCost();
        return total;
    }

    public double getTotalCost() {
        return getRoomCost() + getAddOnCost();
    }

    @Override
    public String toString() {
        return "Reservation ID: " + reservationID +
                " | Guest: "       + guestName      +
                " | Room Type: "   + roomType        +
                " | Room ID: "     + roomID          +
                " | Nights: "      + nights          +
                " | Total Cost: $" + getTotalCost();
    }
}

// Add-On Service
class UC8AddOnService {
    private String serviceName;
    private double cost;

    public UC8AddOnService(String serviceName, double cost) {
        this.serviceName = serviceName;
        this.cost        = cost;
    }

    public String getServiceName() { return serviceName; }
    public double getCost()        { return cost; }

    @Override
    public String toString() {
        return serviceName + " ($" + cost + ")";
    }
}

// Booking History - ordered storage of confirmed reservations
class UC8BookingHistory {
    // List preserves insertion order - chronological audit trail
    private List<UC8Reservation> history;

    public UC8BookingHistory() {
        history = new ArrayList<>();
    }

    // Add confirmed reservation to history
    public void addBooking(UC8Reservation reservation) {
        history.add(reservation);
        System.out.println("✅ Booking recorded: " + reservation.getReservationID() +
                " | Guest: "            + reservation.getGuestName());
    }

    // Read-only retrieval - does not modify history
    public List<UC8Reservation> getHistory() {
        return new ArrayList<>(history); // Defensive copy
    }

    public int getTotalBookings() {
        return history.size();
    }
}

// Booking Report Service - generates reports from history
class UC8BookingReportService {
    private UC8BookingHistory bookingHistory;

    public UC8BookingReportService(UC8BookingHistory bookingHistory) {
        this.bookingHistory = bookingHistory;
    }

    // Full booking history report
    public void generateFullReport() {
        List<UC8Reservation> history = bookingHistory.getHistory();
        System.out.println("\n========== Full Booking History Report ==========");
        System.out.println("Total Bookings: " + history.size());
        System.out.println("-------------------------------------------------");

        if (history.isEmpty()) {
            System.out.println("No bookings found.");
        } else {
            for (UC8Reservation r : history) {
                System.out.println("\n" + r);
                if (!r.getServices().isEmpty()) {
                    System.out.println("  Add-On Services:");
                    for (UC8AddOnService s : r.getServices()) {
                        System.out.println("    - " + s);
                    }
                } else {
                    System.out.println("  Add-On Services: None");
                }
                System.out.println("  Room Cost   : $" + r.getRoomCost());
                System.out.println("  Add-On Cost : $" + r.getAddOnCost());
                System.out.println("  Total Cost  : $" + r.getTotalCost());
                System.out.println("-------------------------------------------------");
            }
        }
        System.out.println("=================================================\n");
    }

    // Summary report - revenue and room type breakdown
    public void generateSummaryReport() {
        List<UC8Reservation> history = bookingHistory.getHistory();
        System.out.println("\n========== Booking Summary Report ==========");

        double totalRevenue    = 0;
        double totalRoomRev    = 0;
        double totalAddOnRev   = 0;
        Map<String, Integer> roomTypeCount = new HashMap<>();

        for (UC8Reservation r : history) {
            totalRevenue  += r.getTotalCost();
            totalRoomRev  += r.getRoomCost();
            totalAddOnRev += r.getAddOnCost();
            roomTypeCount.put(r.getRoomType(),
                    roomTypeCount.getOrDefault(r.getRoomType(), 0) + 1);
        }

        System.out.println("Total Bookings      : " + history.size());
        System.out.println("Total Room Revenue  : $" + totalRoomRev);
        System.out.println("Total Add-On Revenue: $" + totalAddOnRev);
        System.out.println("Total Revenue       : $" + totalRevenue);
        System.out.println("\nRoom Type Breakdown:");
        for (Map.Entry<String, Integer> entry : roomTypeCount.entrySet()) {
            System.out.println("  " + entry.getKey() + ": " + entry.getValue() + " booking(s)");
        }
        System.out.println("============================================\n");
    }

    // Guest-specific booking lookup
    public void generateGuestReport(String guestName) {
        List<UC8Reservation> history = bookingHistory.getHistory();
        System.out.println("\n========== Guest Report: " + guestName + " ==========");
        boolean found = false;
        for (UC8Reservation r : history) {
            if (r.getGuestName().equalsIgnoreCase(guestName)) {
                System.out.println(r);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No bookings found for guest: " + guestName);
        }
        System.out.println("=============================================\n");
    }
}

// Main
public class UseCase8 {
    public static void main(String[] args) {

        // Step 1: Create Booking History
        UC8BookingHistory bookingHistory = new UC8BookingHistory();

        // Step 2: Create and confirm reservations (simulating UseCase6 output)
        System.out.println("===== Recording Confirmed Bookings =====\n");

        UC8Reservation r1 = new UC8Reservation("RES-001", "Alice",   "Single", "SINGLE-101", 3, 80.0);
        r1.addService(new UC8AddOnService("Breakfast",      15.0));
        r1.addService(new UC8AddOnService("Airport Pickup", 50.0));
        bookingHistory.addBooking(r1);

        UC8Reservation r2 = new UC8Reservation("RES-002", "Bob",     "Double", "DOUBLE-101", 2, 120.0);
        r2.addService(new UC8AddOnService("Breakfast", 15.0));
        r2.addService(new UC8AddOnService("Parking",   10.0));
        bookingHistory.addBooking(r2);

        UC8Reservation r3 = new UC8Reservation("RES-003", "Charlie", "Suite",  "SUITE-101",  5, 250.0);
        r3.addService(new UC8AddOnService("Spa Session",      80.0));
        r3.addService(new UC8AddOnService("Breakfast",        15.0));
        r3.addService(new UC8AddOnService("Laundry Service",  20.0));
        r3.addService(new UC8AddOnService("Airport Pickup",   50.0));
        bookingHistory.addBooking(r3);

        UC8Reservation r4 = new UC8Reservation("RES-004", "Eve",     "Single", "SINGLE-102", 4, 80.0);
        bookingHistory.addBooking(r4);

        UC8Reservation r5 = new UC8Reservation("RES-005", "Alice",   "Double", "DOUBLE-102", 2, 120.0);
        r5.addService(new UC8AddOnService("Spa Session", 80.0));
        bookingHistory.addBooking(r5);

        // Step 3: Generate Reports
        UC8BookingReportService reportService =
                new UC8BookingReportService(bookingHistory);

        // Full Report
        reportService.generateFullReport();

        // Summary Report
        reportService.generateSummaryReport();

        // Guest-Specific Report
        reportService.generateGuestReport("Alice");

        // Step 4: Confirm history not modified
        System.out.println("Total bookings in history (unchanged): " +
                bookingHistory.getTotalBookings());
    }
}