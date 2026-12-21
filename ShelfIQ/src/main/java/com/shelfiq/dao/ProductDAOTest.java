
package com.shelfiq.dao;

import com.shelfiq.model.Product;
import java.sql.SQLException;
import java.util.List;

public class ProductDAOTest {

    public static void main(String[] args) {

        ProductDAO productDAO = new ProductDAO();

        try {

            List<Product> products = productDAO.getAllProducts();

            System.out.println("=================================");
            System.out.println("       SHELFIQ PRODUCT LIST");
            System.out.println("=================================");

            if (products.isEmpty()) {

                System.out.println("No products found.");

            } else {

                for (Product product : products) {

                    System.out.println(
                        "Product ID: " + product.getProductId()
                    );

                    System.out.println(
                        "SKU: " + product.getSku()
                    );

                    System.out.println(
                        "Product Name: " + product.getProductName()
                    );

                    System.out.println(
                        "Price: " + product.getOriginalPrice()
                    );

                    System.out.println(
                        "Average Daily Sales: " +
                        product.getAverageDailySales()
                    );

                    System.out.println(
                        "Safety Stock: " + product.getSafetyStock()
                    );

                    System.out.println(
                        "Reorder Point: " + product.getReorderPoint()
                    );

                    System.out.println("---------------------------------");
                }
            }

            System.out.println("Total Products: " + products.size());

        } catch (SQLException e) {

            System.out.println("Error retrieving products!");
            e.printStackTrace();

        }
    }
}
