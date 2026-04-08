package SystemDesign.Order;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Scanner;

class TrackItem {
    String itemName;
    double price;
    int quantityInHand;
    int reorderLevel;

    public TrackItem(String itemName, double price, int quantityInHand, int reorderLevel) {
        this.itemName = itemName;
        this.price = price;
        this.quantityInHand = quantityInHand;
        this.reorderLevel = reorderLevel;
    }
}
class TrackCustomer {
    String name;
    String address;
    String phone;
    String email;

    public TrackCustomer(String name, String address, String phone, String email) {
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.email = email;
    }

}
class Transaction {
    int orderId;
    String customerName;
    ArrayList<OrderItem> items=new ArrayList<>();
    double total;
    Date date;

    public Transaction(int orderId, String customerName, ArrayList<OrderItem> items, double total, Date date) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.items = items;
        this.total = total;
        this.date = date;
    }

    void addItem(OrderItem item) {
        items.add(item);
        total+=item.getAmount();
    }
    void display() {
        System.out.println("Order Id: "+orderId);
        System.out.println("Customer: "+customerName);
        for(OrderItem i: items) {
            System.out.println(i.prodName+"Qty:"+i.quantity+" Amount:"+i.getAmount());
        }
        System.out.println("Total:"+total);
        System.out.println("Date: "+date);
    }
}
class OrderItem {
    String prodName;
    int quantity;
    double price;

    public OrderItem(String prodName, int quantity, double price) {
        this.prodName = prodName;
        this.quantity = quantity;
        this.price = price;
    }
    double getAmount() {
        return quantity*price;
    }
}
public class OrderTrack {
    static ArrayList<TrackItem> items=new ArrayList<>();
    static ArrayList<TrackCustomer> customers=new ArrayList<>();
    static HashMap<Integer,Transaction> order=new HashMap<>();
    static HashMap<String, ArrayList<String>> itemCustomer=new HashMap<>();
    static HashMap<String,ArrayList<String>> customerPur=new HashMap<>();
    public static void main(String[] args) {
        Scanner sc=new Scanner(System.in);
        System.out.println("Enter no of items: ");
        int n=sc.nextInt();
        sc.nextLine();
        for(int i=0;i<n;i++) {
            String name=sc.nextLine();
            double price=sc.nextDouble();
            int qty=sc.nextInt();
            int rl=sc.nextInt();
            sc.nextLine();
            items.add(new TrackItem(name,price,qty,rl));
        }
        System.out.println("Enter no of items: ");
        n=sc.nextInt();
        sc.nextLine();
        for(int i=0;i<n;i++) {
            String name=sc.nextLine();
            String addr=sc.nextLine();
            String ph=sc.nextLine();
            String email=sc.nextLine();
            customers.add(new TrackCustomer(name,addr,ph,email));
        }
        for(int i=0;i<n;i++) {
            String name=sc.nextLine();
            double price=sc.nextDouble();
            int qty=sc.nextInt();
            int rl=sc.nextInt();
            sc.nextLine();
        }
    }
}
