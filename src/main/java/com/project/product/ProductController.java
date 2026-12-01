package com.project.product;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;



@RestController 
@RequestMapping("/products")
public class ProductController {    

     private final ProductService productService;

     public ProductController(ProductService productService) {
        this.productService = productService;
    }


    @GetMapping 
    public List<Product> getAll(){
       return productService.getAll();
    }

   
    @GetMapping("/{id}")
    public Product findById(@PathVariable  Long id){
        return productService.findById(id);
    }

    @PostMapping
    public Product create(@RequestBody Product product) {        
        return productService.create(product);        
        
    }
    
    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @RequestBody Product product) {
        return productService.update(id, product);  
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id){
        productService.delete(id);
    }

}
