package com.yikanglife.util;

import com.yikanglife.entity.HealthRecord;
import com.yikanglife.entity.User;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class HealthAnalyzer {

    public static void analyze(HealthRecord record, User user) {
        analyzeBloodPressure(record);
        analyzeBloodSugar(record);
        analyzeBloodFat(record);
        calculateBMI(record, user);
        analyzeOverallRisk(record, user);
        generateAdvice(record, user);
    }

    // ========== 血压分析 ==========
    private static void analyzeBloodPressure(HealthRecord record) {
        Integer sys = record.getSystolicPressure();
        Integer dia = record.getDiastolicPressure();
        if (sys == null || dia == null) {
            record.setBloodPressureLevel("未测量");
            return;
        }

        if (sys < 90 || dia < 60) {
            record.setBloodPressureLevel("低血压");
        } else if (sys < 120 && dia < 80) {
            record.setBloodPressureLevel("正常");
        } else if (sys < 140 || dia < 90) {
            record.setBloodPressureLevel("1级高血压");
        } else if (sys < 160 || dia < 100) {
            record.setBloodPressureLevel("2级高血压");
        } else {
            record.setBloodPressureLevel("3级高血压");
        }
    }

    // ========== 血糖分析 ==========
    private static void analyzeBloodSugar(HealthRecord record) {
        BigDecimal fasting = record.getBloodSugarFasting();
        BigDecimal post = record.getBloodSugarPost();

        StringBuilder level = new StringBuilder();
        boolean hasProblem = false;

        if (fasting != null) {
            double f = fasting.doubleValue();
            if (f < 3.9) {
                level.append("空腹低血糖 ");
                hasProblem = true;
            } else if (f > 7.0) {
                level.append("空腹血糖偏高 ");
                hasProblem = true;
            } else if (f > 6.1) {
                level.append("空腹血糖受损 ");
            }
        }

        if (post != null) {
            double p = post.doubleValue();
            if (p > 11.1) {
                level.append("餐后血糖偏高 ");
                hasProblem = true;
            } else if (p > 7.8) {
                level.append("糖耐量异常 ");
            }
        }

        if (level.length() == 0) {
            level.append(hasProblem ? "异常" : "正常");
        }

        record.setBloodSugarLevel(level.toString().trim());
    }

    // ========== 血脂分析 ==========
    private static void analyzeBloodFat(HealthRecord record) {
        BigDecimal tc = record.getBloodFatTc();
        BigDecimal ldl = record.getBloodFatLdl();
        BigDecimal hdl = record.getBloodFatHdl();
        BigDecimal tg = record.getBloodFatTg();

        int abnormal = 0;
        StringBuilder detail = new StringBuilder();

        if (tc != null && tc.doubleValue() > 5.7) {
            abnormal++;
            detail.append("总胆固醇高 ");
        }
        if (ldl != null && ldl.doubleValue() > 3.4) {
            abnormal++;
            detail.append("低密度高 ");
        }
        if (hdl != null && hdl.doubleValue() < 1.0) {
            abnormal++;
            detail.append("高密度低 ");
        }
        if (tg != null && tg.doubleValue() > 1.7) {
            abnormal++;
            detail.append("甘油三酯高 ");
        }

        if (abnormal == 0) {
            record.setHealthRisk("血脂正常");
        } else {
            record.setHealthRisk("血脂异常" + (abnormal > 0 ? ": " + detail.toString().trim() : ""));
        }
    }

    // ========== 计算BMI ==========
    private static void calculateBMI(HealthRecord record, User user) {
        if (record.getWeight() == null || user == null || user.getAge() == null) return;

        // 简化计算：假设身高165cm，实际应根据用户资料存储身高
        double height = 1.65; // 默认1.65米
        double weight = record.getWeight().doubleValue();
        double bmi = weight / (height * height);

        record.setBmi(BigDecimal.valueOf(bmi).setScale(1, RoundingMode.HALF_UP));
    }

    // ========== 综合分析 ==========
    private static void analyzeOverallRisk(HealthRecord record, User user) {
        int score = 100;
        StringBuilder risks = new StringBuilder();

        // 血压
        String bp = record.getBloodPressureLevel();
        if (bp != null && bp.contains("3级")) {
            score -= 25;
            risks.append("严重高血压 ");
        } else if (bp != null && bp.contains("2级")) {
            score -= 15;
            risks.append("高血压 ");
        } else if (bp != null && bp.contains("1级")) {
            score -= 10;
            risks.append("血压偏高 ");
        }

        // 血糖
        String bs = record.getBloodSugarLevel();
        if (bs != null && bs.contains("高")) {
            score -= 20;
            risks.append("血糖高 ");
        }

        // 血脂
        if (record.getHealthRisk() != null && record.getHealthRisk().contains("异常")) {
            score -= 10;
            risks.append("血脂异常 ");
        }

        // 尿酸
        if (record.getUricAcid() != null && record.getUricAcid().doubleValue() > 420) {
            score -= 10;
            risks.append("尿酸高 ");
        }

        // 血红蛋白
        if (record.getHemoglobin() != null) {
            double h = record.getHemoglobin().doubleValue();
            if (h < 110 || h > 160) {
                score -= 5;
                risks.append("血红蛋白异常 ");
            }
        }

        // 骨密度
        if (record.getBoneDensity() != null && record.getBoneDensity().doubleValue() < -2.5) {
            score -= 10;
            risks.append("骨质疏松 ");
        }

        // 年龄
        if (user != null && user.getAge() != null && user.getAge() > 65) {
            score -= 5;
        }

        score = Math.max(0, score);

        String riskLevel;
        if (score >= 90) riskLevel = "优秀";
        else if (score >= 80) riskLevel = "良好";
        else if (score >= 60) riskLevel = "一般";
        else if (score >= 40) riskLevel = "较差";
        else riskLevel = "高风险";

        record.setHealthRisk(riskLevel + (risks.length() > 0 ? " - " + risks.toString().trim() : ""));
    }

    // ========== 生成建议 ==========
    private static void generateAdvice(HealthRecord record, User user) {
        StringBuilder advice = new StringBuilder();

        // 血压建议
        String bp = record.getBloodPressureLevel();
        if ("低血压".equals(bp)) {
            advice.append("【血压】多喝水、适量增加盐分，避免突然站立。\n");
        } else if (bp != null && bp.contains("高血压")) {
            advice.append("【血压】低盐饮食(<6g/天)，规律服药，监测血压，适量运动。\n");
        }

        // 血糖建议
        String bs = record.getBloodSugarLevel();
        if (bs != null && bs.contains("高")) {
            advice.append("【血糖】控制主食，多吃蔬菜，餐后散步30分钟，定期测血糖。\n");
        }

        // 血脂建议
        if (record.getHealthRisk() != null && record.getHealthRisk().contains("血脂异常")) {
            advice.append("【血脂】少吃肥肉和油炸食品，多吃鱼类和豆制品，必要时服药。\n");
        }

        // 尿酸建议
        if (record.getUricAcid() != null && record.getUricAcid().doubleValue() > 420) {
            advice.append("【尿酸】戒酒，少吃海鲜和内脏，多喝水(每天2000ml以上)。\n");
        }

        // 骨密度建议
        if (record.getBoneDensity() != null && record.getBoneDensity().doubleValue() < -2.5) {
            advice.append("【骨密度】补钙和维生素D，多晒太阳，避免跌倒，适量负重运动。\n");
        }

        // 通用建议
        if (advice.length() == 0) {
            advice.append("各项指标正常！保持均衡饮食，每周运动150分钟，定期体检。\n");
        }

        if (user != null && user.getAge() != null && user.getAge() > 60) {
            advice.append("\n【老年注意】防跌倒，保持社交，愉悦心情，按时服药。");
        }

        record.setAdvice(advice.toString().trim());
    }
}