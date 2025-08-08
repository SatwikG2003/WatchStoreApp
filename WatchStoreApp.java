import java.util.*;

// Main Application
public class WatchStoreApp {
    private WatchManager watchManager;
    private Scanner scanner;

    public WatchStoreApp() {
        this.watchManager = new WatchManager();
        this.scanner = new Scanner(System.in);
    }

    public void displayMainMenu() {
        System.out.println("\n========== WATCH STORE MANAGEMENT SYSTEM ==========");
        System.out.println("1. Display All Watches");
        System.out.println("2. Add New Watch");
        System.out.println("3. Remove Watch");
        System.out.println("4. Update Watch");
        System.out.println("5. Search Watch");
        System.out.println("6. Add Stock (Buy)");
        System.out.println("7. Process Sale (Sell)");
        System.out.println("8. Generate Bill");
        System.out.println("9. View Sales Report");
        System.out.println("10. View Bill History");
        System.out.println("0. Exit");
        System.out.print("Enter your choice: ");
    }

    public void addNewWatch() {
        System.out.println("\n=== ADD NEW WATCH ===");
        System.out.print("Enter Watch ID: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        if (watchManager.findWatch(id) != null) {
            System.out.println("Watch with ID " + id + " already exists!");
            return;
        }

        System.out.print("Enter Brand: ");
        String brand = scanner.nextLine();
        System.out.print("Enter Model: ");
        String model = scanner.nextLine();
        System.out.print("Enter Price: ");
        double price = scanner.nextDouble();
        System.out.print("Enter Quantity: ");
        int quantity = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Enter Category: ");
        String category = scanner.nextLine();

        Watch newWatch = new Watch(id, brand, model, price, quantity, category);
        watchManager.addWatch(newWatch);
    }

    public void removeWatch() {
        System.out.println("\n=== REMOVE WATCH ===");
        System.out.print("Enter Watch ID to remove: ");
        int id = scanner.nextInt();
        watchManager.removeWatch(id);
    }

    public void updateWatch() {
        System.out.println("\n=== UPDATE WATCH ===");
        System.out.print("Enter Watch ID to update: ");
        int id = scanner.nextInt();
        watchManager.updateWatch(id, scanner);
    }

    public void searchWatch() {
        System.out.println("\n=== SEARCH WATCH ===");
        System.out.print("Enter Watch ID: ");
        int id = scanner.nextInt();
        Watch watch = watchManager.findWatch(id);
        if (watch != null) {
            System.out.println("Watch found:\n" + watch);
        } else {
            System.out.println("Watch not found.");
        }
    }

    public void addStock() {
        System.out.println("\n=== ADD STOCK ===");
        System.out.print("Enter Watch ID: ");
        int id = scanner.nextInt();
        System.out.print("Enter Quantity to Add: ");
        int qty = scanner.nextInt();
        watchManager.addStock(id, qty);
    }

    public void processSale() {
        System.out.println("\n=== PROCESS SALE ===");
        System.out.print("Enter Customer Name: ");
        scanner.nextLine();
        String customerName = scanner.nextLine();

        Map<Integer, Integer> purchaseItems = new HashMap<>();

        while (true) {
            System.out.print("Enter Watch ID (0 to finish): ");
            int id = scanner.nextInt();
            if (id == 0) break;

            Watch watch = watchManager.findWatch(id);
            if (watch == null) {
                System.out.println("Watch not found.");
                continue;
            }

            System.out.print("Enter quantity: ");
            int qty = scanner.nextInt();
            purchaseItems.put(id, qty);
        }

        if (!purchaseItems.isEmpty()) {
            Bill bill = watchManager.processPurchase(customerName, purchaseItems);
            System.out.println(bill.generateBillReceipt());
        } else {
            System.out.println("No items selected.");
        }
    }

