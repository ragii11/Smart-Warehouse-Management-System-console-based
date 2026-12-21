
package src;

import java.util.*;
import java.io.*;
import java.time.*;

public class Main {

    static Scanner sc = new Scanner(System.in);
    static final String FILE = "data/inventory.csv";

    // PRODUCT CLASS
    static class Product {
        String id, name, category, rack, supplier, expiry;
        int qty, reorder;
        double price;

        Product(String id, String name, String category, int qty,
                double price, int reorder, String rack,
                String supplier, String expiry) {
            this.id=id; this.name=name; this.category=category;
            this.qty=qty; this.price=price; this.reorder=reorder;
            this.rack=rack; this.supplier=supplier; this.expiry=expiry;
        }

        Product copy() {
            return new Product(id,name,category,qty,price,reorder,rack,supplier,expiry);
        }

        void show() {
            System.out.printf("%-8s %-18s %-14s %-8d %-10.2f %-5s%n",
                    id,name,category,qty,price,rack);
        }
    }

    // LINKED LIST
    static class Inventory {
        class Node {
            Product p;
            Node next;
            Node(Product p) { this.p=p; }
        }

        Node head;

        void add(Product p) {
            Node n=new Node(p);
            if(head==null) head=n;
            else {
                Node t=head;
                while(t.next!=null) t=t.next;
                t.next=n;
            }
        }

        Product find(String id) {
            for(Node n=head;n!=null;n=n.next)
                if(n.p.id.equalsIgnoreCase(id)) return n.p;
            return null;
        }

        boolean delete(String id) {
            Node n=head,prev=null;
            while(n!=null) {
                if(n.p.id.equalsIgnoreCase(id)) {
                    if(prev==null) head=n.next;
                    else prev.next=n.next;
                    return true;
                }
                prev=n;
                n=n.next;
            }
            return false;
        }

        ArrayList<Product> list() {
            ArrayList<Product> a=new ArrayList<>();
            for(Node n=head;n!=null;n=n.next) a.add(n.p);
            return a;
        }

        void display() {
            System.out.printf("%-8s %-18s %-14s %-8s %-10s %-5s%n",
                    "ID","Name","Category","Qty","Price","Rack");
            for(Node n=head;n!=null;n=n.next) n.p.show();
        }

        void restore(ArrayList<Product> a) {
            head=null;
            for(Product p:a) add(p.copy());
        }
    }

    static Inventory inventory=new Inventory();

    // ARRAY FOR RACKS
    static String[] racks=new String[20];

    static String allocateRack() {
        for(int i=0;i<racks.length;i++)
            if(racks[i]==null) return "R"+(i+1);
        return null;
    }

    static void rebuildRacks() {
        Arrays.fill(racks,null);
        for(Product p:inventory.list()) {
            try {
                int i=Integer.parseInt(p.rack.substring(1))-1;
                if(i>=0 && i<racks.length) racks[i]=p.id;
            } catch(Exception ignored) {}
        }
    }

    // QUEUE FOR ORDERS
    static class Order {
        String id,productId;
        int qty;
        Order(String id,String productId,int qty) {
            this.id=id; this.productId=productId; this.qty=qty;
        }
    }

    static Queue<Order> orders=new LinkedList<>();

    // STACK FOR UNDO
    static Stack<ArrayList<Product>> undo=new Stack<>();

    static void saveUndo() {
        ArrayList<Product> a=new ArrayList<>();
        for(Product p:inventory.list()) a.add(p.copy());
        undo.push(a);
    }

    static void undoLast() {
        if(undo.empty()) {
            System.out.println("Nothing to undo.");
            return;
        }
        inventory.restore(undo.pop());
        rebuildRacks();
        System.out.println("Operation undone.");
    }

    // INPUT METHODS
    static String input(String msg) {
        System.out.print(msg);
        return sc.nextLine().trim();
    }

    static int number(String msg) {
        while(true) {
            try { return Integer.parseInt(input(msg)); }
            catch(Exception e) { System.out.println("Enter valid number."); }
        }
    }

    static double decimal(String msg) {
        while(true) {
            try {
                double d=Double.parseDouble(input(msg));
                if(Double.isFinite(d) && d>=0) return d;
            } catch(Exception ignored) {}
            System.out.println("Enter valid price.");
        }
    }

    static boolean validDate(String date) {
        if(date.isEmpty()) return true;
        try { LocalDate.parse(date); return true; }
        catch(Exception e) { return false; }
    }

