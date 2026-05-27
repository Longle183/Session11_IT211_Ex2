package btvn.ex2;

import btvn.ex2.ProductService.Product;
import btvn.ex2.ProductService.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product("P01", 10);
    }

    // 1. Happy Path - thêm tồn kho
    @Test
    void updateStock_shouldIncreaseStockSuccessfully() {

        when(productRepository.findById("P01"))
                .thenReturn(Optional.of(product));

        int result = productService.updateStock("P01", 5);

        assertThat(result).isEqualTo(15);
        assertThat(product.getStockQuantity()).isEqualTo(15);

        verify(productRepository).save(product);
    }

    // 2. Happy Path - trừ tồn kho hợp lệ
    @Test
    void updateStock_shouldDecreaseStockSuccessfully() {

        when(productRepository.findById("P01"))
                .thenReturn(Optional.of(product));

        int result = productService.updateStock("P01", -3);

        assertThat(result).isEqualTo(7);
        assertThat(product.getStockQuantity()).isEqualTo(7);

        verify(productRepository).save(product);
    }

    // 3. Unhappy Path - trừ quá số lượng tồn kho
    @Test
    void updateStock_shouldThrowExceptionWhenStockBecomesNegative() {

        when(productRepository.findById("P01"))
                .thenReturn(Optional.of(product));

        assertThatThrownBy(() ->
                productService.updateStock("P01", -20)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("negative");

        verify(productRepository, never()).save(any());
    }

    // 4. Unhappy Path - sản phẩm không tồn tại
    @Test
    void updateStock_shouldThrowExceptionWhenProductNotFound() {

        when(productRepository.findById("P99"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                productService.updateStock("P99", 5)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Product not found");

        verify(productRepository, never()).save(any());
    }

    // 5. Kiểm tra save được gọi đúng
    @Test
    void updateStock_shouldCallSaveAfterUpdatingStock() {

        when(productRepository.findById("P01"))
                .thenReturn(Optional.of(product));

        productService.updateStock("P01", 2);

        verify(productRepository, times(1))
                .save(product);
    }
}