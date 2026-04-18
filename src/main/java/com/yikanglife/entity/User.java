package com.yikanglife.entity;
import lombok.Data;
import java.time.LocalDateTime;


@Data
public class User {
    private Long id;
    private String phone;
    private String password;
    private String name;
    private Integer gender;
    private Integer age;
    private LocalDateTime createdAt;
    private Integer role; // 0普通用户 1管理员
    private String bodyStatus;
    private String diseaseStatus;
}
