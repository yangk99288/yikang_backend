package com.yikanglife.entity;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EmergencyContact {
    private Long id;
    private Long userId;
    private String contactName;
    private String contactPhone;
    private String relationship;
    private LocalDateTime createdAt;
}

