package eStore;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.ArrayList;
import java.util.List;


/* Name: <Kathlea Kim Corla>
   Course: CNT 4714 – Fall 2025
   Assignment title: Project 1 – An Event-driven Enterprise Simulation
   Date: Sunday September 7, 2025
*/

public class NileDotCom extends JFrame {
    
	// Constants
    private static final double TAX_RATE = 0.06;
    private static final int MAX_CART_ITEMS = 5;
    
    // Calculate discount based on quantity Method
    private double calculateDiscountRate(int quantity) {
        if (quantity >= 15) return 0.20;
        if (quantity >= 10) return 0.15;
        if (quantity >= 5) return 0.10;
        return 0.0;
    }
    
    // GUI Components
    private JTextField itemIdField, quantityField;
    private JTextArea detailsArea, cartArea;
    private JLabel itemNumberLabel, quantityLabel, detailsLabel, subtotalLabel;
    private JButton searchButton, addToCartButton, deleteLastButton, emptyCartButton, checkoutButton, exitButton;
    
    // Shopping cart Variables
    private List<CartItem> shoppingCart;
    private double currentSubtotal;
    private int currentItemNumber;
    
    // Current item being processed variables
    private Item currentItem;
    private int currentQuantity;
    private double currentDiscountRate;
    private double currentItemTotal;
    
    // Styles Variables
    
    // Sunset Theme Colors Variables for Styling
    private final Color SUNSET_ORANGE = new Color(255, 140, 0);
    private final Color SUNSET_RED = new Color(205, 92, 92);
    private final Color SUNSET_YELLOW = new Color(255, 215, 0);
    private final Color SUNSET_PURPLE = new Color(128, 0, 128);
    private final Color CREAM = new Color(255, 248, 220);
    private final Color WARM_GRAY = new Color(245, 245, 220);
    private final Color DARK_BROWN = new Color(101, 67, 33);
    
    // Constructor
    public NileDotCom() {
    	
    	// Setting up the GUI
        setTitle("Nile.Com - FALL 2025");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 700);
        setLocationRelativeTo(null);
        
        // Initializing the shopping cart
        shoppingCart = new ArrayList<>(); // ArrayList for shopping cart
        currentSubtotal = 0.0;
        currentItemNumber = 1;
        
        createGUI(); // Method to create the GUI
        updateGUI(); //Method to update the GUI
    }
    
    // Main Method
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            NileDotCom app = new NileDotCom();
            app.setVisible(true);
        });
    }
    
    // GUI Method
    private void createGUI() {
    	
        // Main panel with border layout
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(WARM_GRAY);
        
        // Input panel (North)
        JPanel inputPanel = createInputPanel();
        mainPanel.add(inputPanel, BorderLayout.NORTH);
        
        // Cart panel (Center)
        JPanel cartPanel = createCartPanel();
        mainPanel.add(cartPanel, BorderLayout.CENTER);
        
        // Button panel (South)
        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
//******************************************************************************************************************
    												// NORTH PANEL //
    private JPanel createInputPanel() {
    	
    	// Initializing my north panel's gridlayout
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        
        // North Panel's Style
        inputPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(SUNSET_ORANGE, 2), 
                "Order Here", 
                TitledBorder.CENTER, 
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 24),
                SUNSET_RED));
        
        inputPanel.setBackground(WARM_GRAY);
        
        // Custom font for labels
        Font labelFont = new Font("Ariel", Font.BOLD, 14);
        
        // Item number label
        itemNumberLabel = new JLabel("Enter ID for Item #1:");
        itemNumberLabel.setFont(labelFont);
        itemNumberLabel.setForeground(DARK_BROWN);
        inputPanel.add(itemNumberLabel);
        
        // Item ID field
        itemIdField = new JTextField();
        itemIdField.setFont(new Font("Arial", Font.PLAIN, 14));
        itemIdField.setBorder(BorderFactory.createCompoundBorder(new LineBorder(SUNSET_ORANGE, 1),
            new EmptyBorder(5, 8, 5, 8)));
        inputPanel.add(itemIdField);
        
        // Quantity label
        quantityLabel = new JLabel("Enter quantity for Item #1:");
        quantityLabel.setFont(labelFont);
        quantityLabel.setForeground(DARK_BROWN);
        inputPanel.add(quantityLabel);
        
        // Quantity field
        quantityField = new JTextField();
        quantityField.setFont(new Font("Arial", Font.PLAIN, 14));
        quantityField.setBorder(BorderFactory.createCompoundBorder(new LineBorder(SUNSET_ORANGE, 1),
            new EmptyBorder(5, 8, 5, 8)));
        inputPanel.add(quantityField);
        
        // Details label
        detailsLabel = new JLabel("Details for Item #1:");
        detailsLabel.setFont(labelFont);
        detailsLabel.setForeground(DARK_BROWN);
        inputPanel.add(detailsLabel);
        
        // Details area
        detailsArea = new JTextArea(2, 30);
        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setFont(new Font("Arial", Font.PLAIN, 14));
        detailsArea.setBackground(CREAM);
        detailsArea.setBorder(BorderFactory.createCompoundBorder(new LineBorder(SUNSET_ORANGE, 1),
            new EmptyBorder(5, 8, 5, 8)));
        JScrollPane detailsScroll = new JScrollPane(detailsArea);
        inputPanel.add(detailsScroll);
        
        return inputPanel;
    }
    
