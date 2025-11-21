import java.util.*;

// ======================
// Book in Inventory
// ======================
class Book {
    int id;
    String title;
    String author;
    int stock;
    double price; // NEW

    public Book(int id, String title, String author, int stock, double price) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.stock = stock;
        this.price = price;
    }

    @Override
    public String toString() {
        return String.format("[%d] \"%s\" by %s - $%.2f (stock: %d%s)",
                id, title, author, price, stock, stock == 0 ? " - OUT OF STOCK" : "");
    }
}

// ======================
// Order Item
// ======================
class OrderItem {
    int bookId;
    String title;
    String author;
    int qtyRequested;
    double price; // NEW

    public OrderItem(int bookId, String title, String author, int qtyRequested, double price) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.qtyRequested = qtyRequested;
        this.price = price;
    }

    @Override
    public String toString() {
        return String.format("\"%s\" by %s - $%.2f x%d", 
            title, author, price, qtyRequested);
    }
}

// ======================
// Order
// ======================
class Order {
    int orderId;
    String customerName;
    String shippingAddress;
    List<OrderItem> items;
    String status;

    public Order(int orderId, String customerName, String shippingAddress, List<OrderItem> items) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.shippingAddress = shippingAddress;
        this.items = items;
        this.status = "Queued";
    }
}

// ======================
// Merge Sort (Title + Price)
// ======================
class MergeSorter {

    // --- Sort by Title ---
    public static void sortByTitle(List<OrderItem> list) {
        if (list.size() <= 1) return;

        int mid = list.size() / 2;
        List<OrderItem> left = new ArrayList<>(list.subList(0, mid));
        List<OrderItem> right = new ArrayList<>(list.subList(mid, list.size()));

        sortByTitle(left);
        sortByTitle(right);
        mergeByTitle(list, left, right);
    }

    private static void mergeByTitle(List<OrderItem> dest, List<OrderItem> left, List<OrderItem> right) {
        int i = 0, j = 0, k = 0;

        while (i < left.size() && j < right.size()) {
            if (left.get(i).title.compareToIgnoreCase(right.get(j).title) <= 0) {
                dest.set(k++, left.get(i++));
            } else {
                dest.set(k++, right.get(j++));
            }
        }

        while (i < left.size()) dest.set(k++, left.get(i++));
        while (j < right.size()) dest.set(k++, right.get(j++));
    }


    // --- Sort by Price ---
    public static void sortByPrice(List<OrderItem> list) {
        if (list.size() <= 1) return;

        int mid = list.size() / 2;
        List<OrderItem> left = new ArrayList<>(list.subList(0, mid));
        List<OrderItem> right = new ArrayList<>(list.subList(mid, list.size()));

        sortByPrice(left);
        sortByPrice(right);
        mergeByPrice(list, left, right);
    }

    private static void mergeByPrice(List<OrderItem> dest, List<OrderItem> left, List<OrderItem> right) {
        int i = 0, j = 0, k = 0;

        while (i < left.size() && j < right.size()) {
            if (left.get(i).price <= right.get(j).price) {
                dest.set(k++, left.get(i++));
            } else {
                dest.set(k++, right.get(j++));
            }
        }

        while (i < left.size()) dest.set(k++, left.get(i++));
        while (j < right.size()) dest.set(k++, right.get(j++));
    }
}


// ======================
// MAIN PROGRAM
// ======================
public class OnlineBookstoreConsole {

    private static List<Book> inventory = new ArrayList<>();
    private static Queue<Order> orderQueue = new LinkedList<>();
    private static Map<Integer, Order> orderRegistry = new HashMap<>();
    private static int nextOrderId = 1001;

