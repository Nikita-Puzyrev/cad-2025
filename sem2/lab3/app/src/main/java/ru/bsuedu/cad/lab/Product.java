package ru.bsuedu.cad.lab;

import java.math.BigDecimal;
import java.util.Date;

public record Product(long productId, String name, String description, int categoryId,
                      BigDecimal price, int stockQuantity, String imageUrl,
                      Date createdAt, Date updatedAt) {
}
