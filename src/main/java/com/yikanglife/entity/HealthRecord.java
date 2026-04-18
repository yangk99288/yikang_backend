package com.yikanglife.entity;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class HealthRecord {
    private Long id;
    private Long userId;

    // ========== 血压 ==========
    private Integer systolicPressure;      // 收缩压
    private Integer diastolicPressure;     // 舒张压

    // ========== 血糖 ==========
    private BigDecimal bloodSugarFasting;   // 空腹血糖
    private BigDecimal bloodSugarPost;      // 餐后2小时血糖

    // ========== 血脂四项 ==========
    private BigDecimal bloodFatTc;         // 总胆固醇
    private BigDecimal bloodFatLdl;        // 低密度脂蛋白
    private BigDecimal bloodFatHdl;        // 高密度脂蛋白
    private BigDecimal bloodFatTg;         // 甘油三酯

    // ========== 其他指标 ==========
    private Integer heartRate;             // 心率
    private BigDecimal weight;             // 体重
    private BigDecimal uricAcid;           // 尿酸
    private BigDecimal hemoglobin;         // 血红蛋白
    private BigDecimal boneDensity;        // 骨密度
    private BigDecimal bmi;                // BMI（可计算）
    private BigDecimal bloodOxygen;        // 血氧
    private BigDecimal temperature;        // 体温
    private Integer sleepDuration;           // 睡眠时长(分钟)
    private Integer stepCount;               // 步数

    // ========== 分析结果 ==========
    private String bloodPressureLevel;      // 血压等级
    private String bloodSugarLevel;         // 血糖等级
    private String healthRisk;              // 健康风险
    private String advice;                  // 健康建议

    private String remark;

    @com.fasterxml.jackson.annotation.JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private java.time.LocalDateTime recordTime;
}