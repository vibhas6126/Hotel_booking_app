import java.util.HashMap;
import java.util.Map;

// UC4 prefix to avoid duplicate class conflict
class UC4Room {
    private String roomType;
    private double pricePerNight;
    private String amenities;

    public UC4Room(String roomType, double pricePerNight, String amenities) {
        this.roomType = roomType;
        this.pricePerNight = pricePerNight;
        this.amenities = amenities;
    }

    public String getRoomType() { return roomType; }
    public double getPricePerNight() { return pricePerNight; }
    public String getAmenities() { return amenities; }

    @Override
    public String toString() {
        return "Room Type: " + roomType +
                " | Price: $" + pricePerNight + "/night" +
                " | Amenities: " + amenities;
    }
}

class UC4Inventory {
    private Map<String, Integer> availabilityMap;

    public UC4Inventory() {
        availabilityMap = new HashMap<>();
    }

    public void addRooms(String roomType, int count) {
        availabilityMap.put(roomType, count);
    }

    public int getAvailability(String roomType) {
        return availabilityMap.getOrDefault(roomType, 0);
    }

    // Defensive copy - Read Only
    public Map<String, Integer> getAllAvailability() {
        return new HashMap<>(availabilityMap);
    }
}

class UC4SearchService {
    private UC4Inventory inventory;
    private Map<String, UC4Room> roomCatalog;

    public UC4SearchService(UC4Inventory inventory, Map<String, UC4Room> roomCatalog) {
        this.inventory = inventory;
        this.roomCatalog = roomCatalog;
    }

    public void searchAvailableRooms() {
        System.out.println("\n===== Available Rooms =====");

        Map<String, Integer> availabilitySnapshot = inventory.getAllAvailability();
        boolean anyAvailable = false;

        for (Map.Entry<String, Integer> entry : availabilitySnapshot.entrySet()) {
            String roomType = entry.getKey();
            int count = entry.getValue();

            // Validation: filter out rooms with 0 availability
            if (count > 0 && roomCatalog.containsKey(roomType)) {
                UC4Room room = roomCatalog.get(roomType);
                System.out.println(room + " | Available Rooms: " + count);
                anyAvailable = true;
            }
        }

        if (!anyAvailable) {
            System.out.println("No rooms are currently available.");
        }

        System.out.println("===========================\n");
    }
}

public class UseCase4 {
    public static void main(String[] args) {

        // Room Catalog setup
        Map<String, UC4Room> roomCatalog = new HashMap<>();
        roomCatalog.put("Single", new UC4Room("Single", 80.0,  "WiFi, TV"));
        roomCatalog.put("Double", new UC4Room("Double", 120.0, "WiFi, TV, Mini Bar"));
        roomCatalog.put("Suite",  new UC4Room("Suite",  250.0, "WiFi, TV, Mini Bar, Jacuzzi"));
        roomCatalog.put("Deluxe", new UC4Room("Deluxe", 180.0, "WiFi, TV, Sea View"));

        // Inventory setup
        UC4Inventory inventory = new UC4Inventory();
        inventory.addRooms("Single", 5);
        inventory.addRooms("Double", 3);
        inventory.addRooms("Suite",  0); // Unavailable
        inventory.addRooms("Deluxe", 2);

        // Search Service
        UC4SearchService searchService = new UC4SearchService(inventory, roomCatalog);

        // Guest searches
        System.out.println("Guest initiates a room search...");
        searchService.searchAvailableRooms();

        // Verify state unchanged
        System.out.println("Verifying system state is unchanged after search...");
        System.out.println("Single room availability: " + inventory.getAvailability("Single"));
        System.out.println("Suite availability: "       + inventory.getAvailability("Suite"));
        System.out.println("\nSystem state is intact. No modifications were made during search.");
    }
}