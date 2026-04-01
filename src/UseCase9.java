import java.util.HashMap;
import java.util.Map;

// =====================
// Custom Exceptions
// =====================

// Thrown when room type is invalid or unrecognized
class InvalidRoomTypeException extends Exception {
    public InvalidRoomTypeException(String message) {
        super(message);
    }
}

// Thrown when requested nights is invalid
class InvalidNightsException extends Exception {
    public InvalidNightsException(String message) {
        super(message);
    }
}

// Thrown when guest name is invalid
class InvalidGuestNameException extends Exception {
    public InvalidGuestNameException(String message) {
        super(message);
    }
}

// Thrown when room is not available
class RoomNotAvailableException extends Exception {
    public RoomNotAvailableException(String message) {
        super(message);
    }
}

// Thrown when inventory goes to invalid state
class InvalidInventoryStateException extends Exception {
    public InvalidInventoryStateException(String message) {
        super(message);
    }
}

// =====================
// Booking Request
// =====================
class UC9BookingRequest {
    private String guestName;
    private String roomType;
    private int    nights;

    public UC9BookingRequest(String guestName, String roomType, int nights) {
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
// Inventory
// =====================
class UC9Inventory {
    private Map<String, Integer> availabilityMap;

    public UC9Inventory() {
        availabilityMap = new HashMap<>();
    }

    public void addRooms(String roomType, int count) {
        availabilityMap.put(roomType, count);
    }

    public boolean isValidRoomType(String roomType) {
        return availabilityMap.containsKey(roomType);
    }

    public int getAvailability(String roomType) {
        return availabilityMap.getOrDefault(roomType, 0);
    }

    // Guard system state - prevent negative inventory
    public void decrementRoom(String roomType)
            throws InvalidInventoryStateException {
        int current = getAvailability(roomType);
        if (current <= 0) {
            throw new InvalidInventoryStateException(
                    "❌ Inventory Error: Cannot decrement. " +
                            roomType + " has no available rooms. " +
                            "Current count: " + current);
        }
        availabilityMap.put(roomType, current - 1);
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
// Validator
// =====================
class UC9InvalidBookingValidator {

    private static final int MAX_NIGHTS = 30;
    private static final int MIN_NIGHTS = 1;

    private UC9Inventory inventory;

    public UC9InvalidBookingValidator(UC9Inventory inventory) {
        this.inventory = inventory;
    }

    // Validate guest name - must not be null or empty
    public void validateGuestName(String guestName)
            throws InvalidGuestNameException {
        if (guestName == null || guestName.trim().isEmpty()) {
            throw new InvalidGuestNameException(
                    "❌ Validation Error: Guest name cannot be null or empty.");
        }
    }

    // Validate room type - must exist in inventory (case sensitive)
    public void validateRoomType(String roomType)
            throws InvalidRoomTypeException {
        if (roomType == null || roomType.trim().isEmpty()) {
            throw new InvalidRoomTypeException(
                    "❌ Validation Error: Room type cannot be null or empty.");
        }
        if (!inventory.isValidRoomType(roomType)) {
            throw new InvalidRoomTypeException(
                    "❌ Validation Error: Invalid room type '" + roomType +
                            "'. Note: Room types are case-sensitive. " +
                            "Valid types are: Single, Double, Suite, Deluxe.");
        }
    }

    // Validate nights - must be within allowed range
    public void validateNights(int nights)
            throws InvalidNightsException {
        if (nights < MIN_NIGHTS) {
            throw new InvalidNightsException(
                    "❌ Validation Error: Nights must be at least " +
                            MIN_NIGHTS + ". Provided: " + nights);
        }
        if (nights > MAX_NIGHTS) {
            throw new InvalidNightsException(
                    "❌ Validation Error: Nights cannot exceed " +
                            MAX_NIGHTS + ". Provided: " + nights);
        }
    }

    // Validate availability - must have rooms available
    public void validateAvailability(String roomType)
            throws RoomNotAvailableException {
        if (inventory.getAvailability(roomType) <= 0) {
            throw new RoomNotAvailableException(
                    "❌ Availability Error: No rooms available for type '" +
                            roomType + "'.");
        }
    }

    // Run all validations in sequence - Fail-Fast Design
    public void validateRequest(UC9BookingRequest request)
            throws InvalidGuestNameException,
            InvalidRoomTypeException,
            InvalidNightsException,
            RoomNotAvailableException {
        validateGuestName(request.getGuestName());
        validateRoomType(request.getRoomType());
        validateNights(request.getNights());
        validateAvailability(request.getRoomType());
    }
}

// =====================
// Booking Service
// =====================
class UC9BookingService {
    private UC9Inventory              inventory;
    private UC9InvalidBookingValidator validator;
    private int                        confirmationCounter = 100;

    public UC9BookingService(UC9Inventory inventory) {
        this.inventory = inventory;
        this.validator = new UC9InvalidBookingValidator(inventory);
    }

    public void processRequest(UC9BookingRequest request) {
        System.out.println("\nProcessing --> " + request);
        try {
            // Validate all inputs - Fail Fast
            validator.validateRequest(request);

            // Allocate room - Guard system state
            inventory.decrementRoom(request.getRoomType());

            // Confirm booking
            String confirmationID = "CONF-" + (++confirmationCounter);
            System.out.println("✅ Booking CONFIRMED!" +
                    " | Confirmation ID: " + confirmationID +
                    " | Guest: "           + request.getGuestName() +
                    " | Room Type: "       + request.getRoomType() +
                    " | Nights: "          + request.getNights());

        } catch (InvalidGuestNameException e) {
            System.out.println(e.getMessage());
        } catch (InvalidRoomTypeException e) {
            System.out.println(e.getMessage());
        } catch (InvalidNightsException e) {
            System.out.println(e.getMessage());
        } catch (RoomNotAvailableException e) {
            System.out.println(e.getMessage());
        } catch (InvalidInventoryStateException e) {
            System.out.println(e.getMessage());
        }
    }
}

// =====================
// Main
// =====================
public class UseCase9 {
    public static void main(String[] args) {

        // Step 1: Setup Inventory
        UC9Inventory inventory = new UC9Inventory();
        inventory.addRooms("Single", 2);
        inventory.addRooms("Double", 1);
        inventory.addRooms("Suite",  1);
        inventory.addRooms("Deluxe", 0); // Unavailable

        System.out.println("===== Initial Inventory =====");
        inventory.displayInventory();

        // Step 2: Create Booking Service
        UC9BookingService bookingService = new UC9BookingService(inventory);

        System.out.println("===== Processing Booking Requests =====");

        // ✅ Valid request
        bookingService.processRequest(
                new UC9BookingRequest("Alice", "Single", 3));

        // ✅ Valid request
        bookingService.processRequest(
                new UC9BookingRequest("Bob", "Double", 2));

        // ❌ Invalid - empty guest name
        bookingService.processRequest(
                new UC9BookingRequest("", "Single", 2));

        // ❌ Invalid - wrong room type (case sensitive)
        bookingService.processRequest(
                new UC9BookingRequest("Charlie", "single", 2));

        // ❌ Invalid - room type doesn't exist
        bookingService.processRequest(
                new UC9BookingRequest("Diana", "Penthouse", 2));

        // ❌ Invalid - nights = 0
        bookingService.processRequest(
                new UC9BookingRequest("Eve", "Suite", 0));

        // ❌ Invalid - nights exceed max
        bookingService.processRequest(
                new UC9BookingRequest("Frank", "Suite", 35));

        // ❌ Invalid - no availability for Deluxe
        bookingService.processRequest(
                new UC9BookingRequest("Grace", "Deluxe", 2));

        // ✅ Valid - uses last Single room
        bookingService.processRequest(
                new UC9BookingRequest("Henry", "Single", 1));

        // ❌ Invalid - Single now fully booked
        bookingService.processRequest(
                new UC9BookingRequest("Iris", "Single", 2));

        // Step 3: Display updated inventory
        System.out.println("\n===== Updated Inventory After Processing =====");
        inventory.displayInventory();

        System.out.println("System remains stable after all error scenarios.");
    }
}