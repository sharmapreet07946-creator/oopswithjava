import java.sql.*;
import java.util.Scanner;

public class InventoryManagement {

    static final String URL = "jdbc:mysql://localhost:3306/retail_db";
    static final String USER = "root";
    static final String PASSWORD = "MySQL@123";

    static Connection con;
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        try {
            con = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Database Connected Successfully!");

            int choice;

            do {
                System.out.println("\n===== INVENTORY MANAGEMENT SYSTEM =====");
                System.out.println("1. Insert Product Records");
                System.out.println("2. Retrieve Products by Category");
                System.out.println("3. Update Product Stock");
                System.out.println("4. Search and Modify Product Price");
                System.out.println("5. Display Total Inventory Value");
                System.out.println("6. Delete Product");
                System.out.println("7. Exit");
                System.out.print("Enter your choice: ");

                choice = sc.nextInt();

                switch (choice) {

                    case 1:
                        insertProducts();
                        break;

                    case 2:
                        retrieveProducts();
                        break;

                    case 3:
                        updateStock();
                        break;

                    case 4:
                        modifyPrice();
                        break;

                    case 5:
                        totalInventoryValue();
                        break;

                    case 6:
                        deleteProduct();
                        break;

                    case 7:
                        System.out.println("Program exited.");
                        break;

                    default:
                        System.out.println("Invalid choice!");
                }

            } while (choice != 7);

            con.close();

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // (a) Insert Product Records
    static void insertProducts() {

        String sql = "INSERT INTO Product VALUES (?, ?, ?, ?, ?)";

        try {
            PreparedStatement ps = con.prepareStatement(sql);

            for (int i = 1; i <= 3; i++) {

                System.out.println("\nEnter details for Product " + i);

                System.out.print("Product ID: ");
                int id = sc.nextInt();
                sc.nextLine();

                System.out.print("Product Name: ");
                String name = sc.nextLine();

                System.out.print("Category: ");
                String category = sc.nextLine();

                System.out.print("Quantity: ");
                int quantity = sc.nextInt();

                System.out.print("Price: ");
                double price = sc.nextDouble();

                ps.setInt(1, id);
                ps.setString(2, name);
                ps.setString(3, category);
                ps.setInt(4, quantity);
                ps.setDouble(5, price);

                try {
                    ps.executeUpdate();
                    System.out.println("Product inserted successfully.");
                } catch (SQLIntegrityConstraintViolationException e) {
                    System.out.println("Duplicate Product ID. Record not inserted.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // (b) Conditional Retrieval and Sorting
    static void retrieveProducts() {

        String sql = "SELECT * FROM Product " +
                     "WHERE category = ? AND quantity < 20 " +
                     "ORDER BY price DESC";

        try {
            System.out.print("Enter category: ");
            sc.nextLine();
            String category = sc.nextLine();

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, category);

            ResultSet rs = ps.executeQuery();

            boolean found = false;

            while (rs.next()) {

                found = true;

                System.out.println("\nProduct ID: " + rs.getInt("product_id"));
                System.out.println("Name: " + rs.getString("product_name"));
                System.out.println("Category: " + rs.getString("category"));
                System.out.println("Quantity: " + rs.getInt("quantity"));
                System.out.println("Price: " + rs.getDouble("price"));
            }

            if (!found) {
                System.out.println("No matching products found.");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // (c) Update Product Stock
    static void updateStock() {

        String sql = "UPDATE Product " +
                     "SET quantity = quantity + ? " +
                     "WHERE product_id = ?";

        try {
            System.out.print("Enter Product ID: ");
            int id = sc.nextInt();

            System.out.print("Enter quantity to add: ");
            int quantity = sc.nextInt();

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, quantity);
            ps.setInt(2, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Stock updated successfully.");
            } else {
                System.out.println("Product does not exist.");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // (d) Search and Modify Product Details
    static void modifyPrice() {

        try {
            System.out.print("Enter Product ID: ");
            int id = sc.nextInt();

            System.out.print("Enter new price: ");
            double newPrice = sc.nextDouble();

            if (newPrice <= 0) {
                System.out.println("Price must be greater than zero.");
                return;
            }

            String selectSQL = "SELECT * FROM Product WHERE product_id = ?";
            PreparedStatement ps1 = con.prepareStatement(selectSQL);

            ps1.setInt(1, id);

            ResultSet rs = ps1.executeQuery();

            if (rs.next()) {

                String updateSQL =
                    "UPDATE Product SET price = ? WHERE product_id = ?";

                PreparedStatement ps2 = con.prepareStatement(updateSQL);

                ps2.setDouble(1, newPrice);
                ps2.setInt(2, id);

                ps2.executeUpdate();

                System.out.println("\nProduct updated successfully.");
                System.out.println("Product ID: " + id);
                System.out.println("Name: " + rs.getString("product_name"));
                System.out.println("Category: " + rs.getString("category"));
                System.out.println("Quantity: " + rs.getInt("quantity"));
                System.out.println("New Price: " + newPrice);

            } else {
                System.out.println("Product does not exist.");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // (e) Aggregate Query
    static void totalInventoryValue() {

        String sql = "SELECT SUM(quantity * price) AS total_value FROM Product";

        try {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            if (rs.next()) {
                System.out.println(
                    "Total Inventory Value: " +
                    rs.getDouble("total_value")
                );
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // (e) Conditional Deletion
    static void deleteProduct() {

        try {
            System.out.print("Enter Product ID to delete: ");
            int id = sc.nextInt();

            String selectSQL =
                "SELECT quantity FROM Product WHERE product_id = ?";

            PreparedStatement ps1 = con.prepareStatement(selectSQL);
            ps1.setInt(1, id);

            ResultSet rs = ps1.executeQuery();

            if (rs.next()) {

                int quantity = rs.getInt("quantity");

                if (quantity == 0) {

                    String deleteSQL =
                        "DELETE FROM Product WHERE product_id = ?";

                    PreparedStatement ps2 =
                        con.prepareStatement(deleteSQL);

                    ps2.setInt(1, id);
                    ps2.executeUpdate();

                    System.out.println("Product deleted successfully.");

                } else {
                    System.out.println(
                        "Product cannot be deleted because quantity is not zero."
                    );
                }

            } else {
                System.out.println("Product does not exist.");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}