    public void run() {
        while (true) {
            displayMainMenu();
            int choice = scanner.nextInt();

            switch (choice) {
                case 1 -> watchManager.displayAllWatches();
                case 2 -> addNewWatch();
                case 3 -> removeWatch();
                case 4 -> updateWatch();
                case 5 -> searchWatch();
                case 6 -> addStock();
                case 7, 8 -> processSale();
                case 9 -> watchManager.displaySalesReport();
                case 10 -> watchManager.displayBillHistory();
                case 0 -> {
                    System.out.println("Exiting...");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }

            System.out.println("Press Enter to continue...");
            scanner.nextLine();
            scanner.nextLine();
        }
    }

    public static void main(String[] args) {
        new WatchStoreApp().run();
    }
}

// Watch class
class Watch {
    private int id;
    private String brand, model, category;
    private double price;
    private int quantity;

    public Watch(int id, String brand, String model, double price, int quantity, String category) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.price = price;
        this.quantity = quantity;
        this.category = category;
    }

    public int getId() { return id; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int q) { this.quantity = q; }

    @Override
    public String toString() {
        return "ID: " + id + " | " + brand + " " + model + " | ₹" + price + " | Qty: " + quantity + " | Category: " + category;
    }
}

// Bill class
class Bill {
    private String customerName;
    private Date date;
    private List<String> items;
    private double totalAmount;

    public Bill(String customerName) {
        this.customerName = customerName;
        this.date = new Date();
        this.items = new ArrayList<>();
        this.totalAmount = 0;
    }

    public void addItem(String item, int qty, double price) {
        items.add(item + " x" + qty + " = ₹" + (price * qty));
        totalAmount += price * qty;
    }

    public String generateBillReceipt() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n======= BILL RECEIPT =======\n");
        sb.append("Customer: ").append(customerName).append("\n");
        sb.append("Date: ").append(date).append("\n");
        for (String item : items) {
            sb.append(item).append("\n");
        }
        sb.append("----------------------------\n");
        sb.append("Total: ₹").append(totalAmount).append("\n");
        sb.append("============================\n");
        return sb.toString();
    }
}

// WatchManager class
class WatchManager {
    private Map<Integer, Watch> watchMap = new HashMap<>();
    private List<Bill> billHistory = new ArrayList<>();

    public void addWatch(Watch w) {
        watchMap.put(w.getId(), w);
        System.out.println("Watch added!");
    }

    public void removeWatch(int id) {
        if (watchMap.remove(id) != null)
            System.out.println("Watch removed.");
        else
            System.out.println("Watch not found.");
    }

    public void updateWatch(int id, Scanner scanner) {
        Watch w = watchMap.get(id);
        if (w == null) {
            System.out.println("Watch not found.");
            return;
        }

        System.out.print("Enter new quantity: ");
        int qty = scanner.nextInt();
        w.setQuantity(qty);
        System.out.println("Watch updated.");
    }

    public Watch findWatch(int id) {
        return watchMap.get(id);
    }

    public void displayAllWatches() {
        System.out.println("\n=== AVAILABLE WATCHES ===");
        if (watchMap.isEmpty()) {
            System.out.println("No watches available.");
        } else {
            watchMap.values().forEach(System.out::println);
        }
    }

    public void addStock(int id, int qty) {
        Watch w = watchMap.get(id);
        if (w != null) {
            w.setQuantity(w.getQuantity() + qty);
            System.out.println("Stock updated.");
        } else {
            System.out.println("Watch not found.");
        }
    }

    public Bill processPurchase(String customerName, Map<Integer, Integer> cart) {
        Bill bill = new Bill(customerName);

        for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
            int id = entry.getKey();
            int qty = entry.getValue();
            Watch w = watchMap.get(id);

            if (w == null || w.getQuantity() < qty) {
                System.out.println("Insufficient stock for ID: " + id);
                return null;
            }

            w.setQuantity(w.getQuantity() - qty);
            bill.addItem(w.getBrand() + " " + w.getModel(), qty, w.getPrice());
        }

        billHistory.add(bill);
        return bill;
    }

    public void displaySalesReport() {
        System.out.println("\n=== SALES REPORT ===");
        System.out.println("Total Bills: " + billHistory.size());
    }

    public void displayBillHistory() {
        System.out.println("\n=== BILL HISTORY ===");
        if (billHistory.isEmpty()) {
            System.out.println("No bills yet.");
            return;
        }

        for (Bill b : billHistory) {
            System.out.println(b.generateBillReceipt());
        }
    }
}
