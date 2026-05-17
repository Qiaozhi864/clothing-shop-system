package com.clothing.service;

import com.clothing.entity.Product;
import org.springframework.data.domain.Page;

public interface ProductService {
    Page<Product> findPage(int pageNum, int pageSize, Long categoryId);
    Product findById(Long id);
    void add(Product product);
    void update(Product product);
    void delete(Long id);
    Page<Product> filterProducts(Long categoryId, String keyword, int page, int size);

}