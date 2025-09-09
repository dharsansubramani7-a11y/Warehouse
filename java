package demo;
 
import java.util.*;

// ---------------------- Item Class ----------------------
class Item {
    private String sku;
    private String name;
    private double unitPrice;
    private int qtyOnHand;

    public Item(String sku, String name, double unitPrice, int qtyOnHand) {
        this.sku = sku;
        this.name = name;
        this.unitPrice = unitPrice;
        this.qtyOnHand = qtyOnHand;
    }

    // Getters and Setters
    public String getSku() { return sku; }
    public String getName() { return name; }
    public double getUnitPrice() { return unitPrice; }
    public int getQtyOnHand() { return qtyOnHand; }

    public void addStock(int qty) {
        this.qtyOnHand += qty;
    }

    public void reduceStock(int qty) {
        if (qty <= qtyOnHand) {
            this.qtyOnHand -= qty;
        } else {
            System.out.println("Not enough stock!");
        }
    }

    public double shippingCost(double weight) {
        return weight * 10; // default shipping rate
    }

    @Override
    public String toString() {
        return sku + " - " + name + " | Price: " + unitPrice + " | Qty: " + qtyOnHand;
    }
}

// ---------------------- FragileItem (Inheritance + Override) ----------------------
class FragileItem extends Item {
    private double fragileHandlingFee;

    public FragileItem(String sku, String name, double unitPrice, int qtyOnHand, double fragileHandlingFee) {
        super(sku, name, unitPrice, qtyOnHand);
        this.fragileHandlingFee = fragileHandlingFee;
    }

    @Override
    public double shippingCost(double weight) {
        return super.shippingCost(weight) + fragileHandlingFee;
    }
}

// ---------------------- PerishableItem (Inheritance + Override) ----------------------
class PerishableItem extends Item {
    private int shelfLifeDays;

    public PerishableItem(String sku, String name, double unitPrice, int qtyOnHand, int shelfLifeDays) {
        super(sku, name, unitPrice, qtyOnHand);
        this.shelfLifeDays = shelfLifeDays;
    }

    @Override
    public double shippingCost(double weight) {
        return super.shippingCost(weight) + (shelfLifeDays < 5 ? 20 : 5); // extra fee if shelf life is short
    }
}

// ---------------------- Warehouse Class ----------------------
class Warehouse {
    private String whId;
    private String location;
    private int capacity;
    private List<Item> inventory;

    public Warehouse(String whId, String location, int capacity) {
        this.whId = whId;
        this.location = location;
        this.capacity = capacity;
        this.inventory = new ArrayList<>();
    }

    public void receive(Item item) {
        if (inventory.size() < capacity) {
            inventory.add(item);
            System.out.println("Item received: " + item);
        } else {
            System.out.println("Warehouse is full!");
        }
    }

    public void showInventory() {
        System.out.println("---- Warehouse Inventory ----");
        for (Item item : inventory) {
            System.out.println(item);
        }
    }

    public List<Item> getInventory() {
        return inventory;
    }
}

// ---------------------- Shipment Class ----------------------
class Shipment {
    private String shipId;
    private String destination;
    private List<Item> items;
    private String status;
    private String carrier;

    public Shipment(String shipId, String destination, String carrier) {
        this.shipId = shipId;
        this.destination = destination;
        this.carrier = carrier;
        this.items = new ArrayList<>();
        this.status = "CREATED";
    }

    public void addItem(Item item) {
        items.add(item);
    }

    public void updateStatus(String newStatus) {
        this.status = newStatus;
        System.out.println("Shipment " + shipId + " status updated to: " + status);
    }

    public double calculateTotalShippingCost() {
        double total = 0;
        for (Item item : items) {
            total += item.shippingCost(5); // assume weight=5 for each
        }
        return total;
    }

    public void showShipmentDetails() {
        System.out.println("Shipment ID: " + shipId);
        System.out.println("Destination: " + destination);
        System.out.println("Carrier: " + carrier);
        System.out.println("Status: " + status);
        for (Item item : items) {
            System.out.println(" - " + item);
        }
        System.out.println("Total Shipping Cost: " + calculateTotalShippingCost());
    }
}

// ---------------------- LogisticsService Class ----------------------
class LogisticsService {
    public void processInbound(Warehouse warehouse, Item item) {
        warehouse.receive(item);
    }

    public void processOutbound(Shipment shipment) {
        shipment.updateStatus("IN_TRANSIT");
    }

    public void deliver(Shipment shipment) {
        shipment.updateStatus("DELIVERED");
    }
}


                
//---------------------- Main Class ----------------------
public class WarehouseAppMain {
public static void main(String[] args) {
   // Create warehouse
   Warehouse wh = new Warehouse("W1", "Chennai", 5);

   // Create items
   Item laptop = new Item("I001", "Laptop", 50000, 10);
   FragileItem glass = new FragileItem("I002", "Glass Vase", 2000, 5, 50);
   PerishableItem milk = new PerishableItem("I003", "Milk Pack", 50, 100, 3);

   // Logistics Service 
   LogisticsService service = new LogisticsService();

   // Inbound (receiving items)
   service.processInbound(wh, laptop);
   service.processInbound(wh, glass);
   service.processInbound(wh, milk);

   wh.showInventory();

   // Create a shipment
   Shipment s1 = new Shipment("S001", "Bangalore", "DHL");
   s1.addItem(laptop);
   s1.addItem(glass);

   // Process shipment
   s1.showShipmentDetails();
   service.processOutbound(s1);
   service.deliver(s1);
   s1.showShipmentDetails();
}
}
