package com.project.product;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getAll() {
        return productRepository.findAll();
    }

    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Product not found with ID: " + id));
    }

    public Product create(Product product) {

        if (product.getId() != null) {
            throw new IllegalArgumentException("A new product must not have an ID, but received ID: " + product.getId());
        }

        return productRepository.save(product);
    }

    public Product update(Long id, Product data) {

        Product existingProduct = findById(id);

        existingProduct.setName(data.getName());
        existingProduct.setDescription(data.getDescription());
        existingProduct.setPrice(data.getPrice());
        existingProduct.setStock(data.getStock());

        return productRepository.save(existingProduct);
    }

    public void delete(Long productId) {

        boolean productExists = productRepository.existsById(productId);

        if (!productExists) {
            throw new NoSuchElementException("Product not found with ID: " + productId);
        }

        productRepository.deleteById(productId);
    }

}