    // 1. ADD PRODUCT
    static void addProduct() {
        String id=input("Product ID: ");
        if(id.isEmpty() || inventory.find(id)!=null) {
            System.out.println("Invalid or duplicate ID.");
            return;
        }

        String name=input("Name: ");
        String category=input("Category: ");
        int qty=number("Quantity: ");
        double price=decimal("Price: ");
        int reorder=number("Reorder level: ");
        String supplier=input("Supplier: ");
        String expiry=input("Expiry (YYYY-MM-DD or blank): ");

        if(name.isEmpty() || category.isEmpty() || qty<0 ||
                reorder<0 || !validDate(expiry)) {
            System.out.println("Invalid details.");
            return;
        }

        String rack=allocateRack();
        if(rack==null) {
            System.out.println("Warehouse full.");
            return;
        }

        saveUndo();
        inventory.add(new Product(id,name,category,qty,price,
                reorder,rack,supplier,expiry));

        racks[Integer.parseInt(rack.substring(1))-1]=id;
        System.out.println("Product added. Rack: "+rack);
    }

    // 2. VIEW PRODUCTS
    static void viewProducts() {
        if(inventory.head==null) System.out.println("No products.");
        else inventory.display();
    }

    // 3. UPDATE PRODUCT
    static void updateProduct() {
        Product p=inventory.find(input("Product ID: "));
        if(p==null) {
            System.out.println("Product not found.");
            return;
        }

        int qty=number("New quantity: ");
        double price=decimal("New price: ");
        int reorder=number("New reorder level: ");
        String supplier=input("Supplier: ");
        String expiry=input("Expiry (YYYY-MM-DD or blank): ");

        if(qty<0 || reorder<0 || !validDate(expiry)) {
            System.out.println("Invalid details.");
            return;
        }

        saveUndo();
        p.qty=qty; p.price=price; p.reorder=reorder;
        p.supplier=supplier; p.expiry=expiry;
        System.out.println("Product updated.");
    }

    // 4. DELETE PRODUCT
    static void deleteProduct() {
        String id=input("Product ID: ");
        if(inventory.find(id)==null) {
            System.out.println("Product not found.");
            return;
        }
        saveUndo();
        inventory.delete(id);
        rebuildRacks();
        System.out.println("Product deleted.");
    }

    // 5 & 6. STOCK IN / OUT
    static void changeStock(boolean stockIn) {
        Product p=inventory.find(input("Product ID: "));
        if(p==null) {
            System.out.println("Product not found.");
            return;
        }

        int q=number("Quantity: ");
        if(q<=0 || (!stockIn && q>p.qty)) {
            System.out.println("Invalid quantity.");
            return;
        }

        saveUndo();
        p.qty+=stockIn?q:-q;
        System.out.println("Updated stock: "+p.qty);
    }

    // 7. LINEAR SEARCH
    static void linearSearch() {
        String id=input("Product ID: ");
        for(Product p:inventory.list()) {
            if(p.id.equalsIgnoreCase(id)) {
                p.show();
                return;
            }
        }
        System.out.println("Product not found.");
    }

    // 8. BINARY SEARCH
    static void binarySearch() {
        ArrayList<Product> a=inventory.list();
        a.sort(Comparator.comparing(p->p.id.toLowerCase()));

        String id=input("Product ID: ").toLowerCase();
        int low=0,high=a.size()-1;

        while(low<=high) {
            int mid=(low+high)/2;
            int c=a.get(mid).id.toLowerCase().compareTo(id);

            if(c==0) {
                a.get(mid).show();
                return;
            }
            if(c<0) low=mid+1;
            else high=mid-1;
        }
        System.out.println("Product not found.");
    }

    // 9. BUBBLE SORT
    static void bubbleSort() {
        ArrayList<Product> a=inventory.list();
        for(int i=0;i<a.size();i++)
            for(int j=0;j<a.size()-i-1;j++)
                if(a.get(j).qty>a.get(j+1).qty)
                    Collections.swap(a,j,j+1);

        a.forEach(Product::show);
    }

    // 10. SELECTION SORT
    static void selectionSort() {
        ArrayList<Product> a=inventory.list();
        for(int i=0;i<a.size();i++) {
            int min=i;
            for(int j=i+1;j<a.size();j++)
                if(a.get(j).price<a.get(min).price) min=j;
            Collections.swap(a,i,min);
        }
        a.forEach(Product::show);
    }

    // 11. STOCK AND EXPIRY ALERTS
    static void alerts() {
        LocalDate today=LocalDate.now();
        for(Product p:inventory.list()) {
            if(p.qty<=p.reorder)
                System.out.println("LOW STOCK: "+p.name);

            if(!p.expiry.isEmpty()) {
                LocalDate d=LocalDate.parse(p.expiry);
                if(!d.isAfter(today.plusDays(30)))
                    System.out.println("EXPIRY ALERT: "+p.name);
            }
        }
    }

    // 12. INVENTORY REPORT
    static void report() {
        int units=0;
        double value=0;

        for(Product p:inventory.list()) {
            units+=p.qty;
            value+=p.qty*p.price;
        }

        System.out.println("Product types: "+inventory.list().size());
        System.out.println("Total units: "+units);
        System.out.printf("Inventory value: Rs. %.2f%n",value);
    }