//******************************************************************************************************************
    												// CENTER PANEL //
    private JPanel createCartPanel() {
        JPanel cartPanel = new JPanel(new BorderLayout(5, 5));
        cartPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(DARK_BROWN, 2), 
                "Shopping Cart", 
                TitledBorder.CENTER, 
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 24),
                SUNSET_PURPLE));
        cartPanel.setBackground(WARM_GRAY);
        
        // Subtotal label
        subtotalLabel = new JLabel("Current Subtotal for 0 Item(s):");
        subtotalLabel.setFont(new Font("Arial", Font.BOLD, 14));
        subtotalLabel.setForeground(DARK_BROWN);
        subtotalLabel.setBorder(new EmptyBorder(5, 10, 5, 10));
        cartPanel.add(subtotalLabel, BorderLayout.NORTH);
        
        // Cart area
        cartArea = new JTextArea(10, 50);
        cartArea.setEditable(false);
        cartArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        cartArea.setBackground(CREAM);
        cartArea.setText("Your Shopping Cart Is Currently Empty");
        cartArea.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(SUNSET_ORANGE, 1),
                new EmptyBorder(5, 8, 5, 8)
            ));
        JScrollPane cartScroll = new JScrollPane(cartArea);
        cartPanel.add(cartScroll, BorderLayout.CENTER);
        
        return cartPanel;
    }
    
//******************************************************************************************************************
    										// SOUTH PANEL //
    
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new GridLayout(2, 3, 5, 5));
        buttonPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(SUNSET_YELLOW, 2), 
                "USER CONTROLS", 
                TitledBorder.CENTER, 
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 24),
                SUNSET_YELLOW));
        
        buttonPanel.setBackground(WARM_GRAY);
        
        // Button style
        Font buttonFont = new Font("Arial", Font.BOLD, 12);
        
        // First row of buttons
        searchButton = new JButton("Search For Item #1");
        searchButton.addActionListener(new SearchButtonListener());
        buttonPanel.add(searchButton);
        
        deleteLastButton = new JButton("Delete Last Item From Cart");
        deleteLastButton.addActionListener(new DeleteLastButtonListener());
        buttonPanel.add(deleteLastButton);
        
        emptyCartButton = new JButton("Empty Cart - Start A New Order");
        emptyCartButton.addActionListener(new EmptyCartButtonListener());
        buttonPanel.add(emptyCartButton);
        
        // Second row of buttons
        addToCartButton = new JButton("Add Item #1 To Cart");
        addToCartButton.addActionListener(new AddToCartButtonListener());
        addToCartButton.setEnabled(false);
        buttonPanel.add(addToCartButton);
        
        checkoutButton = new JButton("Check Out");
        checkoutButton.addActionListener(new CheckoutButtonListener());
        checkoutButton.setEnabled(false);
        buttonPanel.add(checkoutButton);
        
        exitButton = new JButton("Exit (Close App)");
        exitButton.addActionListener(new ExitButtonListener());
        buttonPanel.add(exitButton);
        
        return buttonPanel;
    }
    
    
