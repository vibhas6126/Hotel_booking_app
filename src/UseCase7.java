import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Add-On Service - represents an individual optional offering
class UC7AddOnService {
    private String serviceName;
    private double cost;

    public UC7AddOnService(String serviceName, double cost) {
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

// Reservation - Guest's confirmed booking
class UC7Reservation {
    private String reservationID;
    private String guestName;
    private String roomType;
    private int    nights;
    private double roomPricePerNight;

    public UC7Reservation(String reservationID, String guestName,
                          String roomType, int nights, double roomPricePerNight) {
        this.reservationID      = reservationID;
        this.guestName          = guestName;
        this.roomType           = roomType;
        this.nights             = nights;
        this.roomPricePerNight  = roomPricePerNight;
    }

    public String getReservationID()     { return reservationID; }
    public String getGuestName()         { return guestName; }
    public String getRoomType()          { return roomType; }
    public int    getNights()            { return nights; }
    public double getRoomPricePerNight() { return roomPricePerNight; }
    public double getRoomTotalCost()     { return roomPricePerNight * nights; }

    @Override
    public String toString() {
        return "Reservation ID: " + reservationID +
                " | Guest: "      + guestName      +
                " | Room Type: "  + roomType        +
                " | Nights: "     + nights          +
                " | Room Cost: $" + getRoomTotalCost();
    }
}

// Add-On Service Manager - manages reservation to services mapping
class UC7AddOnServiceManager {

    // One-to-Many: one reservation can have many services
    private Map<String, List<UC7AddOnService>> reservationServicesMap;

    public UC7AddOnServiceManager() {
        reservationServicesMap = new HashMap<>();
    }

    // Add a service to a reservation
    public void addService(String reservationID, UC7AddOnService service) {
        reservationServicesMap
                .computeIfAbsent(reservationID, k -> new ArrayList<>())
                .add(service);
        System.out.println("  ✔ Service added: " + service +
                " --> Reservation ID: " + reservationID);
    }

    // Calculate total add-on cost for a reservation
    public double calculateAddOnCost(String reservationID) {
        List<UC7AddOnService> services =
                reservationServicesMap.getOrDefault(reservationID, new ArrayList<>());
        double total = 0;
        for (UC7AddOnService service : services) {
            total += service.getCost();
        }
        return total;
    }

    // Display services and cost summary for a reservation
    public void displayServicesForReservation(UC7Reservation reservation) {
        String reservationID = reservation.getReservationID();
        List<UC7AddOnService> services =
                reservationServicesMap.getOrDefault(reservationID, new ArrayList<>());

        System.out.println("\n----- Booking Summary -----");
        System.out.println(reservation);

        if (services.isEmpty()) {
            System.out.println("  No add-on services selected.");
        } else {
            System.out.println("  Add-On Services:");
            for (UC7AddOnService service : services) {
                System.out.println("    - " + service);
            }
        }

        double addOnCost   = calculateAddOnCost(reservationID);
        double roomCost    = reservation.getRoomTotalCost();
        double totalCost   = roomCost + addOnCost;

        System.out.println("  Room Cost   : $" + roomCost);
        System.out.println("  Add-On Cost : $" + addOnCost);
        System.out.println("  Total Cost  : $" + totalCost);
        System.out.println("---------------------------");
    }

    // Display all reservations and their services
    public void displayAllServices(List<UC7Reservation> reservations) {
        System.out.println("\n===== Full Booking & Add-On Summary =====");
        for (UC7Reservation reservation : reservations) {
            displayServicesForReservation(reservation);
        }
        System.out.println("=========================================\n");
    }
}

// Main
public class UseCase7 {
    public static void main(String[] args) {

        // Step 1: Define available add-on services
        UC7AddOnService breakfast    = new UC7AddOnService("Breakfast",         15.0);
        UC7AddOnService airportPickup= new UC7AddOnService("Airport Pickup",    50.0);
        UC7AddOnService spa          = new UC7AddOnService("Spa Session",       80.0);
        UC7AddOnService laundry      = new UC7AddOnService("Laundry Service",   20.0);
        UC7AddOnService parking      = new UC7AddOnService("Parking",           10.0);

        // Step 2: Create confirmed reservations (from UseCase6)
        UC7Reservation r1 = new UC7Reservation("RES-001", "Alice",   "Single", 3, 80.0);
        UC7Reservation r2 = new UC7Reservation("RES-002", "Bob",     "Double", 2, 120.0);
        UC7Reservation r3 = new UC7Reservation("RES-003", "Charlie", "Suite",  5, 250.0);
        UC7Reservation r4 = new UC7Reservation("RES-004", "Eve",     "Single", 4, 80.0);

        List<UC7Reservation> reservations = new ArrayList<>();
        reservations.add(r1);
        reservations.add(r2);
        reservations.add(r3);
        reservations.add(r4);

        // Step 3: Create Add-On Service Manager
        UC7AddOnServiceManager serviceManager = new UC7AddOnServiceManager();

        // Step 4: Guests select add-on services
        System.out.println("===== Guests Selecting Add-On Services =====\n");

        System.out.println("Alice selecting services:");
        serviceManager.addService("RES-001", breakfast);
        serviceManager.addService("RES-001", airportPickup);

        System.out.println("\nBob selecting services:");
        serviceManager.addService("RES-002", breakfast);
        serviceManager.addService("RES-002", parking);

        System.out.println("\nCharlie selecting services:");
        serviceManager.addService("RES-003", spa);
        serviceManager.addService("RES-003", breakfast);
        serviceManager.addService("RES-003", laundry);
        serviceManager.addService("RES-003", airportPickup);

        System.out.println("\nEve selecting services:");
        System.out.println("  No add-on services selected.");

        // Step 5: Display full summary
        serviceManager.displayAllServices(reservations);

        // Step 6: Confirm core state unchanged
        System.out.println("Core booking and inventory state remain unchanged.");
        System.out.println("Add-on services are managed independently.");
    }
}