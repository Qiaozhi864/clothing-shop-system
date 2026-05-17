package com.clothing.controller;

import com.clothing.common.Result;
import com.clothing.entity.Product;
import com.clothing.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/product")
@CrossOrigin
public class ProductController {

    @Autowired
    private ProductService productService;

    // 分页查询商品（categoryId=0时查所有）
    @GetMapping("/page")
    public Result<Page<Product>> findPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(defaultValue = "0") Long categoryId
    ) {
        Page<Product> page = productService.findPage(pageNum - 1, pageSize, categoryId); // JPA页码从0开始
        return Result.success(page);
    }

    // 根据ID查询商品
    @GetMapping("/{id}")
    public Result<Product> findById(@PathVariable Long id) {
        return Result.success(productService.findById(id));
    }

    // 管理员添加商品
    @PostMapping
    public Result add(@RequestBody Product product) {
        productService.add(product);
        return Result.success("添加成功");
    }

    // 管理员修改商品
    @PutMapping
    public Result update(@RequestBody Product product) {
        productService.update(product);
        return Result.success("修改成功");
    }

    // 管理员删除商品
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        productService.delete(id);
        return Result.success("删除成功");
    }
    @GetMapping("/filter")
    public Page<Product> filter(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return productService.filterProducts(categoryId, keyword, page, size);
    }
}