//******************************************************************************************************************
    // Search for an item in the inventory file Method
    private Item findItemInInventory(String itemId) {
        try (BufferedReader reader = new BufferedReader(new FileReader("inventory.csv"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 5 && parts[0].trim().equals(itemId)) {
                    // Return the item details
                    return new Item(
                        parts[0].trim(), // id
                        parts[1].trim().replace("\"", ""), // description
                        Boolean.parseBoolean(parts[2].trim()), // inStock
                        Integer.parseInt(parts[3].trim()), // quantity
                        Double.parseDouble(parts[4].trim()) // price
                    );
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading inventory file: " + e.getMessage(), 
                                         "File Error", JOptionPane.ERROR_MESSAGE);
        }
        return null; // Item not found
    }
    

//******************************************************************************************************************
    // Data classes
    private class Item {
        String id;
        String description;
        boolean inStock;
        int quantity;
        double price;
        
        // Item constructor
        public Item(String id, String description, boolean inStock, int quantity, double price) {
            this.id = id;
            this.description = description;
            this.inStock = inStock;
            this.quantity = quantity;
            this.price = price;
        }
    }
    
    private class CartItem {
        String id;
        String description;
        double price;
        int quantity;
        double discountRate;
        double totalPrice;
        
        public CartItem(String id, String description, double price, int quantity, 
                       double discountRate, double totalPrice) {
            this.id = id;
            this.description = description;
            this.price = price;
            this.quantity = quantity;
            this.discountRate = discountRate;
            this.totalPrice = totalPrice;
            
        }
    }
 
//******************************************************************************************************************

    // Update inventory file after a purchase Method
    private void updateInventory(String itemId, int purchasedQuantity) {
        try {
            // Read all lines from the inventory file
            BufferedReader reader = new BufferedReader(new FileReader("inventory.csv"));
            StringBuilder fileContent = new StringBuilder();
            String line;
            
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 5 && parts[0].trim().equals(itemId)) {
                    // Update the quantity for this item
                    int currentQuantity = Integer.parseInt(parts[3].trim());
                    int newQuantity = currentQuantity - purchasedQuantity;
                    parts[3] = " " + newQuantity;
                    
                    // Rebuild the line
                    line = String.join(",", parts);
                }
                fileContent.append(line).append("\n");
            }
            reader.close();
            
            // Write the updated content back to the file
            PrintWriter writer = new PrintWriter(new FileWriter("inventory.csv"));
            writer.print(fileContent.toString());
            writer.close();
            
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error updating inventory file: " + e.getMessage(), 
                                         "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

 //******************************************************************************************************************

    // Restore inventory after removing an item from cart Method
    private void restoreInventory(String itemId, int quantity) {
        try {
            // Read all lines from the inventory file
            BufferedReader reader = new BufferedReader(new FileReader("inventory.csv"));
            StringBuilder fileContent = new StringBuilder();
            String line;
            
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 5 && parts[0].trim().equals(itemId)) {
                    // Restore the quantity for this item
                    int currentQuantity = Integer.parseInt(parts[3].trim());
                    int newQuantity = currentQuantity + quantity;
                    parts[3] = " " + newQuantity;
                    
                    // Rebuild the line
                    line = String.join(",", parts);
                }
                fileContent.append(line).append("\n");
            }
            reader.close();
            
            // Write the updated content back to the file
            PrintWriter writer = new PrintWriter(new FileWriter("inventory.csv"));
            writer.print(fileContent.toString());
            writer.close();
            
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error updating inventory file: " + e.getMessage(), 
                                         "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
//******************************************************************************************************************
    // Update method
    private void updateGUI() {
        // Update item number label
        itemNumberLabel.setText("Enter ID for Item #" + currentItemNumber + ":");
        
        // Update quantity label
        quantityLabel.setText("Enter quantity for Item #" + currentItemNumber + ":");
        
        // Update details label
        detailsLabel.setText("Details for Item #" + currentItemNumber + ":");
        
        // Update button texts
        searchButton.setText("Search For Item #" + currentItemNumber);
        addToCartButton.setText("Add Item #" + currentItemNumber + " To Cart");
        
        // Update subtotal
        DecimalFormat df = new DecimalFormat("$#,##0.00");
        subtotalLabel.setText("Current Subtotal for " + shoppingCart.size() + " Item(s): " + df.format(currentSubtotal));
        
        // Update cart display
        if (shoppingCart.isEmpty()) {
            cartArea.setText("Your Shopping Cart Is Currently Empty");
        } else {
            StringBuilder cartText = new StringBuilder("Your Shopping Cart Currently Contains " + 
                                                     shoppingCart.size() + " Item(s)\n\n");
            for (int i = 0; i < shoppingCart.size(); i++) {
                CartItem item = shoppingCart.get(i);
                cartText.append("Item ").append(i + 1)
                       .append(" - SKU: ").append(item.id)
                       .append(", Desc: \"").append(item.description)
                       .append("\", Price Ea. ").append(df.format(item.price))
                       .append(", Qty: ").append(item.quantity)
                       .append(", Total: ").append(df.format(item.totalPrice))
                       .append("\n");
            }
            cartArea.setText(cartText.toString());
        }
        
        // Enable/disable buttons based on state
        deleteLastButton.setEnabled(!shoppingCart.isEmpty());
        checkoutButton.setEnabled(!shoppingCart.isEmpty());
        
        // Disable input fields and search button if cart is full
        boolean cartFull = shoppingCart.size() >= MAX_CART_ITEMS;
        itemIdField.setEnabled(!cartFull);
        quantityField.setEnabled(!cartFull);
        searchButton.setEnabled(!cartFull && !addToCartButton.isEnabled());
        
        // Clear input fields if we're not in the middle of searching
        if (!addToCartButton.isEnabled()) {
            itemIdField.setText("");
            quantityField.setText("");
            detailsArea.setText("");
        }
    }

//******************************************************************************************************************
    
    // Section for logging transaction and generating transaction id for check out pop up
    
    // Generate a unique transaction ID
    private String generateTransactionId() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("ddMMyyyyHHmmss");
        return dateFormat.format(new Date());
    }
    
    
    // Logging the transaction to file 
    private void logTransaction(String transactionId) {
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("MMMM dd, yyyy, hh:mm:ss a z");
            String dateStr = dateFormat.format(new Date());
            
            // Check if file already exists and has content
            File transactionsFile = new File("transactions.csv");
            boolean fileExists = transactionsFile.exists() && transactionsFile.length() > 0;
            
            PrintWriter writer = new PrintWriter(new FileWriter("transactions.csv", true));
            
            if (fileExists) {
                // Add two new lines before the new transaction
                writer.println();
                writer.println();
            }
            
            for (CartItem item : shoppingCart) {
                // Format the discount rate as a whole number percentage
                double discountPercent = item.discountRate * 100;
                
                // Manual formatting to avoid any comma issues that split the '1,000' into different cells in csv
                String formattedPrice = String.format("$%.2f", item.totalPrice);
                
                writer.println(
                    transactionId + "," +
                    item.id + "," +
                    "\"" + item.description + "\"," +
                    item.price + "," +
                    item.quantity + "," +
                    (int)discountPercent + "," +
                    formattedPrice + "," + 
                    "\"" + dateStr + "\""
                );
            }
            
            writer.close();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error writing to transaction log: " + e.getMessage(), 
                                         "Log Error", JOptionPane.ERROR_MESSAGE);
        }
    }

