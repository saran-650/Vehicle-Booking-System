import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// 1. Abstraction & Encapsulation
abstract class Vehicle {
    private String vehicleId;
    private String model;
    private double baseRatePerDay;
    private boolean isAvailable;

    public Vehicle(String vehicleId, String model, double baseRatePerDay, boolean isAvailable) {
        this.vehicleId = vehicleId;
        this.model = model;
        this.baseRatePerDay = baseRatePerDay;
        this.isAvailable = isAvailable;
    }

    public abstract double calculateRent(int days);
    public abstract String getTypeDetails();

    public String getVehicleId() { return vehicleId; }
    public String getModel() { return model; }
    public double getBaseRatePerDay() { return baseRatePerDay; }
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }

    public void displayInfo() {
        System.out.printf("| %-6s | %-15s | Rs. %-8.2f | %-10s | %-25s |\n",
                vehicleId,
                model,
                baseRatePerDay,
                (isAvailable ? "Available" : "Booked"),
                getTypeDetails());
    }
}

// 2. Inheritance & Polymorphism (Car)
class Car extends Vehicle {
    private boolean hasAC;

    public Car(String vehicleId, String model, double baseRatePerDay, boolean isAvailable, boolean hasAC) {
        super(vehicleId, model, baseRatePerDay, isAvailable);
        this.hasAC = hasAC;
    }

    @Override
    public double calculateRent(int days) {
        double total = getBaseRatePerDay() * days;
        if (hasAC) {
            total += 300 * days;
        }
        return total;
    }

    @Override
    public String getTypeDetails() {
        return "Car - AC: " + (hasAC ? "Yes (+Rs.300)" : "No");
    }
}

// 3. Inheritance & Polymorphism (Bike)
class Bike extends Vehicle {
    private int engineCC;

    public Bike(String vehicleId, String model, double baseRatePerDay, boolean isAvailable, int engineCC) {
        super(vehicleId, model, baseRatePerDay, isAvailable);
        this.engineCC = engineCC;
    }

    @Override
    public double calculateRent(int days) {
        double total = getBaseRatePerDay() * days;
        if (engineCC > 200) {
            total += 150 * days;
        }
        return total;
    }

    @Override
    public String getTypeDetails() {
        return "Bike - Engine: " + engineCC + "cc";
    }
}

// 4. Encapsulation & Association (Booking)
class Booking {
    private String bookingId;
    private String customerName;
    private String vehicleId;
    private String vehicleModel;
    private int days;
    private double totalAmount;

    public Booking(String bookingId, String customerName, String vehicleId, String vehicleModel, int days, double totalAmount) {
        this.bookingId = bookingId;
        this.customerName = customerName;
        this.vehicleId = vehicleId;
        this.vehicleModel = vehicleModel;
        this.days = days;
        this.totalAmount = totalAmount;
    }

    public void printReceipt() {
        System.out.println("\n+---------------------------------------+");
        System.out.println("|            BOOKING RECEIPT            |");
        System.out.println("+---------------------------------------+");
        System.out.printf("| Booking ID   : %-22s |\n", bookingId);
        System.out.printf("| Customer     : %-22s |\n", customerName);
        System.out.printf("| Vehicle      : %-22s |\n", vehicleModel + " (" + vehicleId + ")");
        System.out.printf("| Duration     : %-22s |\n", days + " day(s)");
        System.out.printf("| Total Amount : Rs. %-18.2f |\n", totalAmount);
        System.out.println("+---------------------------------------+\n");
    }
}

// 5. Main Class with MongoDB Integration
public class Main {
    // Local MongoDB connection string (Replace with MongoDB Atlas URI if using cloud)
    private static final String CONNECTION_STRING = "mongodb://localhost:27017";
    private static final String DB_NAME = "VehicleBookingDB";

    private static MongoClient mongoClient;
    private static MongoDatabase database;
    private static MongoCollection<Document> vehicleCollection;
    private static MongoCollection<Document> bookingCollection;

