package com.project.product;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ProductDataLoader implements CommandLineRunner {

    private final ProductRepository productRepository;

    public ProductDataLoader(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
   
        Product p1 = new Product("PS5", "Videogame", new BigDecimal("4000.00"), 15);
        Product p2 = new Product("iPhone", "Celular", new BigDecimal("6000.00"), 15);
        Product p3 = new Product("BMW", "Car", new BigDecimal("400000.00"), 15);
        
        List<Product> prods = List.of(p1,p2,p3);
        productRepository.saveAll(prods);
      
        List<Product> products = productRepository.findAll();

        for (Product p : products){
            System.out.println(p);
        }      

    }
}
