package com.warehouse.view;

import com.warehouse.model.Order;
import com.warehouse.model.Part;
import com.warehouse.service.WarehouseService;

import java.util.List;
import java.util.Scanner;

public class ConsoleView {
    private WarehouseService service;
    private Scanner scanner;

    public ConsoleView() {
        this.service = new WarehouseService();
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        while (true) {
            printMainMenu();
            int choice = getIntInput();

            switch (choice) {
                case 1:
                    manageParts();
                    break;
                case 2:
                    manageOrders();
                    break;
                case 3:
                    createOrderTransaction();
                    break;
                case 4:
                    searchParts();
                    break;
                case 5:
                    filterOrdersByStatus();
                    break;
                case 0:
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }

    private void printMainMenu() {
        System.out.println("\n=== Warehouse Management System ===");
        System.out.println("1. Manage Parts");
        System.out.println("2. View Orders");
        System.out.println("3. Create Order (with transaction)");
        System.out.println("4. Search Parts by Name");
        System.out.println("5. Filter Orders by Status");
        System.out.println("0. Exit");
        System.out.print("Choose option: ");
    }

    private void manageParts() {
        while (true) {
            System.out.println("\n--- Parts Management ---");
            System.out.println("1. Add Part");
            System.out.println("2. View All Parts");
            System.out.println("3. Update Part");
            System.out.println("4. Delete Part");
            System.out.println("0. Back");
            System.out.print("Choose: ");

            int choice = getIntInput();
            switch (choice) {
                case 1:
                    addPart();
                    break;
                case 2:
                    viewAllParts();
                    break;
                case 3:
                    updatePart();
                    break;
                case 4:
                    deletePart();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }

    private void manageOrders() {
        while (true) {
            System.out.println("\n--- Orders Management ---");
            System.out.println("1. View All Orders");
            System.out.println("2. Update Order Status");
            System.out.println("0. Back");
            System.out.print("Choose: ");

            int choice = getIntInput();
            switch (choice) {
                case 1:
                    viewAllOrders();
                    break;
                case 2:
                    updateOrderStatus();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }

    private void addPart() {
        System.out.print("Part name: ");
        String name = scanner.nextLine();
        System.out.print("Quantity: ");
        int quantity = getIntInput();
        System.out.print("Price: ");
        double price = getDoubleInput();

        Part part = new Part(name, quantity, price);
        service.getPartDAO().addPart(part);
        System.out.println("Part added successfully!");
    }

    private void viewAllParts() {
        List<Part> parts = service.getPartDAO().getAllParts();
        if (parts.isEmpty()) {
            System.out.println("No parts found.");
        } else {
            System.out.println("\n=== Parts List ===");
            for (Part part : parts) {
                System.out.println(part);
            }
        }
    }

    private void updatePart() {
        viewAllParts();
        System.out.print("Enter part ID to update: ");
        int id = getIntInput();

        Part part = service.getPartDAO().getPart(id);
        if (part == null) {
            System.out.println("Part not found!");
            return;
        }

        System.out.print("New name (" + part.getName() + "): ");
        String name = scanner.nextLine();
        if (!name.isEmpty()) part.setName(name);

        System.out.print("New quantity (" + part.getQuantity() + "): ");
        String qtyStr = scanner.nextLine();
        if (!qtyStr.isEmpty()) part.setQuantity(Integer.parseInt(qtyStr));

        System.out.print("New price (" + part.getPrice() + "): ");
        String priceStr = scanner.nextLine();
        if (!priceStr.isEmpty()) part.setPrice(Double.parseDouble(priceStr));

        service.getPartDAO().updatePart(part);
        System.out.println("Part updated!");
    }

    private void deletePart() {
        viewAllParts();
        System.out.print("Enter part ID to delete: ");
        int id = getIntInput();
        service.getPartDAO().deletePart(id);
        System.out.println("Part deleted!");
    }

    private void viewAllOrders() {
        List<Order> orders = service.getOrderDAO().getAllOrders();
        if (orders.isEmpty()) {
            System.out.println("No orders found.");
        } else {
            System.out.println("\n=== Orders List ===");
            for (Order order : orders) {
                System.out.println(order);
            }
        }
    }

    private void updateOrderStatus() {
        viewAllOrders();
        System.out.print("Enter order ID: ");
        int id = getIntInput();
        System.out.print("New status (PENDING/COMPLETED/CANCELLED): ");
        String status = scanner.nextLine().toUpperCase();
        service.getOrderDAO().updateOrderStatus(id, status);
        System.out.println("Order status updated!");
    }

    private void createOrderTransaction() {
        viewAllParts();
        System.out.print("Enter part ID: ");
        int partId = getIntInput();
        System.out.print("Customer name: ");
        String customer = scanner.nextLine();
        System.out.print("Quantity: ");
        int quantity = getIntInput();

        boolean success = service.createOrderWithTransaction(partId, customer, quantity);
        if (success) {
            System.out.println("Order created successfully!");
        } else {
            System.out.println("Failed to create order. Check quantity availability.");
        }
    }

    private void searchParts() {
        System.out.print("Enter part name to search: ");
        String name = scanner.nextLine();
        List<Part> parts = service.searchParts(name);
        if (parts.isEmpty()) {
            System.out.println("No parts found.");
        } else {
            System.out.println("\n=== Search Results ===");
            for (Part part : parts) {
                System.out.println(part);
            }
        }
    }

    private void filterOrdersByStatus() {
        System.out.print("Enter status (PENDING/COMPLETED/CANCELLED): ");
        String status = scanner.nextLine().toUpperCase();
        List<Order> orders = service.filterOrdersByStatus(status);
        if (orders.isEmpty()) {
            System.out.println("No orders with status: " + status);
        } else {
            System.out.println("\n=== Orders with status: " + status + " ===");
            for (Order order : orders) {
                System.out.println(order);
            }
        }
    }

    private int getIntInput() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Invalid number, try again: ");
            }
        }
    }

    private double getDoubleInput() {
        while (true) {
            try {
                return Double.parseDouble(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Invalid number, try again: ");
            }
        }
    }
}