    // 13. ADD ORDER
    static void addOrder() {
        String id=input("Order ID: ");
        String pid=input("Product ID: ");
        int qty=number("Quantity: ");

        if(id.isEmpty() || pid.isEmpty() || qty<=0) {
            System.out.println("Invalid order.");
            return;
        }

        orders.add(new Order(id,pid,qty));
        System.out.println("Order added.");
    }

    // 14. VIEW ORDERS
    static void viewOrders() {
        if(orders.isEmpty()) {
            System.out.println("No pending orders.");
            return;
        }
        for(Order o:orders)
            System.out.println(o.id+" | "+o.productId+" | "+o.qty);
    }

    // 15. DISPATCH ORDER
    static void dispatchOrder() {
        Order o=orders.peek();
        if(o==null) {
            System.out.println("No pending orders.");
            return;
        }

        Product p=inventory.find(o.productId);
        if(p==null || p.qty<o.qty) {
            System.out.println("Product missing or insufficient stock.");
            return;
        }

        saveUndo();
        p.qty-=o.qty;
        orders.remove();
        System.out.println("Order dispatched: "+o.id);
    }

    // 17. RACK MAP
    static void rackMap() {
        for(int i=0;i<racks.length;i++)
            System.out.println("R"+(i+1)+" : "+
                    (racks[i]==null?"Empty":racks[i]));
    }

    // 18. TOWER OF HANOI
    static void hanoi(int n,char from,char aux,char to) {
        if(n==1) {
            System.out.println("Move crate "+from+" -> "+to);
            return;
        }
        hanoi(n-1,from,to,aux);
        System.out.println("Move crate "+from+" -> "+to);
        hanoi(n-1,aux,from,to);
    }

    static void crateShifting() {
        int n=number("Number of crates (1-8): ");
        if(n<1 || n>8) {
            System.out.println("Enter 1 to 8.");
            return;
        }
        hanoi(n,'A','B','C');
    }

    // SAVE INVENTORY
    static String clean(String s) {
        return s.replace(","," ").replace("\n"," ");
    }

    static void save() {
        try {
            new File("data").mkdirs();
            PrintWriter w=new PrintWriter(new FileWriter(FILE));
            w.println("id,name,category,quantity,price,reorderLevel,rack,supplier,expiry");

            for(Product p:inventory.list())
                w.println(String.join(",",clean(p.id),clean(p.name),
                        clean(p.category),""+p.qty,""+p.price,
                        ""+p.reorder,clean(p.rack),clean(p.supplier),
                        clean(p.expiry)));

            w.close();
            System.out.println("Inventory saved.");
        } catch(Exception e) {
            System.out.println("Save error: "+e.getMessage());
        }
    }

    // LOAD INVENTORY
    static void load() {
        File f=new File(FILE);
        if(!f.exists()) return;

        try(BufferedReader r=new BufferedReader(new FileReader(f))) {
            String line;
            r.readLine();

            while((line=r.readLine())!=null) {
                String[] x=line.split(",",-1);
                if(x.length!=9 || inventory.find(x[0])!=null) continue;

                try {
                    inventory.add(new Product(x[0],x[1],x[2],
                            Integer.parseInt(x[3]),
                            Double.parseDouble(x[4]),
                            Integer.parseInt(x[5]),x[6],x[7],x[8]));
                } catch(Exception ignored) {}
            }
        } catch(Exception e) {
            System.out.println("Load error: "+e.getMessage());
        }

        rebuildRacks();
    }

    // MAIN MENU
    static void menu() {
        while(true) {
            System.out.println("""
            
            ==========================================
                 SMART WAREHOUSE MANAGEMENT SYSTEM
            ==========================================
            1.  Add Product
            2.  View All Products
            3.  Update Product
            4.  Delete Product
            5.  Stock In
            6.  Stock Out
            7.  Linear Search by ID
            8.  Binary Search by ID
            9.  Bubble Sort by Quantity
            10. Selection Sort by Price
            11. Low Stock and Expiry Alerts
            12. Inventory Report
            13. Add Customer Order
            14. View Pending Orders
            15. Dispatch Next Order
            16. Undo Last Inventory Operation
            17. View Warehouse Rack Map
            18. Tower of Hanoi Crate Shifting
            0.  Save and Exit
            ==========================================
            """);

            int choice=number("Enter your choice: ");

            switch(choice) {
                case 1 -> addProduct();
                case 2 -> viewProducts();
                case 3 -> updateProduct();
                case 4 -> deleteProduct();
                case 5 -> changeStock(true);
                case 6 -> changeStock(false);
                case 7 -> linearSearch();
                case 8 -> binarySearch();
                case 9 -> bubbleSort();
                case 10 -> selectionSort();
                case 11 -> alerts();
                case 12 -> report();
                case 13 -> addOrder();
                case 14 -> viewOrders();
                case 15 -> dispatchOrder();
                case 16 -> undoLast();
                case 17 -> rackMap();
                case 18 -> crateShifting();
                case 0 -> {
                    save();
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    public static void main(String[] args) {
        load();
        System.out.println("Warehouse inventory loaded.");
        menu();
    }
}
