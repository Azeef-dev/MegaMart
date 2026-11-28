package services;

import models.Product;
import java.util.ArrayList;
import java.util.List;

public class DataStore {
    public static List<Product> products = new ArrayList<>();
    public static double totalRevenue = 0.0;
    public static int totalInvoices = 0;
    public static int invoiceCounter = 10045;

    static {
        products.add(new Product("P101", "Royal Basmati Rice (5kg)", "Grocery", 1850.0, 45));
        products.add(new Product("P102", "Sufi Sunflower Oil (1L)", "Grocery", 540.0, 80));
        products.add(new Product("P103", "Nestle Milk Pack (1L)", "Dairy", 290.0, 120));
        products.add(new Product("P104", "Sensodyne Toothpaste", "Personal Care", 420.0, 35));
        products.add(new Product("P105", "Lipton Yellow Label (900g)", "Beverages", 1450.0, 28));
        products.add(new Product("P106", "Dawn Bread Large", "Bakery", 210.0, 60));
        products.add(new Product("P107", "Nescafe Classic Coffee", "Beverages", 890.0, 25));
        products.add(new Product("P108", "Ariel Washing Powder (2kg)", "Household", 1120.0, 50));
    }

    public static Product findById(String id) {
        for (Product p : products) {
            if (p.getId().equalsIgnoreCase(id.trim()))
                return p;
        }
        return null;
    }
}