package com.example.ecommerce.service;

import com.example.ecommerce.dto.request.ProductRequest;
import com.example.ecommerce.dto.response.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {
    ProductResponse create(ProductRequest request);
    ProductResponse getById(Long id);
    Page<ProductResponse> getAll(Pageable pageable);
    Page<ProductResponse> searchByName(String name, Pageable pageable);
    Page<ProductResponse> getByCategory(Long categoryId, Pageable pageable);
    ProductResponse update(Long id, ProductRequest request);
    void delete(Long id);
}
