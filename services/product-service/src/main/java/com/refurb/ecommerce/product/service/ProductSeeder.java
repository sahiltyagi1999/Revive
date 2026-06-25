package com.refurb.ecommerce.product.service;

import com.refurb.ecommerce.product.domain.ConditionGrade;
import com.refurb.ecommerce.product.domain.Product;
import com.refurb.ecommerce.product.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ProductSeeder implements CommandLineRunner {
    private final ProductRepository products;

    public ProductSeeder(ProductRepository products) {
        this.products = products;
    }

    @Override
    public void run(String... args) {
        if (products.count() > 0) {
            return;
        }
        products.saveAll(List.of(
                laptop("lenovo-thinkpad-t480", "Lenovo", "ThinkPad T480", "Lenovo ThinkPad T480 Refurbished",
                        ConditionGrade.VERY_GOOD, "28999.00", 8, Map.of("cpu", "Intel i5 8th Gen", "ram", "16GB", "storage", "512GB SSD", "display", "14 inch FHD")),
                laptop("dell-latitude-7490", "Dell", "Latitude 7490", "Dell Latitude 7490 Refurbished",
                        ConditionGrade.EXCELLENT, "31999.00", 5, Map.of("cpu", "Intel i7 8th Gen", "ram", "16GB", "storage", "512GB SSD", "display", "14 inch FHD")),
                laptop("hp-elitebook-840-g5", "HP", "EliteBook 840 G5", "HP EliteBook 840 G5 Refurbished",
                        ConditionGrade.GOOD, "25999.00", 12, Map.of("cpu", "Intel i5 8th Gen", "ram", "8GB", "storage", "256GB SSD", "display", "14 inch FHD"))));
    }

    private Product laptop(String slug, String brand, String model, String title, ConditionGrade grade,
                           String price, int stock, Map<String, String> specs) {
        Product product = new Product();
        product.setSlug(slug);
        product.setBrand(brand);
        product.setModel(model);
        product.setTitle(title);
        product.setDescription("Business-grade refurbished laptop tested, cleaned, and covered by store warranty.");
        product.setConditionGrade(grade);
        product.setPrice(new BigDecimal(price));
        product.setStockQuantity(stock);
        product.setWarrantyMonths(6);
        product.setSpecs(specs);
        return product;
    }
}

