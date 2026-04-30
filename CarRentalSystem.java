import java.util.*;
import java.io.*;
import java.time.*;
import java.time.format.*;
import java.time.temporal.ChronoUnit;

// ─────────────────────────────────────────────
//  Car.java — Entity representing a rental car
// ─────────────────────────────────────────────
class Car implements Serializable {
    private String carId;
    private String brand;
    private String model;
    private String category;   // Sedan / SUV / Hatchback / Luxury
    private double pricePerDay;
    private boolean available;

    public Car(String carId, String brand, String model, String category, double pricePerDay) {
        this.carId       = carId;
        this.brand       = brand;
        this.model       = model;
        this.category    = category;
        this.pricePerDay = pricePerDay;
        this.available   = true;
    }

    // Getters
    public String  getCarId()       { return carId; }
    public String  getBrand()       { return brand; }
    public String  getModel()       { return model; }
    public String  getCategory()    { return category; }
    public double  getPricePerDay() { return pricePerDay; }
    public boolean isAvailable()    { return available; }

    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        return String.format("%-6s | %-10s %-15s | %-10s | ₹%-8.0f/day | %s",
            carId, brand, model, category, pricePerDay,
            available ? "✅ Available" : "❌ Booked");
    }
}

// ─────────────────────────────────────────────
//  Customer.java — Entity for a customer
// ─────────────────────────────────────────────
class Customer implements Serializable {
    private String customerId;
    private String name;
    private String phone;
    private String email;

    public Customer(String customerId, String name, String phone, String email) {
        this.customerId = customerId;
        this.name       = name;
        this.phone      = phone;
        this.email      = email;
    }

    public String getCustomerId() { return customerId; }
    public String getName()       { return name; }
    public String getPhone()      { return phone; }
    public String getEmail()      { return email; }

    @Override
    public String toString() {
        return String.format("%-8s | %-20s | %-13s | %s", customerId, name, phone, email);
    }
}

// ─────────────────────────────────────────────
//  Booking.java — Entity for a rental booking
// ─────────────────────────────────────────────
class Booking implements Serializable {
    private String    bookingId;
    private String    customerId;
    private String    carId;
    private LocalDate pickupDate;
    private LocalDate returnDate;
    private double    totalCost;
    private String    status;   // ACTIVE / RETURNED / CANCELLED

    public Booking(String bookingId, String customerId, String carId,
                   LocalDate pickupDate, LocalDate returnDate, double totalCost) {
        this.bookingId  = bookingId;
        this.customerId = customerId;
        this.carId      = carId;
        this.pickupDate = pickupDate;
        this.returnDate = returnDate;
        this.totalCost  = totalCost;
        this.status     = "ACTIVE";
    }

    public String    getBookingId()  { return bookingId; }
    public String    getCustomerId() { return customerId; }
    public String    getCarId()      { return carId; }
    public LocalDate getPickupDate() { return pickupDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public double    getTotalCost()  { return totalCost; }
    public String    getStatus()     { return status; }
    public void      setStatus(String status) { this.status = status; }

    public long getRentalDays() {
        return ChronoUnit.DAYS.between(pickupDate, returnDate);
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        return String.format("%-10s | Cust: %-8s | Car: %-6s | %s → %s | %2d days | ₹%8.0f | %s",
            bookingId, customerId, carId,
            pickupDate.format(fmt), returnDate.format(fmt),
            getRentalDays(), totalCost, status);
    }
}

// ─────────────────────────────────────────────
//  FileHandler.java — File-based persistence
// ─────────────────────────────────────────────
class FileHandler {
    private static final String CARS_FILE     = "data/cars.dat";
    private static final String CUSTOMERS_FILE= "data/customers.dat";
    private static final String BOOKINGS_FILE = "data/bookings.dat";

    public static void saveData(List<Car> cars, List<Customer> customers, List<Booking> bookings) {
        new File("data").mkdirs();
        try {
            saveObject(cars,      CARS_FILE);
            saveObject(customers, CUSTOMERS_FILE);
            saveObject(bookings,  BOOKINGS_FILE);
        } catch (IOException e) {
            System.out.println("⚠️  Warning: Could not save data — " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static List<Car> loadCars() {
        return (List<Car>) loadObject(CARS_FILE);
    }

    @SuppressWarnings("unchecked")
    public static List<Customer> loadCustomers() {
        return (List<Customer>) loadObject(CUSTOMERS_FILE);
    }

    @SuppressWarnings("unchecked")
    public static List<Booking> loadBookings() {
        return (List<Booking>) loadObject(BOOKINGS_FILE);
    }

    private static void saveObject(Object obj, String filename) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(obj);
        }
    }

    private static Object loadObject(String filename) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            return ois.readObject();
        } catch (Exception e) {
            return null;
        }
    }
}

