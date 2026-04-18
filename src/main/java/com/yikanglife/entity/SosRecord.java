package com.yikanglife.entity;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class SosRecord {
    private Long id;
    private Long userId;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String address;
    private Integer status;
    private LocalDateTime createdAt;
}
