package com.shop.catalog.infrastructure;

import com.shop.catalog.application.CatalogQueryPort;
import com.shop.catalog.application.ProductQuery;
import com.shop.catalog.domain.Product;
import com.shop.catalog.domain.ProductVariant;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/catalog")
public class CatalogController {
    private final CatalogQueryPort catalogQueryPort;

    public CatalogController(CatalogQueryPort catalogQueryPort) {
        this.catalogQueryPort = catalogQueryPort;
    }

    @GetMapping("/products")
    public List<CatalogProductDto> search(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "") String category,
            @RequestParam(required = false) Integer minPrice,
            @RequestParam(required = false) Integer maxPrice,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        ProductQuery query = new ProductQuery(keyword, category, minPrice, maxPrice, sort, page, size);
        return catalogQueryPort.search(query).stream()
                .map(this::toDto)
                .toList();
    }

    private CatalogProductDto toDto(Product product) {
        List<CatalogVariantDto> variants = product.getVariants().stream()
                .map(this::toDto)
                .toList();
        return new CatalogProductDto(
                product.getId().value(),
                product.getName(),
                product.getCategoryId().value(),
                variants
        );
    }

    private CatalogVariantDto toDto(ProductVariant variant) {
        return new CatalogVariantDto(
                variant.getSku().value(),
                variant.getName(),
                variant.getPrice().amount(),
                variant.getPrice().currency().getCurrencyCode(),
                variant.getStockCount()
        );
    }
}
