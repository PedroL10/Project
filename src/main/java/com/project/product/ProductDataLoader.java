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

        // Guardamos o RETORNO do create: é o produto salvo, com o id gerado pelo banco.
        // Vamos precisar desse id para dizer ao update QUAL produto alterar.
        Product savedCar = productService.create(p3);
   
      
        List<Product> products = productService.getAll();

        for (Product p : products){
            System.out.println(p);
        }      

        // ---------- TESTE DO UPDATE ----------

        // 1) Os NOVOS dados. Este objeto é só um "envelope": tem id null
        //    e nunca é salvo diretamente (o service copia os campos dele).
        Product newData = new Product("AUDI", "Car", new BigDecimal("350000.00"), 10);

        // 2) Chama o update dizendo QUAL produto alterar (o id do carro salvo)
        //    e QUAIS os novos valores. O retorno é o produto já atualizado.
        Product updatedCar = productService.update(savedCar.getId(), newData);

        // 3) Conferência: o id deve ser o MESMO de antes; nome, preço e estoque, os novos.
        System.out.println("Antes do update:  id=" + savedCar.getId());
        System.out.println("Depois do update: " + updatedCar);

        // 4) Lista de novo: devem continuar existindo 3 produtos (o update não cria um novo).
        productService.getAll().forEach(System.out::println);
    }
}
