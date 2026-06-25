package com.refurb.ecommerce.product.service;

import com.refurb.ecommerce.product.domain.Product;
import com.refurb.ecommerce.product.dto.ProductDtos.UpsertProductRequest;
import com.refurb.ecommerce.product.repository.ProductRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class ProductService {
    private final ProductRepository products;

    public ProductService(ProductRepository products) {
        this.products = products;
    }

    public List<Product> list(String q) {
        if (q == null || q.isBlank()) {
            return products.findAll();
        }
        return products.findByTitleContainingIgnoreCaseOrBrandContainingIgnoreCaseOrModelContainingIgnoreCase(q, q, q);
    }

    public Product get(String id) {
        return products.findById(id).orElseThrow(() -> new IllegalArgumentException("product not found"));
    }

    public Product create(UpsertProductRequest request) {
        Product product = new Product();
        copy(request, product);
        product.setSlug(slug(request.brand() + "-" + request.model()));
        return products.save(product);
    }

    public Product update(String id, UpsertProductRequest request) {
        Product product = get(id);
        copy(request, product);
        product.touch();
        return products.save(product);
    }

    public void delete(String id) {
        products.deleteById(id);
    }

    private void copy(UpsertProductRequest request, Product product) {
        product.setBrand(request.brand());
        product.setModel(request.model());
        product.setTitle(request.title());
        product.setDescription(request.description());
        product.setConditionGrade(request.conditionGrade());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        product.setWarrantyMonths(request.warrantyMonths());
        product.setSpecs(request.specs());
    }

    private String slug(String input) {
        return input.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }
}