// ─────────────────────────────────────────────
//  CarRentalSystem.java — Main Application
// ─────────────────────────────────────────────
public class CarRentalSystem {

    private List<Car>      cars      = new ArrayList<>();
    private List<Customer> customers = new ArrayList<>();
    private List<Booking>  bookings  = new ArrayList<>();
    private Scanner        scanner   = new Scanner(System.in);
    private int            bookingCounter = 1000;
    private int            customerCounter = 100;

    // ── Initialise sample data ───────────────────────────
    private void loadSampleData() {
        // Load from file first; if not found, seed with defaults
        List<Car>      savedCars      = FileHandler.loadCars();
        List<Customer> savedCustomers = FileHandler.loadCustomers();
        List<Booking>  savedBookings  = FileHandler.loadBookings();

        if (savedCars != null)      { cars      = savedCars;      }
        if (savedCustomers != null) { customers = savedCustomers; }
        if (savedBookings != null)  { bookings  = savedBookings;  }

        if (cars.isEmpty()) {
            cars.add(new Car("C001", "Maruti",  "Swift",       "Hatchback", 1200));
            cars.add(new Car("C002", "Hyundai", "Creta",       "SUV",       2500));
            cars.add(new Car("C003", "Honda",   "City",        "Sedan",     2000));
            cars.add(new Car("C004", "Toyota",  "Innova",      "SUV",       3000));
            cars.add(new Car("C005", "BMW",     "3 Series",    "Luxury",    6000));
            cars.add(new Car("C006", "Tata",    "Nexon",       "SUV",       2200));
            cars.add(new Car("C007", "Maruti",  "Baleno",      "Hatchback", 1300));
            cars.add(new Car("C008", "Mercedes","E-Class",     "Luxury",    8000));
            cars.add(new Car("C009", "Kia",     "Seltos",      "SUV",       2400));
            cars.add(new Car("C010", "Honda",   "Amaze",       "Sedan",     1800));
        }
    }

    // ── MENU ────────────────────────────────────────────
    private void showMenu() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║      🚗 CAR RENTAL SYSTEM            ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║  1. View Available Cars               ║");
        System.out.println("║  2. Register New Customer             ║");
        System.out.println("║  3. Book a Car                        ║");
        System.out.println("║  4. Return a Car                      ║");
        System.out.println("║  5. View My Bookings                  ║");
        System.out.println("║  6. View All Bookings (Admin)         ║");
        System.out.println("║  7. Cancel Booking                    ║");
        System.out.println("║  0. Exit                              ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.print("  Enter your choice: ");
    }

    // ── 1. View Available Cars ───────────────────────────
    private void viewAvailableCars() {
        System.out.println("\n──────────────────────────────────────────────────────────────────────");
        System.out.println("  🚗 AVAILABLE CARS");
        System.out.println("──────────────────────────────────────────────────────────────────────");
        System.out.printf("  %-6s | %-26s | %-10s | %-14s | %s%n",
            "ID", "Brand & Model", "Category", "Price/Day", "Status");
        System.out.println("──────────────────────────────────────────────────────────────────────");
        boolean found = false;
        for (Car car : cars) {
            if (car.isAvailable()) {
                System.out.println("  " + car);
                found = true;
            }
        }
        if (!found) System.out.println("  No cars available at the moment.");
        System.out.println("──────────────────────────────────────────────────────────────────────");
    }

    // ── 2. Register Customer ─────────────────────────────
    private void registerCustomer() {
        System.out.println("\n── REGISTER NEW CUSTOMER ──────────────");
        System.out.print("  Full Name  : "); String name  = scanner.nextLine().trim();
        System.out.print("  Phone      : "); String phone = scanner.nextLine().trim();
        System.out.print("  Email      : "); String email = scanner.nextLine().trim();

        // Validation
        if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
            System.out.println("  ❌ All fields are required."); return;
        }
        if (!phone.matches("\\d{10}")) {
            System.out.println("  ❌ Phone must be 10 digits."); return;
        }

