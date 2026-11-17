package com.shop.catalog.application;

import com.shop.catalog.domain.Product;
import java.util.List;

public interface CatalogQueryPort {
    List<Product> search(ProductQuery query);
}
