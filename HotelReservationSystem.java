import java.io.*;
import java.util.*;
class Room implements Serializable {
    private static final long serialVersionUID = 1L;
    int roomId;
    String category;
    boolean isBooked;

    public Room(int roomId, String category) {
        this.roomId = roomId;
        this.category = category;
        this.isBooked = false;
    }

    public void bookRoom() {
        isBooked = true;
    }

    public void cancelBooking() {
        isBooked = false;
    }

    @Override
    public String toString() {
        return "Room ID: " + roomId + ", Category: " + category + ", Status: " + (isBooked ? "Booked" : "Available");
    }
}
class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;
    int reservationId;
    String customerName;
    Room room;
    double paymentAmount;

    public Reservation(int reservationId, String customerName, Room room, double paymentAmount) {
        this.reservationId = reservationId;
        this.customerName = customerName;
        this.room = room;
        this.paymentAmount = paymentAmount;
    }

    @Override
    public String toString() {
        return "Reservation ID: " + reservationId +
                ", Customer: " + customerName +
                ", Room: " + room.roomId +
                ", Category: " + room.category +
                ", Payment: $" + paymentAmount;
    }
}
public class HotelReservationSystem {
    private static final String ROOM_FILE = "rooms.dat";
    private static final String RESERVATION_FILE = "reservations.dat";

    private List<Room> rooms = new ArrayList<>();
    private List<Reservation> reservations = new ArrayList<>();
    private int reservationCounter = 1;

    public HotelReservationSystem() {
        loadRooms();
        loadReservations();
        if (rooms.isEmpty()) {
            initializeRooms();
        }
    }
    private void initializeRooms() {
        rooms.add(new Room(101, "Standard"));
        rooms.add(new Room(102, "Standard"));
        rooms.add(new Room(201, "Deluxe"));
        rooms.add(new Room(202, "Deluxe"));
        rooms.add(new Room(301, "Suite"));
        saveRooms();
    }
    public void searchAvailableRooms() {
        System.out.println("Available Rooms:");
        for (Room room : rooms) {
            if (!room.isBooked) {
                System.out.println(room);
            }
        }
    }
    public void bookRoom(String customerName, int roomId, double paymentAmount) {
        for (Room room : rooms) {
            if (room.roomId == roomId && !room.isBooked) {
                room.bookRoom();
                Reservation reservation = new Reservation(reservationCounter++, customerName, room, paymentAmount);
                reservations.add(reservation);
                saveRooms();
                saveReservations();
                System.out.println("Booking successful: " + reservation);
                return;
            }
        }
        System.out.println("Room not available or invalid Room ID.");
    }
    public void cancelReservation(int reservationId) {
        Iterator<Reservation> iterator = reservations.iterator();
        while (iterator.hasNext()) {
            Reservation reservation = iterator.next();
            if (reservation.reservationId == reservationId) {
                reservation.room.cancelBooking();
                iterator.remove();
                saveRooms();
                saveReservations();
                System.out.println("Reservation cancelled successfully.");
                return;
            }
        }
        System.out.println("Reservation not found.");
    }
    public void viewReservations() {
        System.out.println("Current Reservations:");
        for (Reservation reservation : reservations) {
            System.out.println(reservation);
        }
    }

    private void saveRooms() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ROOM_FILE))) {
            oos.writeObject(rooms);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadRooms() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ROOM_FILE))) {
            rooms = (List<Room>) ois.readObject();
        } catch (Exception e) {
            rooms = new ArrayList<>();
        }
    }

    private void saveReservations() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(RESERVATION_FILE))) {
            oos.writeObject(reservations);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadReservations() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(RESERVATION_FILE))) {
            reservations = (List<Reservation>) ois.readObject();
        } catch (Exception e) {
            reservations = new ArrayList<>();
        }
    }

    // Main method
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        HotelReservationSystem system = new HotelReservationSystem();

        while (true) {
            System.out.println("\n===== Hotel Reservation System =====");
            System.out.println("1. Search Available Rooms");
            System.out.println("2. Book a Room");
            System.out.println("3. Cancel Reservation");
            System.out.println("4. View Reservations");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    system.searchAvailableRooms();
                    break;
                case 2:
                    System.out.print("Enter your name: ");
                    scanner.nextLine(); // consume newline
                    String name = scanner.nextLine();
                    System.out.print("Enter Room ID to book: ");
                    int roomId = scanner.nextInt();
                    System.out.print("Enter Payment Amount: ");
                    double payment = scanner.nextDouble();
                    system.bookRoom(name, roomId, payment);
                    break;
                case 3:
                    System.out.print("Enter Reservation ID to cancel: ");
                    int resId = scanner.nextInt();
                    system.cancelReservation(resId);
                    break;
                case 4:
                    system.viewReservations();
                    break;
                case 5:
                    System.out.println("Exiting... Thank you!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice, try again.");
            }
        }
    }
}