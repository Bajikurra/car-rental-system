# 🚗 Car Rental Management System

A CLI-based car rental application built in Java using Object-Oriented Programming principles. Manages cars, customers, and bookings as independent entities with file-based persistence.

🔗 **GitHub:** [github.com/Bajikurra/car-rental-system](https://github.com/Bajikurra/car-rental-system)

---

## 📌 Features

- 🚗 View all available cars with price, category, and availability
- 👤 Register new customers with validation
- 📅 Book a car with pickup & return date — auto-calculates total cost
- 🔄 Return a car and update availability instantly
- ❌ Cancel an active booking
- 📋 View personal or all bookings (admin)
- 💾 File-based persistence — data saved between sessions
- ⚠️ Booking conflict detection — prevents double-booking same dates

---

## 🖥️ Sample Output

```
  Welcome to the Car Rental Management System!

╔══════════════════════════════════════╗
║      🚗 CAR RENTAL SYSTEM            ║
╠══════════════════════════════════════╣
║  1. View Available Cars               ║
║  2. Register New Customer             ║
║  3. Book a Car                        ║
║  4. Return a Car                      ║
║  5. View My Bookings                  ║
║  6. View All Bookings (Admin)         ║
║  7. Cancel Booking                    ║
║  0. Exit                              ║
╚══════════════════════════════════════╝

  C001   | Maruti    Swift    | Hatchback | ₹1200/day | ✅ Available
  C002   | Hyundai   Creta    | SUV       | ₹2500/day | ✅ Available
  C005   | BMW       3 Series | Luxury    | ₹6000/day | ✅ Available
```

> Full sample output: [screenshots/sample_output.txt](screenshots/sample_output.txt)

---

## 🗂️ Project Structure

```
car-rental-system/
├── CarRentalSystem.java   # All classes in one file (Car, Customer, Booking, FileHandler, Main)
├── screenshots/
│   └── sample_output.txt  # Full CLI demo output
└── data/                  # Auto-created at runtime for persistence
    ├── cars.dat
    ├── customers.dat
    └── bookings.dat
```

---

## 🧱 OOP Design

| Class             | Responsibility                                      |
|-------------------|-----------------------------------------------------|
| `Car`             | Stores car details — id, brand, model, price, availability |
| `Customer`        | Stores customer info — id, name, phone, email       |
| `Booking`         | Links customer + car + dates + cost + status        |
| `FileHandler`     | Handles serialization (save/load data to .dat files)|
| `CarRentalSystem` | Main controller — all menus and business logic      |

---

## 🛠️ Tech Stack

- **Language:** Java
- **Concepts:** OOP (Encapsulation, Abstraction), File I/O, Serialization, Exception Handling, Java Streams
- **Storage:** Binary file persistence using `ObjectOutputStream` / `ObjectInputStream`
- **Input:** Scanner-based CLI menu

---

## 🚀 How to Run

```bash
# 1. Clone the repo
git clone https://github.com/Bajikurra/car-rental-system.git
cd car-rental-system

# 2. Compile
javac CarRentalSystem.java

# 3. Run
java CarRentalSystem
```

> Requires Java 11 or higher (`java -version` to check)

---

## 👤 Author

**Baji Venkata Satya Krishna Kurra**  
📧 bajikurra281@gmail.com  
🔗 [LinkedIn](https://linkedin.com/in/kurra-baji-krishna-b052b5367) | [GitHub](https://github.com/Bajikurra)
