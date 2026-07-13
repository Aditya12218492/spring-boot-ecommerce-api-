package com.example.ecommerce.service;

import com.example.ecommerce.dto.request.ProductRequest;
import com.example.ecommerce.dto.response.ProductResponse;
import com.example.ecommerce.entity.Category;
import com.example.ecommerce.entity.Product;
import com.example.ecommerce.exception.DuplicateResourceException;
import com.example.ecommerce.exception.ResourceNotFoundException;
import com.example.ecommerce.repository.CategoryRepository;
import com.example.ecommerce.repository.ProductRepository;
import com.example.ecommerce.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Category category;
    private ProductRequest request;

    @BeforeEach
    void setUp() {
        category = Category.builder().id(1L).name("Electronics").build();

        request = new ProductRequest();
        request.setName("Wireless Mouse");
        request.setDescription("Ergonomic wireless mouse");
        request.setPrice(new BigDecimal("29.99"));
        request.setStockQuantity(100);
        request.setSku("MOUSE-001");
        request.setCategoryId(1L);
    }

    @Test
    void create_shouldSaveProduct_whenSkuIsUnique() {
        when(productRepository.existsBySku("MOUSE-001")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product p = invocation.getArgument(0);
            p.setId(10L);
            return p;
        });

        ProductResponse response = productService.create(request);

        assertThat(response.getId()).isEqualTo(10L);
        assertThat(response.getName()).isEqualTo("Wireless Mouse");
        assertThat(response.getCategoryName()).isEqualTo("Electronics");
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void create_shouldThrowDuplicateResourceException_whenSkuAlreadyExists() {
        when(productRepository.existsBySku("MOUSE-001")).thenReturn(true);

        assertThatThrownBy(() -> productService.create(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("MOUSE-001");

        verify(productRepository, never()).save(any());
    }

    @Test
    void create_shouldThrowResourceNotFoundException_whenCategoryMissing() {
        when(productRepository.existsBySku("MOUSE-001")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.create(request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getById_shouldReturnProduct_whenExists() {
        Product product = Product.builder()
                .id(5L).name("Keyboard").price(new BigDecimal("49.99"))
                .stockQuantity(20).sku("KB-001").category(category)
                .build();
        when(productRepository.findById(5L)).thenReturn(Optional.of(product));

        ProductResponse response = productService.getById(5L);

        assertThat(response.getId()).isEqualTo(5L);
        assertThat(response.getSku()).isEqualTo("KB-001");
    }

    @Test
    void getById_shouldThrow_whenProductDoesNotExist() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }
}
