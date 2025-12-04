import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

// Main GUI class
public class RestaurantGUIApp extends JFrame {

    // Data lists
    private List<MenuItem> menu = new ArrayList<>();
    private List<Order> orders = new ArrayList<>();
    private List<Reservation> reservations = new ArrayList<>();

    // For order tab
    private DefaultListModel<MenuItem> menuListModel = new DefaultListModel<>();
    private JList<MenuItem> menuList;
    private JTextField quantityField;
    private DefaultListModel<OrderItem> cartListModel = new DefaultListModel<>();
    private JList<OrderItem> cartList;
    private JLabel totalLabel;

    // For reservation tab
    private JTextField resNameField;
    private JTextField resPeopleField;
    private JTextField resDateTimeField;
    private JTextArea resDisplayArea;

    // For view all tab
    private JTextArea allDisplayArea;

    private int orderCounter = 1;
    private int reservationCounter = 1;

    public RestaurantGUIApp() {
        setTitle("Restaurant Reservation & Food Ordering");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // center

        seedMenu();
        initComponents();
    }

    // Add some sample menu items
    private void seedMenu() {
        menu.add(new MenuItem(1, "Margherita Pizza", 250.0, "Main Course"));
        menu.add(new MenuItem(2, "Paneer Butter Masala", 220.0, "Main Course"));
        menu.add(new MenuItem(3, "Masala Dosa", 120.0, "Snacks"));
        menu.add(new MenuItem(4, "Cold Coffee", 80.0, "Beverage"));
        menu.add(new MenuItem(5, "Gulab Jamun", 60.0, "Dessert"));

        for (MenuItem item : menu) {
            menuListModel.addElement(item);
        }
    }

    private void initComponents() {
        JTabbedPane tabs = new JTabbedPane();

        // 1. Order Food Tab
        JPanel orderPanel = createOrderPanel();
        tabs.addTab("Order Food", orderPanel);

        // 2. Reservations Tab
        JPanel reservationPanel = createReservationPanel();
        tabs.addTab("Reservations", reservationPanel);

        // 3. View All Tab
        JPanel viewPanel = createViewAllPanel();
        tabs.addTab("View All", viewPanel);

        add(tabs);
    }

    private JPanel createOrderPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Left side: Menu list
        menuList = new JList<>(menuListModel);
        menuList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane menuScroll = new JScrollPane(menuList);
        menuScroll.setBorder(BorderFactory.createTitledBorder("Menu"));

        // Center: Cart list
        cartListModel = new DefaultListModel<>();
        cartList = new JList<>(cartListModel);
        JScrollPane cartScroll = new JScrollPane(cartList);
        cartScroll.setBorder(BorderFactory.createTitledBorder("Cart"));

        // Top middle: quantity + add button
        JPanel topCenterPanel = new JPanel();
        topCenterPanel.add(new JLabel("Quantity:"));
        quantityField = new JTextField("1", 5);
        topCenterPanel.add(quantityField);
        JButton addToCartBtn = new JButton("Add to Cart");
        topCenterPanel.add(addToCartBtn);

        // Bottom: total + place order button
        JPanel bottomPanel = new JPanel();
        totalLabel = new JLabel("Total: Rs. 0.0");
        JButton placeOrderBtn = new JButton("Place Order");
        JButton removeItemBtn = new JButton("Remove Selected");

        bottomPanel.add(totalLabel);
        bottomPanel.add(removeItemBtn);
        bottomPanel.add(placeOrderBtn);

        // Add listeners
        addToCartBtn.addActionListener(e -> addItemToCart());
        placeOrderBtn.addActionListener(e -> placeOrder());
        removeItemBtn.addActionListener(e -> removeSelectedCartItem());

        // Layout center
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(topCenterPanel, BorderLayout.NORTH);
        centerPanel.add(cartScroll, BorderLayout.CENTER);

        panel.add(menuScroll, BorderLayout.WEST);
        panel.add(centerPanel, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createReservationPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        formPanel.add(new JLabel("Customer Name:"));
        resNameField = new JTextField();
        formPanel.add(resNameField);

        formPanel.add(new JLabel("Number of People:"));
        resPeopleField = new JTextField();
        formPanel.add(resPeopleField);

        formPanel.add(new JLabel("Date & Time:"));
        resDateTimeField = new JTextField("25-11-2025 7:30 PM");
        formPanel.add(resDateTimeField);

        JButton saveResBtn = new JButton("Save Reservation");
        formPanel.add(new JLabel()); // empty cell
        formPanel.add(saveResBtn);

        resDisplayArea = new JTextArea();
        resDisplayArea.setEditable(false);
        JScrollPane scroll = new JScrollPane(resDisplayArea);
        scroll.setBorder(BorderFactory.createTitledBorder("Reservations"));

        saveResBtn.addActionListener(e -> saveReservation());

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createViewAllPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        allDisplayArea = new JTextArea();
        allDisplayArea.setEditable(false);
        JScrollPane scroll = new JScrollPane(allDisplayArea);
        scroll.setBorder(BorderFactory.createTitledBorder("All Orders & Reservations"));

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refreshAllDisplay());

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(refreshBtn, BorderLayout.SOUTH);

