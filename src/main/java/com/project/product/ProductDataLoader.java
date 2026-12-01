package com.project.product;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ProductDataLoader implements CommandLineRunner {

    private final ProductService productService;

    public ProductDataLoader(ProductService productService) {
        this.productService = productService;
    }

    @Override
    public void run(String... args) {
   
        Product p1 = new Product("PS5", "Videogame", new BigDecimal("4000.00"), 15);
        Product p2 = new Product("iPhone", "Celular", new BigDecimal("6000.00"), 15);
        Product p3 = new Product("BMW", "Car", new BigDecimal("400000.00"), 15);
        
        
        productService.create(p1);
        productService.create(p2);

      
        Product savedCar = productService.create(p3);
   
      
        List<Product> products = productService.getAll();

        for (Product p : products){
            System.out.println(p);
        }
            // ---------- TESTE DO UPDATE ----------

        Product newData = new Product("AUDI", "Car", new BigDecimal("350000.00"), 10);

 
        Product updatedCar = productService.update(savedCar.getId(), newData);


        System.out.println("Antes do update:  id=" + savedCar.getId());
        System.out.println("Depois do update: " + updatedCar);

       
        productService.getAll().forEach(System.out::println);
    }
}
