import java.util.*;

class Movie {
    int id;
    String name, language;
    Movie(int id, String name, String language) {
        this.id = id; this.name = name; this.language = language;
    }
}

class Seat {
    int seatNumber;
    boolean booked;
    Seat(int seatNumber) { this.seatNumber = seatNumber; }
}

class Show {
    int showId;
    Movie movie;
    String time;
    double price;
    List<Seat> seats = new ArrayList<>();
    Show(int showId, Movie movie, String time, double price, int totalSeats) {
        this.showId = showId; this.movie = movie; this.time = time; this.price = price;
        for (int i = 1; i <= totalSeats; i++) seats.add(new Seat(i));
    }
    void displaySeats() {
        System.out.println("\nAvailable Seats:");
        for (Seat seat : seats) System.out.print(seat.booked ? "[X] " : "[" + seat.seatNumber + "] ");
        System.out.println();
    }
    boolean isAvailable(int number) {
        return number >= 1 && number <= seats.size() && !seats.get(number - 1).booked;
    }
    void bookSeat(int number) { seats.get(number - 1).booked = true; }
    void cancelSeat(int number) { seats.get(number - 1).booked = false; }
}

class User {
    String name, phone;
    User(String name, String phone) { this.name = name; this.phone = phone; }
}

class Booking {
    int bookingId;
    User user;
    Show show;
    List<Integer> seatNumbers;
    double totalAmount;
    String status;
    Booking(int bookingId, User user, Show show, List<Integer> seatNumbers) {
        this.bookingId = bookingId; this.user = user; this.show = show;
        this.seatNumbers = new ArrayList<>(seatNumbers);
        this.totalAmount = seatNumbers.size() * show.price;
        this.status = "CONFIRMED";
    }
    void displayTicket() {
        System.out.println("\n========== MOVIE TICKET ==========");
        System.out.println("Booking ID : " + bookingId);
        System.out.println("Customer   : " + user.name);
        System.out.println("Phone      : " + user.phone);
        System.out.println("Movie      : " + show.movie.name);
        System.out.println("Language   : " + show.movie.language);
        System.out.println("Show Time  : " + show.time);
        System.out.println("Seats      : " + seatNumbers);
        System.out.println("Amount     : Rs." + totalAmount);
        System.out.println("Status     : " + status);
        System.out.println("==================================");
    }
}

class BookingService {
    List<Show> shows = new ArrayList<>();
    Map<Integer, Booking> bookings = new HashMap<>();
    int bookingCounter = 1001;
    void addShow(Show show) { shows.add(show); }
    void displayShows() {
        System.out.println("\n========== AVAILABLE SHOWS ==========");
        for (Show show : shows) System.out.println(show.showId + ". " + show.movie.name + " | " + show.movie.language + " | " + show.time + " | Rs." + show.price);
    }
    Show findShow(int showId) {
        for (Show show : shows) if (show.showId == showId) return show;
        return null;
    }
    void bookTicket(User user, int showId, List<Integer> seatNumbers) {
        Show show = findShow(showId);
        if (show == null) { System.out.println("Invalid show ID."); return; }
        if (seatNumbers.isEmpty()) { System.out.println("Select at least one seat."); return; }
        Set<Integer> uniqueSeats = new HashSet<>(seatNumbers);
        if (uniqueSeats.size() != seatNumbers.size()) { System.out.println("Duplicate seat selection."); return; }
        for (int number : seatNumbers) {
            if (!show.isAvailable(number)) { System.out.println("Seat " + number + " is unavailable."); return; }
        }
        for (int number : seatNumbers) show.bookSeat(number);
        Booking booking = new Booking(bookingCounter++, user, show, seatNumbers);
        bookings.put(booking.bookingId, booking);
        System.out.println("Booking successful!");
        booking.displayTicket();
    }
    void cancelBooking(int bookingId) {
        Booking booking = bookings.get(bookingId);
        if (booking == null) { System.out.println("Booking not found."); return; }
        if (booking.status.equals("CANCELLED")) { System.out.println("Booking already cancelled."); return; }
        for (int number : booking.seatNumbers) booking.show.cancelSeat(number);
        booking.status = "CANCELLED";
        System.out.println("Booking cancelled successfully.");
        System.out.println("Seats released.");
    }
    void viewBooking(int bookingId) {
        Booking booking = bookings.get(bookingId);
        if (booking == null) System.out.println("Booking not found.");
        else booking.displayTicket();
    }
    void displayAllBookings() {
        if (bookings.isEmpty()) { System.out.println("No bookings available."); return; }
        for (Booking booking : bookings.values()) booking.displayTicket();
    }
}

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        BookingService service = new BookingService();
        Movie m1 = new Movie(1, "Leo", "Tamil");
        Movie m2 = new Movie(2, "Interstellar", "English");
        Movie m3 = new Movie(3, "Vikram", "Tamil");
        service.addShow(new Show(1, m1, "10:00 AM", 150, 10));
        service.addShow(new Show(2, m1, "06:00 PM", 180, 10));
        service.addShow(new Show(3, m2, "02:00 PM", 200, 10));
        service.addShow(new Show(4, m3, "09:00 PM", 160, 10));
        while (true) {
            System.out.println("\n===== MOVIE TICKET BOOKING =====");
            System.out.println("1. View Movies and Shows");
            System.out.println("2. View Available Seats");
            System.out.println("3. Book Ticket");
            System.out.println("4. Cancel Ticket");
            System.out.println("5. View Booking");
            System.out.println("6. View All Bookings");
            System.out.println("7. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            switch (choice) {
                case 1:
                    service.displayShows(); break;
                case 2:
                    service.displayShows();
                    System.out.print("Enter Show ID: ");
                    int showId = sc.nextInt();
                    Show show = service.findShow(showId);
                    if (show != null) show.displaySeats();
                    else System.out.println("Invalid Show ID.");
                    break;
                case 3:
                    service.displayShows();
                    System.out.print("Enter Show ID: ");
                    int selectedId = sc.nextInt();
                    Show selectedShow = service.findShow(selectedId);
                    if (selectedShow == null) { System.out.println("Invalid Show ID."); break; }
                    selectedShow.displaySeats();
                    sc.nextLine();
                    System.out.print("Enter customer name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter phone number: ");
                    String phone = sc.nextLine();
                    System.out.print("Enter number of tickets: ");
                    int count = sc.nextInt();
                    if (count <= 0 || count > selectedShow.seats.size()) { System.out.println("Invalid ticket count."); break; }
                    List<Integer> selectedSeats = new ArrayList<>();
                    for (int i = 0; i < count; i++) {
                        System.out.print("Enter seat number " + (i + 1) + ": ");
                        selectedSeats.add(sc.nextInt());
                    }
                    service.bookTicket(new User(name, phone), selectedId, selectedSeats);
                    break;
                case 4:
                    System.out.print("Enter Booking ID: "); service.cancelBooking(sc.nextInt()); break;
                case 5:
                    System.out.print("Enter Booking ID: "); service.viewBooking(sc.nextInt()); break;
                case 6:
                    service.displayAllBookings(); break;
                case 7:
                    System.out.println("Thank you!"); sc.close(); return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}
