package com.shop.catalog.infrastructure;

import com.shop.catalog.application.CatalogQueryPort;
import com.shop.catalog.application.ProductQuery;
import com.shop.catalog.domain.Product;
import com.shop.catalog.domain.ProductVariant;
import com.shop.shared.domain.CategoryId;
import com.shop.shared.domain.Money;
import com.shop.shared.domain.ProductId;
import com.shop.shared.domain.Sku;
import java.util.Comparator;
import java.util.Currency;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional(readOnly = true)
public class JpaCatalogAdapter implements CatalogQueryPort {
    private final ProductRepository repository;

    public JpaCatalogAdapter(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Product> search(ProductQuery query) {
        List<Product> products = repository.findAll().stream()
                .map(entity -> new Product(
                        new ProductId(entity.getId()),
                        entity.getName(),
                        new CategoryId(entity.getCategoryId()),
                        entity.getVariants().stream()
                                .map(variant -> new ProductVariant(
                                        Sku.of(variant.getSku()),
                                        variant.getName(),
                                        Money.of(variant.getPrice(), Currency.getInstance(variant.getCurrency())),
                                        variant.getStockCount()
                                ))
                                .toList()
                ))
                .filter(product -> query.keyword().isEmpty()
                        || product.getName().toLowerCase().contains(query.keyword().toLowerCase())
                        || product.getVariants().stream().anyMatch(variant ->
                                variant.getSku().value().toLowerCase().contains(query.keyword().toLowerCase())))
                .filter(product -> query.minPrice() == null
                        || product.getVariants().stream().anyMatch(variant ->
                                variant.getPrice().amount().intValue() >= query.minPrice()))
                .filter(product -> query.maxPrice() == null
                        || product.getVariants().stream().anyMatch(variant ->
                                variant.getPrice().amount().intValue() <= query.maxPrice()))
                .sorted(Comparator.comparing(Product::getName))
                .toList();

        int from = Math.min(query.page() * query.size(), products.size());
        int to = Math.min(from + query.size(), products.size());
        return products.subList(from, to);
    }
}