    public static void main(String[] args) {
        // Connect to MongoDB
        try {
            mongoClient = MongoClients.create(CONNECTION_STRING);
            database = mongoClient.getDatabase(DB_NAME);
            vehicleCollection = database.getCollection("vehicles");
            bookingCollection = database.getCollection("bookings");
            System.out.println("Connected to MongoDB successfully!");
        } catch (Exception e) {
            System.out.println("Failed to connect to MongoDB: " + e.getMessage());
            return;
        }

        seedDataIfEmpty();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=========================================");
            System.out.println("          VEHICLE BOOKING SYSTEM         ");
            System.out.println("=========================================");
            System.out.println("1. View Available Vehicles");
            System.out.println("2. Book a Vehicle");
            System.out.println("3. Return a Vehicle");
            System.out.println("4. View All Bookings");
            System.out.println("5. Exit");
            System.out.print("Enter your choice (1-5): ");

            int choice = sc.nextInt();
            sc.nextLine(); // Clear buffer

            switch (choice) {
                case 1:
                    viewVehicles();
                    break;
                case 2:
                    bookVehicle(sc);
                    break;
                case 3:
                    returnVehicle(sc);
                    break;
                case 4:
                    viewBookings();
                    break;
                case 5:
                    System.out.println("Closing database connection. Safe travels!");
                    sc.close();
                    mongoClient.close();
                    return;
                default:
                    System.out.println("Invalid choice! Please select a valid option (1-5).");
            }
        }
    }

    // Insert default vehicles into MongoDB only if collection is empty
    private static void seedDataIfEmpty() {
        if (vehicleCollection.countDocuments() == 0) {
            List<Document> initialVehicles = new ArrayList<>();
            initialVehicles.add(new Document("vehicleId", "C101").append("type", "Car").append("model", "Swift Dzire").append("rate", 1500.0).append("isAvailable", true).append("hasAC", true));
            initialVehicles.add(new Document("vehicleId", "C102").append("type", "Car").append("model", "Tata Nexon").append("rate", 2000.0).append("isAvailable", true).append("hasAC", true));
            initialVehicles.add(new Document("vehicleId", "C103").append("type", "Car").append("model", "Maruti Alto").append("rate", 1000.0).append("isAvailable", true).append("hasAC", false));
            initialVehicles.add(new Document("vehicleId", "B201").append("type", "Bike").append("model", "Royal Enfield").append("rate", 800.0).append("isAvailable", true).append("engineCC", 350));
            initialVehicles.add(new Document("vehicleId", "B202").append("type", "Bike").append("model", "Yamaha R15").append("rate", 700.0).append("isAvailable", true).append("engineCC", 155));

            vehicleCollection.insertMany(initialVehicles);
            System.out.println("Initial vehicle data seeded into MongoDB.");
        }
    }

    // Convert MongoDB Document to OOP Vehicle Object
    private static Vehicle documentToVehicle(Document doc) {
        String id = doc.getString("vehicleId");
        String type = doc.getString("type");
        String model = doc.getString("model");
        double rate = doc.getDouble("rate");
        boolean isAvailable = doc.getBoolean("isAvailable");

        if ("Car".equalsIgnoreCase(type)) {
            boolean hasAC = doc.getBoolean("hasAC", false);
            return new Car(id, model, rate, isAvailable, hasAC);
        } else {
            int engineCC = doc.getInteger("engineCC", 150);
            return new Bike(id, model, rate, isAvailable, engineCC);
        }
    }

    private static void viewVehicles() {
        String line = "+--------+-----------------+--------------+------------+---------------------------+";
        System.out.println("\n" + line);
        System.out.printf("| %-6s | %-15s | %-12s | %-10s | %-25s |\n",
                "ID", "Model", "Rate / Day", "Status", "Specifications");
        System.out.println(line);

        for (Document doc : vehicleCollection.find()) {
            Vehicle v = documentToVehicle(doc);
            v.displayInfo();
        }
        System.out.println(line);
    }

    private static void bookVehicle(Scanner sc) {
        viewVehicles();
        System.out.print("\nEnter Vehicle ID to book (e.g., C101): ");
        String vId = sc.nextLine().toUpperCase();

        Document doc = vehicleCollection.find(Filters.and(
                Filters.eq("vehicleId", vId),
                Filters.eq("isAvailable", true)
        )).first();

        if (doc == null) {
            System.out.println("Sorry, this vehicle is either unavailable or the ID is invalid.");
            return;
        }

        Vehicle selected = documentToVehicle(doc);

        System.out.print("Enter Customer Name: ");
        String name = sc.nextLine();
        System.out.print("Enter number of rental days: ");
        int days = sc.nextInt();

        double totalAmount = selected.calculateRent(days);
        String bId = "BK" + (101 + bookingCollection.countDocuments());

        // 1. Update vehicle status in MongoDB
        vehicleCollection.updateOne(
                Filters.eq("vehicleId", vId),
                Updates.set("isAvailable", false)
        );

        // 2. Save booking record in MongoDB
        Document bookingDoc = new Document("bookingId", bId)
                .append("customerName", name)
                .append("vehicleId", selected.getVehicleId())
                .append("vehicleModel", selected.getModel())
                .append("days", days)
                .append("totalAmount", totalAmount)
                .append("status", "Active");

        bookingCollection.insertOne(bookingDoc);

        Booking newBooking = new Booking(bId, name, selected.getVehicleId(), selected.getModel(), days, totalAmount);
        System.out.println("\nBooking Confirmed and saved to MongoDB!");
        newBooking.printReceipt();
    }

    private static void returnVehicle(Scanner sc) {
        System.out.print("\nEnter Booking ID to return (e.g., BK101): ");
        String bId = sc.nextLine().toUpperCase();

        Document bookingDoc = bookingCollection.find(Filters.and(
                Filters.eq("bookingId", bId),
                Filters.eq("status", "Active")
        )).first();

        if (bookingDoc == null) {
            System.out.println("Invalid Booking ID or the vehicle has already been returned.");
            return;
        }

        String vId = bookingDoc.getString("vehicleId");
        String vModel = bookingDoc.getString("vehicleModel");

        // 1. Mark vehicle as available again in MongoDB
        vehicleCollection.updateOne(
                Filters.eq("vehicleId", vId),
                Updates.set("isAvailable", true)
        );

        // 2. Mark booking as Completed
        bookingCollection.updateOne(
                Filters.eq("bookingId", bId),
                Updates.set("status", "Completed")
        );

        System.out.println("Vehicle (" + vModel + ") has been returned successfully!");
    }

    private static void viewBookings() {
        if (bookingCollection.countDocuments() == 0) {
            System.out.println("\nNo bookings found in database.");
            return;
        }
        for (Document doc : bookingCollection.find()) {
            Booking b = new Booking(
                    doc.getString("bookingId"),
                    doc.getString("customerName"),
                    doc.getString("vehicleId"),
                    doc.getString("vehicleModel"),
                    doc.getInteger("days"),
                    doc.getDouble("totalAmount")
            );
            b.printReceipt();
        }
    }
}