        String customerId = "CUST" + (++customerCounter);
        customers.add(new Customer(customerId, name, phone, email));
        FileHandler.saveData(cars, customers, bookings);
        System.out.println("  ✅ Registered successfully! Your Customer ID: " + customerId);
    }

    // ── 3. Book a Car ────────────────────────────────────
    private void bookCar() {
        viewAvailableCars();
        System.out.println("\n── BOOK A CAR ─────────────────────────");
        System.out.print("  Your Customer ID : "); String custId = scanner.nextLine().trim().toUpperCase();
        System.out.print("  Car ID to book   : "); String carId  = scanner.nextLine().trim().toUpperCase();
        System.out.print("  Pickup Date (dd-MM-yyyy): "); String pickupStr = scanner.nextLine().trim();
        System.out.print("  Return Date (dd-MM-yyyy): "); String returnStr = scanner.nextLine().trim();

        try {
            // Find customer
            Customer cust = customers.stream()
                .filter(c -> c.getCustomerId().equals(custId))
                .findFirst().orElse(null);
            if (cust == null) { System.out.println("  ❌ Customer ID not found."); return; }

            // Find car
            Car car = cars.stream()
                .filter(c -> c.getCarId().equals(carId))
                .findFirst().orElse(null);
            if (car == null)          { System.out.println("  ❌ Car ID not found."); return; }
            if (!car.isAvailable())   { System.out.println("  ❌ Car is already booked."); return; }

            // Parse dates
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            LocalDate pickup  = LocalDate.parse(pickupStr, fmt);
            LocalDate returnD = LocalDate.parse(returnStr, fmt);

            if (!returnD.isAfter(pickup)) {
                System.out.println("  ❌ Return date must be after pickup date."); return;
            }

            // Check booking conflict for same customer
            boolean conflict = bookings.stream().anyMatch(b ->
                b.getCustomerId().equals(custId) &&
                b.getStatus().equals("ACTIVE") &&
                !returnD.isBefore(b.getPickupDate()) &&
                !pickup.isAfter(b.getReturnDate()));
            if (conflict) {
                System.out.println("  ❌ You already have an active booking that overlaps with these dates."); return;
            }

            long   days      = ChronoUnit.DAYS.between(pickup, returnD);
            double totalCost = days * car.getPricePerDay();
            String bookId    = "BK" + (++bookingCounter);

            // Confirm
            System.out.println("\n  ── BOOKING SUMMARY ──────────────────");
            System.out.printf("  Customer : %s (%s)%n", cust.getName(), custId);
            System.out.printf("  Car      : %s %s (%s)%n", car.getBrand(), car.getModel(), carId);
            System.out.printf("  Duration : %s → %s  (%d days)%n",
                pickup.format(fmt), returnD.format(fmt), days);
            System.out.printf("  Total    : ₹%.0f%n", totalCost);
            System.out.print("  Confirm booking? (y/n): ");
            if (!scanner.nextLine().trim().equalsIgnoreCase("y")) {
                System.out.println("  Booking cancelled."); return;
            }

            bookings.add(new Booking(bookId, custId, carId, pickup, returnD, totalCost));
            car.setAvailable(false);
            FileHandler.saveData(cars, customers, bookings);

            System.out.println("  ✅ Booking confirmed! Booking ID: " + bookId);

        } catch (DateTimeParseException e) {
            System.out.println("  ❌ Invalid date format. Use dd-MM-yyyy (e.g. 25-06-2025)");
        } catch (Exception e) {
            System.out.println("  ❌ Error: " + e.getMessage());
        }
    }

    // ── 4. Return a Car ──────────────────────────────────
    private void returnCar() {
        System.out.println("\n── RETURN A CAR ───────────────────────");
        System.out.print("  Enter Booking ID : "); String bookId = scanner.nextLine().trim().toUpperCase();

        Booking booking = bookings.stream()
            .filter(b -> b.getBookingId().equals(bookId))
            .findFirst().orElse(null);

        if (booking == null)                         { System.out.println("  ❌ Booking not found."); return; }
        if (!booking.getStatus().equals("ACTIVE"))   { System.out.println("  ❌ Booking is not active (Status: " + booking.getStatus() + ")"); return; }

        Car car = cars.stream()
            .filter(c -> c.getCarId().equals(booking.getCarId()))
            .findFirst().orElse(null);

        if (car != null) car.setAvailable(true);
        booking.setStatus("RETURNED");
        FileHandler.saveData(cars, customers, bookings);

        System.out.println("  ✅ Car returned successfully!");
        System.out.printf("  Booking ID : %s | Car : %s | Total Paid : ₹%.0f%n",
            bookId, booking.getCarId(), booking.getTotalCost());
    }

    // ── 5. View My Bookings ──────────────────────────────
    private void viewMyBookings() {
        System.out.println("\n── MY BOOKINGS ────────────────────────");
        System.out.print("  Your Customer ID : "); String custId = scanner.nextLine().trim().toUpperCase();

        List<Booking> mine = bookings.stream()
            .filter(b -> b.getCustomerId().equals(custId))
            .collect(java.util.stream.Collectors.toList());

        if (mine.isEmpty()) { System.out.println("  No bookings found."); return; }

        System.out.println("\n  " + String.format("%-10s | %-8s | %-6s | %-11s | %-11s | %6s | %-10s | %s",
            "Booking ID","Cust ID","Car ID","Pickup","Return","Days","Cost","Status"));
        System.out.println("  " + "-".repeat(90));
        mine.forEach(b -> System.out.println("  " + b));
    }

    // ── 6. All Bookings (Admin) ──────────────────────────
    private void viewAllBookings() {
        System.out.println("\n── ALL BOOKINGS (ADMIN VIEW) ──────────");
        if (bookings.isEmpty()) { System.out.println("  No bookings yet."); return; }
        System.out.println("  " + String.format("%-10s | %-8s | %-6s | %-11s | %-11s | %6s | %-10s | %s",
            "Booking ID","Cust ID","Car ID","Pickup","Return","Days","Cost","Status"));
        System.out.println("  " + "-".repeat(90));
        bookings.forEach(b -> System.out.println("  " + b));
        double total = bookings.stream().filter(b -> b.getStatus().equals("RETURNED"))
            .mapToDouble(Booking::getTotalCost).sum();
        System.out.printf("%n  💰 Total Revenue Collected: ₹%.0f%n", total);
    }

    // ── 7. Cancel Booking ────────────────────────────────
    private void cancelBooking() {
        System.out.println("\n── CANCEL BOOKING ─────────────────────");
        System.out.print("  Enter Booking ID : "); String bookId = scanner.nextLine().trim().toUpperCase();

        Booking booking = bookings.stream()
            .filter(b -> b.getBookingId().equals(bookId) && b.getStatus().equals("ACTIVE"))
            .findFirst().orElse(null);

        if (booking == null) { System.out.println("  ❌ Active booking not found."); return; }

        System.out.print("  Are you sure you want to cancel booking " + bookId + "? (y/n): ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("y")) {
            System.out.println("  Cancellation aborted."); return;
        }

        booking.setStatus("CANCELLED");
        cars.stream().filter(c -> c.getCarId().equals(booking.getCarId()))
            .findFirst().ifPresent(c -> c.setAvailable(true));
        FileHandler.saveData(cars, customers, bookings);
        System.out.println("  ✅ Booking " + bookId + " has been cancelled.");
    }

    // ── Main Loop ────────────────────────────────────────
    public void run() {
        loadSampleData();
        System.out.println("\n  Welcome to the Car Rental Management System!");

        while (true) {
            showMenu();
            String input = scanner.nextLine().trim();
            switch (input) {
                case "1" -> viewAvailableCars();
                case "2" -> registerCustomer();
                case "3" -> bookCar();
                case "4" -> returnCar();
                case "5" -> viewMyBookings();
                case "6" -> viewAllBookings();
                case "7" -> cancelBooking();
                case "0" -> {
                    FileHandler.saveData(cars, customers, bookings);
                    System.out.println("\n  Thank you for using Car Rental System. Goodbye! 👋\n");
                    System.exit(0);
                }
                default  -> System.out.println("  ❌ Invalid choice. Please enter 0–7.");
            }
        }
    }

    public static void main(String[] args) {
        new CarRentalSystem().run();
    }
}
