package l111;

import java.util.*;

//Base Item class
class Item {
 private String sku;
 private String name;
 private double unitPrice;
 private int qtyOnHand;
 private double weight;

 public Item(String sku, String name, double unitPrice, int qtyOnHand, double weight) {
     this.sku = sku;
     this.name = name;
     this.unitPrice = unitPrice;
     this.qtyOnHand = qtyOnHand;
     this.weight = weight;
 }

 // Getters & Setters
 public String getSku() { return sku; }
 public String getName() { return name; }
 public double getUnitPrice() { return unitPrice; }
 public int getQtyOnHand() { return qtyOnHand; }
 public double getWeight() { return weight; }

 public void setQtyOnHand(int qtyOnHand) { this.qtyOnHand = qtyOnHand; }

 public void receive(int qty) {
     this.qtyOnHand += qty;
 }

 public boolean pickPack(int qty) {
     if (qty <= qtyOnHand) {
         qtyOnHand -= qty;
         return true;
     }
     return false;
 }

 public double shippingCost(double weight) {
     return weight * 10; // basic cost per kg
 }

 public double shippingCost(double weight, double distance, boolean priority) {
     double base = weight * distance * 0.5;
     return priority ? base * 1.5 : base;
 }

 public String toString() {
     return name + " [SKU: " + sku + ", Qty: " + qtyOnHand + "]";
 }
}

//Fragile Item specialization
class FragileItem extends Item {
 public FragileItem(String sku, String name, double unitPrice, int qtyOnHand, double weight) {
     super(sku, name, unitPrice, qtyOnHand, weight);
 }

 @Override
 public boolean pickPack(int qty) {
     System.out.println("Handle with care: Fragile Item!");
     return super.pickPack(qty);
 }

 @Override
 public double shippingCost(double weight, double distance, boolean priority) {
     // Fragile handling adds surcharge
     return super.shippingCost(weight, distance, priority) + 20;
 }
}

//Perishable Item specialization
class PerishableItem extends Item {
 private Date expiryDate;

 public PerishableItem(String sku, String name, double unitPrice, int qtyOnHand, double weight, Date expiryDate) {
     super(sku, name, unitPrice, qtyOnHand, weight);
     this.expiryDate = expiryDate;
 }

 @Override
 public boolean pickPack(int qty) {
     System.out.println("Check expiry date before packing perishable!");
     return super.pickPack(qty);
 }

 @Override
 public double shippingCost(double weight, double distance, boolean priority) {
     // Cold storage cost added
     return super.shippingCost(weight, distance, priority) + 15;
 }
}

//Warehouse class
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

 public void addItem(Item item) {
     if (inventory.size() < capacity) {
         inventory.add(item);
         System.out.println("Item added to warehouse: " + item.getName());
     } else {
         System.out.println("Warehouse is full!");
     }
 }

 public void showInventory() {
     System.out.println("--- Warehouse Inventory ---");
     for (Item item : inventory) {
         System.out.println(item);
     }
 }

 public List<Item> getInventory() { return inventory; }
}

//Shipment class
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

 public void addItem(Item item, int qty) {
     if (item.pickPack(qty)) {
         items.add(item);
         System.out.println(qty + " units of " + item.getName() + " added to shipment.");
     } else {
         System.out.println("Not enough stock for: " + item.getName());
     }
 }

 public void updateStatus(String status) {
     this.status = status;
     System.out.println("Shipment status updated to: " + status);
 }

 public double calculateTotalShipping() {
     double total = 0;
     for (Item i : items) {
         total += i.shippingCost(i.getWeight(), 100, true);
     }
     return total;
 }

 public void showShipmentDetails() {
     System.out.println("--- Shipment " + shipId + " ---");
     System.out.println("Destination: " + destination + " | Carrier: " + carrier);
     System.out.println("Status: " + status);
     for (Item i : items) {
         System.out.println("Item: " + i.getName());
     }
     System.out.println("Total Shipping Cost: " + calculateTotalShipping());
 }
}

//Logistics Service class
class LogisticsService {
 public void processInbound(Warehouse wh, Item item) {
     wh.addItem(item);
 }

 public Shipment createShipment(String id, String dest, String carrier) {
     return new Shipment(id, dest, carrier);
 }

 public void dispatchShipment(Shipment shipment) {
     shipment.updateStatus("IN_TRANSIT");
 }

 public void deliverShipment(Shipment shipment) {
     shipment.updateStatus("DELIVERED");
 }
}

//Main Class
public class l111 {
 public static void main(String[] args) {
     Warehouse wh = new Warehouse("W1", "Chennai", 10);
     LogisticsService ls = new LogisticsService();

     // Create items
     Item tv = new FragileItem("SKU100", "LED TV", 30000, 5, 15);
     Item apple = new PerishableItem("SKU200", "Apple", 200, 50, 1, new Date());

     // Receive items into warehouse
     ls.processInbound(wh, tv);
     ls.processInbound(wh, apple);

     wh.showInventory();

     // Create shipment
     Shipment s1 = ls.createShipment("SHP1", "Bangalore", "DHL");
     s1.addItem(tv, 2);
     s1.addItem(apple, 10);

     s1.showShipmentDetails();

     // Dispatch and Deliver
     ls.dispatchShipment(s1);
     ls.deliverShipment(s1);
     s1.showShipmentDetails();

     // Final warehouse snapshot
     wh.showInventory();
 }
}

