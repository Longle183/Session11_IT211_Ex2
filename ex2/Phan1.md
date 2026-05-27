# PHÂN TÍCH LOGIC - KIỂM THỬ NGHIỆP VỤ QUẢN LÝ TỒN KHO

## 1. Nguyên nhân khiến tồn kho không chính xác

Phương thức `updateStock()` hiện tại có nhiều lỗi logic khiến dữ liệu tồn kho bị sai lệch.

Các nguyên nhân chính:

- Không lưu dữ liệu sau khi cập nhật tồn kho.
- Xử lý exception chưa đúng với lỗi nghiệp vụ.
- Không đảm bảo đồng nhất giữa nghiệp vụ và thao tác database.

---

# 2. Các lỗi logic trong phương thức updateStock()

## Lỗi 1: Không gọi save() để cập nhật database

Đoạn code hiện tại:

```java
product.setStockQuantity(newStock);

// productRepository.save(product);
```

### Vấn đề

Sau khi thay đổi số lượng tồn kho, hệ thống không gọi:

```java
productRepository.save(product);
```

Điều này khiến:

- Dữ liệu chỉ thay đổi trong object tạm thời.
- Database không được cập nhật.
- Tồn kho thực tế và tồn kho hiển thị bị lệch nhau.

### Hậu quả

- Có thể gây overselling.
- Hệ thống hiển thị sai số lượng sản phẩm.
- Dữ liệu kho không đồng bộ.

---

## Lỗi 2: Sử dụng sai loại Exception cho lỗi nghiệp vụ

Đoạn code hiện tại:

```java
if (newStock < 0) {
    throw new IllegalStateException("Resulting stock would be negative");
}
```

### Vấn đề

Tồn kho âm là lỗi dữ liệu đầu vào/nghiệp vụ, không phải lỗi trạng thái hệ thống.

Do đó nên dùng:

```java
IllegalArgumentException
```

thay vì:

```java
IllegalStateException
```

### Hậu quả

- Gây khó khăn cho việc xử lý lỗi.
- Sai semantics của business validation.
- Unit test khó kiểm soát đúng loại exception.

---

# 3. Tổng số lỗi logic

Có 2 lỗi logic chính:

1. Quên gọi `productRepository.save(product)`
2. Dùng sai loại exception khi tồn kho âm

---

# 4. Hướng sửa đúng

Code đúng cần:

```java
if (newStock < 0) {
    throw new IllegalArgumentException("Resulting stock would be negative");
}

product.setStockQuantity(newStock);

productRepository.save(product);
```

---

# 5. Kết luận

Phương thức `updateStock()` vi phạm nghiệp vụ quản lý kho do:

- Không persist dữ liệu vào database.
- Xử lý validation chưa đúng chuẩn.

Sau khi sửa:
- Tồn kho luôn chính xác.
- Không thể tồn kho âm.
- Database luôn được cập nhật đồng bộ.
- Các test cases sẽ pass đầy đủ.