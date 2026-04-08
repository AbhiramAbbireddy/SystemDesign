package SystemDesign.Order;

import java.util.*;

class Item {
    String name;
    double price;
    int quantity_in_hand;
    int reorder_level;

    public Item(String name, double price, int quantity_in_hand, int reorder_level) {
        this.name = name;
        this.price = price;
        this.quantity_in_hand = quantity_in_hand;
        this.reorder_level = reorder_level;
    }
}

class Customer {
    String name;
    String addr;
    int phno;
    String mail;

    public Customer(String name, String addr, int phno, String mail) {
        this.name = name;
        this.addr = addr;
        this.phno = phno;
        this.mail = mail;
    }
}

class Order {
    int order_id;
    Customer customer;
    List<Item> items;
    double totalAmount;
    Date date;

    public Order(int order_id, Customer customer, List<Item> items, double totalAmount) {
        this.order_id = order_id;
        this.customer = customer;
        this.items = items;
        this.totalAmount = totalAmount;
        this.date = new Date();
    }
}

public class Main {
    public static void main(String[] args) {
        Scanner sc=new Scanner(System.in);
        List<Item> items=new ArrayList<>();
        List<Order> orders=new ArrayList<>();
        Map<String,Item> itemNamesMap=new HashMap<>();
        Map<String,List<String>> itemCustomers=new HashMap<>();
        Map<Integer,Order> orderIdMap=new HashMap<>();

        System.out.println("Enter no of items: ");
        int n=sc.nextInt();
        sc.nextLine();

        for(int i=0;i<n;i++) {
            System.out.println("Enter item name: ");
            String name=sc.nextLine();
            System.out.println("Enter item price: ");
            double price=sc.nextDouble();
            System.out.println("Enter item quantity: ");
            int quantity=sc.nextInt();
            System.out.println("Enter reorder level: ");
            int reorderLevel=sc.nextInt();
            sc.nextLine();

            Item item=new Item(name,price,quantity,reorderLevel);
            items.add(item);
            itemNamesMap.put(name,item);
        }

        int orderId=1;
        while(true) {
            System.out.println("\n1.Add Customer & Order");
            System.out.println("2.Search Item by Name");
            System.out.println("3.Search Items by Price");
            System.out.println("4.Get Order by ID");
            System.out.println("5.List Customers who purchased");
            System.out.println("6.Orders last week/month");
            System.out.println("7.Highest/Lowest Order");
            System.out.println("8.Exit");

            int ch=sc.nextInt();
            sc.nextLine();

            if(ch==1) {
                System.out.println("Enter customer name: ");
                String name=sc.nextLine();
                System.out.println("Enter customer addr: ");
                String addr=sc.nextLine();
                System.out.println("Enter customer phno: ");
                int phno=sc.nextInt();
                sc.nextLine();
                System.out.println("Enter customer mail: ");
                String mail=sc.nextLine();

                Customer customer=new Customer(name,addr,phno,mail);
                System.out.println("List of items available: ");
                for(Item it: items)
                    System.out.println(it.name+" "+it.price);

                List<Item> itemsList=new ArrayList<>();
                double total=0;

                System.out.println("Enter no of items to buy: ");
                int k=sc.nextInt();
                sc.nextLine();

                for(int i=0;i<k;i++) {
                    System.out.println("Enter item name: ");
                    String itemName=sc.nextLine();
                    if(itemNamesMap.containsKey(itemName)) {
                        Item it=itemNamesMap.get(itemName);
                        itemsList.add(it);
                        total+=it.price;
                        if(it.quantity_in_hand>0){
                            it.quantity_in_hand--;
                        }

                        if(!itemCustomers.containsKey(itemName)) itemCustomers.put(itemName,new ArrayList<>());
                        itemCustomers.get(itemName).add(customer.name);
                    }
                }

                Order order=new Order(orderId,customer,itemsList,total);
                orders.add(order);
                orderIdMap.put(orderId,order);
                System.out.println("Order placed. ID: "+orderId+" Total: "+total);
                orderId++;
            } else if(ch==2) {
                System.out.println("Enter item name: ");
                String name=sc.nextLine();
                if(itemNamesMap.containsKey(name)) {
                    Item it=itemNamesMap.get(name);
                    System.out.println(it.name+" "+it.price+" "+it.quantity_in_hand+" "+it.reorder_level);
                } else
                    System.out.println("Item not found");
            } else if(ch==3) {
                System.out.println("Enter your price: ");
                double price=sc.nextDouble();
                for(Item it: items) {
                    if(it.price==price)
                        System.out.println(it.name);
                }
            } else if(ch==4) {
                System.out.println("Enter Order Id: ");
                int id=sc.nextInt();
                if(orderIdMap.containsKey(id)) {
                    Order order=orderIdMap.get(id);
                    System.out.println("Customer: "+order.customer.name+" Total: "+order.totalAmount);
                } else
                    System.out.println("Not found");
            } else if(ch==5) {
                Set<String> set=new HashSet<>();
                for(List<String> list: itemCustomers.values()){
                    set.addAll(list);
                }
                System.out.println(set);
            } else if(ch==6) {
                Date now=new Date();
                System.out.println("Last Week Orders:");
                for(Order o:orders){
                    long diff=now.getTime()-o.date.getTime();
                    if(diff<=7L*24*60*60*1000){
                        System.out.println(o.order_id);
                    }
                }
                System.out.println("Last Month Orders:");
                for(Order o:orders){
                    long diff=now.getTime()-o.date.getTime();
                    if(diff<=30L*24*60*60*1000){
                        System.out.println(o.order_id);
                    }
                }
            } else if(ch==7) {
                if(orders.size()==0) continue;
                Order max=orders.get(0);
                Order min=orders.get(0);
                for(Order o:orders){
                    if(o.totalAmount>max.totalAmount)
                        max=o;
                    if(o.totalAmount<min.totalAmount)
                        min=o;
                }
                System.out.println("Highest Order: "+max.order_id+" "+max.totalAmount);
                System.out.println("Lowest Order: "+min.order_id+" "+min.totalAmount);
            }
        }
    }
}