    public static void main(String[] args) {

        initInventory();
        Scanner sc = new Scanner(System.in);

        System.out.println("=== Online Bookstore - Order Placement Demo ===\n");

        // Show inventory
        System.out.println("Available books in inventory:");
        for (Book b : inventory) System.out.println(b);
        System.out.println();

        // Collect order info
        System.out.print("Question: Enter customer name: ");
        String name = sc.nextLine().trim();

        System.out.print("Question: Enter shipping address: ");
        String address = sc.nextLine().trim();

        List<OrderItem> items = new ArrayList<>();

        while (true) {
            System.out.println();
            System.out.print("Question: Enter book id to add (or 0 to finish): ");
            int bookId;

            try {
                bookId = Integer.parseInt(sc.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Output: Invalid id.");
                continue;
            }

            if (bookId == 0) break;

            Book chosen = findBookById(bookId);

            if (chosen == null) {
                System.out.println("Output: Book ID not found.");
                continue;
            }

            if (chosen.stock == 0) {
                System.out.println("Output: This book is OUT OF STOCK.");
                continue;
            }

            System.out.print("Question: Enter quantity for \"" + chosen.title + "\": ");
            int qty;

            try {
                qty = Integer.parseInt(sc.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Output: Invalid quantity.");
                continue;
            }

            if (qty <= 0) {
                System.out.println("Output: Quantity must be > 0.");
                continue;
            }

            // add item
            items.add(new OrderItem(
                    chosen.id,
                    chosen.title,
                    chosen.author,
                    qty,
                    chosen.price
            ));

            System.out.println("Output: Added \"" + chosen.title + "\" x" + qty);
        }

        // no items
        if (items.isEmpty()) {
            System.out.println("\nOutput: No items in order. Exiting.");
            return;
        }

        // create order
        Order newOrder = new Order(nextOrderId++, name, address, items);
        orderQueue.add(newOrder);
        orderRegistry.put(newOrder.orderId, newOrder);

        System.out.println("\nOutput: Order placed! Order ID = " + newOrder.orderId + "\n");

        // ======================
        // PROCESS ORDER
        // ======================
        System.out.println("Processing next order in queue...\n");
        //Xem order o dau tien trong hang doi
        Order head = orderQueue.peek();
        if (head == null) {
            System.out.println("Output: Queue is empty.");
            return;
        }

        System.out.println("Output: Checking availability for Order ID " + head.orderId);

        boolean allAvailable = true;

        for (OrderItem it : head.items) {
            Book b = findBookById(it.bookId);

            if (b == null || b.stock == 0) {
                System.out.println("Output: \"" + it.title + "\" is OUT OF STOCK.");
                allAvailable = false;
            } else if (b.stock < it.qtyRequested) {
                System.out.println("Output: Not enough stock for \"" + it.title + "\".");
                allAvailable = false;
            } else {
                System.out.println("Output: \"" + it.title + "\" OK");
            }
        }

        // If missing stock → put on hold
        if (!allAvailable) {
            head.status = "On Hold - Insufficient Stock";
            System.out.println("\nOutput: Order cannot be fulfilled completely. Status: " + head.status);
        } 
        else {
            // All available → sort

            System.out.println("\nChoose sorting method:");
            System.out.println("1. Sort by Title");
            System.out.println("2. Sort by Price");
            System.out.print("Your choice: ");
            int sortChoice = Integer.parseInt(sc.nextLine().trim());

            if (sortChoice == 1)
                MergeSorter.sortByTitle(head.items);
            else if (sortChoice == 2)
                MergeSorter.sortByPrice(head.items);
            else {
                System.out.println("Invalid choice → default Title sort.");
                MergeSorter.sortByTitle(head.items);
            }

            System.out.println("\nOutput: Sorted items:");
            for (OrderItem it : head.items) System.out.println(" - " + it);

            // reduce stock
            for (OrderItem it : head.items) {
                Book b = findBookById(it.bookId);
                if (b != null) b.stock -= it.qtyRequested;
            }

            // remove from queue o dau tien
            orderQueue.poll();
            head.status = "Confirmed";

            System.out.println("\nOutput: Order confirmed and removed from queue.");
            System.out.println("Updated inventory:");
            for (Book b : inventory) System.out.println(b);
        }

        // Track an order
        System.out.println();
        System.out.print("Question: Enter an Order ID to track (or 0 to skip): ");
        int trackId = Integer.parseInt(sc.nextLine().trim());

        if (trackId != 0) {
            Order found = orderRegistry.get(trackId);
            if (found == null) {
                System.out.println("Output: Order not found.");
            } else {
                System.out.println("Output: Order Status = " + found.status);
                System.out.println("Customer: " + found.customerName);
                System.out.println("Address: " + found.shippingAddress);
                System.out.println("Items:");
                for (OrderItem it : found.items)
                    System.out.println(" - " + it);
            }
        }

        System.out.println("\n=== END OF DEMO ===");
    }

    private static void initInventory() {
        inventory.add(new Book(1, "Java Basics", "Author A", 5, 19.99));
        inventory.add(new Book(2, "Data Structures", "Author B", 2, 14.50));
        inventory.add(new Book(3, "Algorithms", "Author C", 0, 11.25)); // OUT OF STOCK
        inventory.add(new Book(4, "Clean Code", "Author D", 3, 30.00));
        inventory.add(new Book(5, "Design Patterns", "Author E", 1, 45.80));
    }

    private static Book findBookById(int id) {
        for (Book b : inventory)
            if (b.id == id)
                return b;
        return null;
    }
}