//******************************************************************************************************************
    									// Action Handlers Section //
    // Button action listeners
    private class SearchButtonListener implements ActionListener {
        
        public void actionPerformed(ActionEvent e) {
            String itemId = itemIdField.getText().trim();
            String quantityStr = quantityField.getText().trim();
            
            // Edge case //
            
            // If user does not input anything in Item ID and/or quantity
            if (itemId.isEmpty() || quantityStr.isEmpty()) {
                JOptionPane.showMessageDialog(NileDotCom.this, 
                    "Please enter both item ID and quantity", 
                    "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                currentQuantity = Integer.parseInt(quantityStr);
                if (currentQuantity <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(NileDotCom.this, 
                    "Please enter a valid positive quantity", 
                    "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Search for the item in inventory
            currentItem = findItemInInventory(itemId);
            
            // More Edge Cases //
            
            // If Item not in inventory
            if (currentItem == null) {
                JOptionPane.showMessageDialog(NileDotCom.this, 
                    "Item ID " + itemId + " not in file", 
                    "Nile Dot Com - ERROR", JOptionPane.ERROR_MESSAGE);
                itemIdField.setText("");
                quantityField.setText("");
                return;
            }
            
            // if item is not in stock (true or false)
            if (!currentItem.inStock) {
                JOptionPane.showMessageDialog(NileDotCom.this, 
                    "Sorry... that item is out of stock, please try another item", 
                    "Nile Dot Com - ERROR", JOptionPane.ERROR_MESSAGE);
                itemIdField.setText("");
                quantityField.setText("");
                return;
            }
            
            // if user is asking for quantity that is more than what is in stock
            if (currentQuantity > currentItem.quantity) {
                JOptionPane.showMessageDialog(NileDotCom.this, 
                    "Insufficient stock. Only " + currentItem.quantity + " on hand. Please reduce the quantity.", 
                    "Nile Dot Com - ERROR", JOptionPane.ERROR_MESSAGE);
                quantityField.setText("");
                return;
            }
            
            // Discount calculations //
            // Calculate discount and total
            currentDiscountRate = calculateDiscountRate(currentQuantity);
            currentItemTotal = currentItem.price * currentQuantity * (1 - currentDiscountRate);
            
            // Display item details
            DecimalFormat df = new DecimalFormat("$#,##0.00");
            String details = currentItem.id + " \"" + currentItem.description + "\" " + 
                            df.format(currentItem.price) + " " + currentQuantity + " " + 
                            (int)(currentDiscountRate * 100) + "% " + df.format(currentItemTotal);
            detailsArea.setText(details);
            
            // Enable add to cart button
            addToCartButton.setEnabled(true);
            searchButton.setEnabled(false);
        }
    }
    
    // Adding to cart button handler
    private class AddToCartButtonListener implements ActionListener {
 
        public void actionPerformed(ActionEvent e) {
            if (currentItem != null) {
                // Calculate discount and total - FIXED CALCULATION
                currentDiscountRate = calculateDiscountRate(currentQuantity);
                currentItemTotal = currentItem.price * currentQuantity * (1 - currentDiscountRate);
                
                // Add to cart
                shoppingCart.add(new CartItem(
                    currentItem.id, currentItem.description, currentItem.price, 
                    currentQuantity, currentDiscountRate, currentItemTotal
                ));
                currentSubtotal += currentItemTotal;
                
                // Update inventory file
                updateInventory(currentItem.id, currentQuantity);
                
                // Move to next item if cart isn't full
                if (shoppingCart.size() < MAX_CART_ITEMS) {
                    currentItemNumber++;
                } else {
                    JOptionPane.showMessageDialog(NileDotCom.this, 
                        "Your cart is full. You can checkout or remove items.", 
                        "Cart Full", JOptionPane.INFORMATION_MESSAGE);
                }
                
                // Reset current item
                currentItem = null;
                addToCartButton.setEnabled(false);
                searchButton.setEnabled(shoppingCart.size() < MAX_CART_ITEMS);
                
                updateGUI();
            }
        }
    }
    
    // Delete last from cart button handler
    private class DeleteLastButtonListener implements ActionListener {
        
        public void actionPerformed(ActionEvent e) {
            if (!shoppingCart.isEmpty()) {
                // Get the last item details
                CartItem lastItem = shoppingCart.remove(shoppingCart.size() - 1);
                currentSubtotal -= lastItem.totalPrice;
                
                // Restore the inventory
                restoreInventory(lastItem.id, lastItem.quantity);
                
                // Adjust current item number
                if (currentItemNumber > 1) {
                    currentItemNumber--;
                }
                
                // Re-enabling input fields if cart was full but now has space
                if(shoppingCart.size() < MAX_CART_ITEMS) {
                	itemIdField.setEnabled(true);
                	quantityField.setEnabled(true);
                    searchButton.setEnabled(true);
                }
                
                updateGUI();
            }
        }
    }
    
    // Empty the Cart Button Handler
    private class EmptyCartButtonListener implements ActionListener {
        
        public void actionPerformed(ActionEvent e) {
            if (!shoppingCart.isEmpty()) {
                int result = JOptionPane.showConfirmDialog(NileDotCom.this, 
                    "Are you sure you want to empty your cart and start a new order?", 
                    "Confirm Empty Cart", JOptionPane.YES_NO_OPTION);
                
                if (result == JOptionPane.YES_OPTION) {
                    // Restore all items to inventory
                    for (CartItem item : shoppingCart) {
                        restoreInventory(item.id, item.quantity);
                    }
                    
                    // Reset cart
                    shoppingCart.clear();
                    currentSubtotal = 0.0;
                    currentItemNumber = 1;
                    
                    //Re-enable input fields
                    itemIdField.setEnabled(true);
                    quantityField.setEnabled(true);
                    searchButton.setEnabled(true);
                    
                    updateGUI();
                }
            }
        }
    }
    
    // Check Out Button Handler
    private class CheckoutButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (shoppingCart.isEmpty()) {
                return;
            }
            
            // Calculate tax and total
            double taxAmount = currentSubtotal * TAX_RATE;
            double orderTotal = currentSubtotal + taxAmount;
            
            // Generate transaction ID
            String transactionId = generateTransactionId();
            
            // Create invoice message
            DecimalFormat df = new DecimalFormat("$#,##0.00");
            StringBuilder invoice = new StringBuilder();
            invoice.append("Nile Dot Com - FINAL INVOICE\n\n");
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("MMMM dd, yyyy, hh:mm:ss a z");
            invoice.append("Date: ").append(dateFormat.format(new Date())).append("\n");
            invoice.append("Number of line items: ").append(shoppingCart.size()).append("\n\n");
            
            invoice.append("Item# / ID / Title / Price / Qty / Disc % / Subtotal:\n\n");
            
            for (int i = 0; i < shoppingCart.size(); i++) {
                CartItem item = shoppingCart.get(i);
                invoice.append(i + 1).append(". ")
                      .append(item.id).append(" \"")
                      .append(item.description).append("\" ")
                      .append(df.format(item.price)).append(" ")
                      .append(item.quantity).append(" ")
                      .append((int)(item.discountRate * 100)).append("% ")
                      .append(df.format(item.totalPrice)).append("\n");
            }
            
            invoice.append("\nOrder subtotal: ").append(df.format(currentSubtotal)).append("\n");
            invoice.append("Tax rate: ").append((int)(TAX_RATE * 100)).append("%\n");
            invoice.append("Tax amount: ").append(df.format(taxAmount)).append("\n");
            invoice.append("ORDER TOTAL: ").append(df.format(orderTotal)).append("\n\n");
            invoice.append("Thanks for shopping at Nile Dot Com!");
            
            // Show invoice
            JOptionPane.showMessageDialog(NileDotCom.this, invoice.toString(), 
                                         "Invoice", JOptionPane.INFORMATION_MESSAGE);
            
            // Log transaction
            logTransaction(transactionId);
            
            // Reset for new order
            shoppingCart.clear();
            currentSubtotal = 0.0;
            currentItemNumber = 1;
            
            // Re-enable input fields
            itemIdField.setEnabled(true);
            quantityField.setEnabled(true);
            searchButton.setEnabled(true);
            
            updateGUI();
        }
    }
    
    // Exit Button Handler
    private class ExitButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int result = JOptionPane.showConfirmDialog(NileDotCom.this, 
                "Are you sure you want to exit?", 
                "Confirm Exit", JOptionPane.YES_NO_OPTION);
            
            if (result == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        }
    }
}