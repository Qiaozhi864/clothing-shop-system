package com.clothing.service.impl;

import com.clothing.entity.Product;
import com.clothing.repository.ProductRepository;
import com.clothing.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Override
    public Page<Product> findPage(int pageNum, int pageSize, Long categoryId) {
        Pageable pageable = PageRequest.of(pageNum, pageSize);
        if (categoryId == 0) {
            return productRepository.findAll(pageable);
        } else {
            return productRepository.findByCategoryId(categoryId, pageable); // 按分类查
        }
    }

    @Override
    public Product findById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    @Override
    public void add(Product product) {
        // 库存校验：非空、非负（关键！防止库存为null或负数）
        if (product.getStock() == null || product.getStock() < 0) {
            throw new RuntimeException("库存数量不能为空且不能为负数");
        }
        // 你原有的创建时间设置（保留不动）
        product.setCreateTime(LocalDateTime.now());
        productRepository.save(product);
    }


    @Override
    public void update(Product product) {
        // 库存校验：和新增逻辑一致
        if (product.getStock() == null || product.getStock() < 0) {
            throw new RuntimeException("库存数量不能为空且不能为负数");
        }
        productRepository.save(product);
    }

    @Override
    public void delete(Long id) {
        productRepository.deleteById(id);
    }
    @Override
    public Page<Product> filterProducts(Long categoryId, String keyword, int page, int size) {
        Pageable pageable = Pageable.ofSize(size).withPage(page);

        if (categoryId != null && keyword != null && !keyword.isEmpty()) {
            return productRepository.findByCategoryIdAndNameContaining(categoryId, keyword, pageable);
        } else if (categoryId != null) {
            return productRepository.findByCategoryId(categoryId, pageable);
        } else if (keyword != null && !keyword.isEmpty()) {
            return productRepository.findByNameContaining(keyword, pageable);
        } else {
            return productRepository.findAll(pageable);
        }
    }
}