        return panel;
    }

    // ----- Order tab logic -----

    private void addItemToCart() {
        MenuItem selected = menuList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select an item from the menu.");
            return;
        }

        int qty;
        try {
            qty = Integer.parseInt(quantityField.getText().trim());
            if (qty <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid positive quantity.");
            return;
        }

        OrderItem orderItem = new OrderItem(selected, qty);
        cartListModel.addElement(orderItem);
        updateTotal();
    }

    private void removeSelectedCartItem() {
        int index = cartList.getSelectedIndex();
        if (index >= 0) {
            cartListModel.remove(index);
            updateTotal();
        } else {
            JOptionPane.showMessageDialog(this, "Select an item in cart to remove.");
        }
    }

    private void updateTotal() {
        double total = 0;
        for (int i = 0; i < cartListModel.getSize(); i++) {
            OrderItem oi = cartListModel.getElementAt(i);
            total += oi.getMenuItem().getPrice() * oi.getQuantity();
        }
        totalLabel.setText("Total: Rs. " + total);
    }

    private void placeOrder() {
        if (cartListModel.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty.");
            return;
        }

        String name = JOptionPane.showInputDialog(this, "Enter customer name:");
        if (name == null || name.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Order cancelled. Name is required.");
            return;
        }

        List<OrderItem> items = new ArrayList<>();
        double total = 0;

        for (int i = 0; i < cartListModel.getSize(); i++) {
            OrderItem oi = cartListModel.getElementAt(i);
            items.add(oi);
            total += oi.getMenuItem().getPrice() * oi.getQuantity();
        }

        Order order = new Order(orderCounter++, name.trim(), items, total);
        orders.add(order);

        JOptionPane.showMessageDialog(this,
                "Order placed!\n\n" + order.toString(),
                "Order Confirmation", JOptionPane.INFORMATION_MESSAGE);

        cartListModel.clear();
        updateTotal();
    }

    // ----- Reservation tab logic -----

    private void saveReservation() {
        String name = resNameField.getText().trim();
        String peopleStr = resPeopleField.getText().trim();
        String dateTime = resDateTimeField.getText().trim();

        if (name.isEmpty() || peopleStr.isEmpty() || dateTime.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.");
            return;
        }

        int numPeople;
        try {
            numPeople = Integer.parseInt(peopleStr);
            if (numPeople <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter valid number of people.");
            return;
        }

        Reservation res = new Reservation(reservationCounter++, name, numPeople, dateTime);
        reservations.add(res);

        resDisplayArea.append(res.toString() + "\n");
        JOptionPane.showMessageDialog(this, "Reservation saved!");

        resNameField.setText("");
        resPeopleField.setText("");
        // keep date/time as is for convenience
    }

    // ----- View all tab logic -----

    private void refreshAllDisplay() {
        StringBuilder sb = new StringBuilder();

        sb.append("=== ORDERS ===\n");
        if (orders.isEmpty()) {
            sb.append("No orders yet.\n");
        } else {
            for (Order o : orders) {
                sb.append(o.toString()).append("\n----------------------\n");
            }
        }

        sb.append("\n=== RESERVATIONS ===\n");
        if (reservations.isEmpty()) {
            sb.append("No reservations yet.\n");
        } else {
            for (Reservation r : reservations) {
                sb.append(r.toString()).append("\n");
            }
        }

        allDisplayArea.setText(sb.toString());
    }

    // ----- main -----

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new RestaurantGUIApp().setVisible(true);
        });
    }
}

// ===== Helper classes =====

class MenuItem {
    private int id;
    private String name;
    private double price;
    private String category;

    public MenuItem(int id, String name, double price, String category) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.category = category;
    }

    public int getId() { return id; }
    public double getPrice() { return price; }
    public String getName() { return name; }

    @Override
    public String toString() {
        return id + ". " + name + " - Rs. " + price + " (" + category + ")";
    }
}

class OrderItem {
    private MenuItem menuItem;
    private int quantity;

    public OrderItem(MenuItem menuItem, int quantity) {
        this.menuItem = menuItem;
        this.quantity = quantity;
    }

    public MenuItem getMenuItem() { return menuItem; }
    public int getQuantity() { return quantity; }

    @Override
    public String toString() {
        return menuItem.getName() + " x " + quantity + " (Rs. " +
                (menuItem.getPrice() * quantity) + ")";
    }
}

class Order {
    private int orderId;
    private String customerName;
    private List<OrderItem> items;
    private double totalAmount;

    public Order(int orderId, String customerName, List<OrderItem> items, double totalAmount) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.items = items;
        this.totalAmount = totalAmount;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Order ID: ").append(orderId).append("\n");
        sb.append("Customer: ").append(customerName).append("\n");
        sb.append("Items:\n");
        for (OrderItem oi : items) {
            sb.append("  - ").append(oi.toString()).append("\n");
        }
        sb.append("Total Amount: Rs. ").append(totalAmount);
        return sb.toString();
    }
}

class Reservation {
    private int reservationId;
    private String customerName;
    private int numPeople;
    private String dateTime;

    public Reservation(int reservationId, String customerName, int numPeople, String dateTime) {
        this.reservationId = reservationId;
        this.customerName = customerName;
        this.numPeople = numPeople;
        this.dateTime = dateTime;
    }

    @Override
    public String toString() {
        return "Reservation ID: " + reservationId +
               ", Name: " + customerName +
               ", People: " + numPeople +
               ", Date & Time: " + dateTime;
    }
}
