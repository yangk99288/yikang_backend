package com.yikanglife.controller;

import com.yikanglife.entity.User;
import com.yikanglife.mapper.HealthRecordMapper;
import com.yikanglife.mapper.SosRecordMapper;
import com.yikanglife.mapper.UserMapper;
import com.yikanglife.util.MD5Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin/manage")
@CrossOrigin
public class AdminManageController {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private HealthRecordMapper healthRecordMapper;
    @Autowired
    private SosRecordMapper sosRecordMapper;

    private boolean notLogin(HttpSession session) {
        return session.getAttribute("adminId") == null;
    }

    private Map<String, Object> noAuth() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 401);
        result.put("msg", "请先管理员登录");
        return result;
    }

    private Map<String, Object> ok(String msg) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("msg", msg);
        return result;
    }

    private Map<String, Object> fail(String msg) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 500);
        result.put("msg", msg);
        return result;
    }

    // ==================== 查询 ====================

    @GetMapping("/users")
    public Map<String, Object> users(@RequestParam(required = false) String phone, HttpSession session) {
        if (notLogin(session)) return noAuth();
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", userMapper.findUsersForAdmin(phone));
        return result;
    }

    @GetMapping("/health")
    public Map<String, Object> health(@RequestParam(required = false) Long userId,
                                      @RequestParam(required = false) String startTime,
                                      @RequestParam(required = false) String endTime,
                                      HttpSession session) {
        if (notLogin(session)) return noAuth();
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", healthRecordMapper.findAllForAdmin(userId, startTime, endTime));
        return result;
    }

    @GetMapping("/sos")
    public Map<String, Object> sos(@RequestParam(required = false) Long userId,
                                   @RequestParam(required = false) String startTime,
                                   @RequestParam(required = false) String endTime,
                                   HttpSession session) {
        if (notLogin(session)) return noAuth();
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", sosRecordMapper.findAllForAdmin(userId, startTime, endTime));
        return result;
    }

    // ==================== 用户管理 ====================

    @PutMapping("/users/{id}")
    public Map<String, Object> updateUser(@PathVariable Long id,
                                          @RequestBody Map<String, Object> body,
                                          HttpSession session) {
        if (notLogin(session)) return noAuth();

        User user = new User();
        user.setId(id);
        user.setName((String) body.get("name"));
        user.setPhone((String) body.get("phone"));
        user.setAge(body.get("age") == null ? 0 : ((Number) body.get("age")).intValue());
        user.setGender(body.get("gender") == null ? 0 : ((Number) body.get("gender")).intValue());

        int rows = userMapper.updateByAdmin(user);
        return rows > 0 ? ok("用户信息已更新") : fail("更新失败");
    }

    @PostMapping("/users/{id}/reset-password")
    public Map<String, Object> resetUserPassword(@PathVariable Long id, HttpSession session) {
        if (notLogin(session)) return noAuth();
        String newPwd = MD5Utils.encrypt("123456");
        int rows = userMapper.resetPassword(id, newPwd);
        return rows > 0 ? ok("密码已重置为：123456") : fail("重置失败");
    }

    @DeleteMapping("/users/{id}")
    public Map<String, Object> deleteUser(@PathVariable Long id, HttpSession session) {
        if (notLogin(session)) return noAuth();
        int rows = userMapper.deleteById(id);
        return rows > 0 ? ok("用户已删除") : fail("删除失败");
    }

    // ==================== 健康记录管理（含体重） ====================
    @PutMapping("/health/{id}")
    public Map<String, Object> updateHealth(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpSession session) {
        if (notLogin(session)) return noAuth();

        Map<String, Object> old = healthRecordMapper.findMapById(id);
        if (old == null || old.isEmpty()) return fail("记录不存在");

        // 提取所有字段（注意：必须严格匹配Mapper中的25个参数）
        Integer systolicPressure = toIntOrDefault(body.get("systolicPressure"), old.get("systolic_pressure"));
        Integer diastolicPressure = toIntOrDefault(body.get("diastolicPressure"), old.get("diastolic_pressure"));
        java.math.BigDecimal bloodSugarFasting = toDecimalOrDefault(body.get("bloodSugarFasting"), old.get("blood_sugar_fasting"));
        java.math.BigDecimal bloodSugarPost = toDecimalOrDefault(body.get("bloodSugarPost"), old.get("blood_sugar_post"));
        java.math.BigDecimal bloodFatTc = toDecimalOrDefault(body.get("bloodFatTc"), old.get("blood_fat_tc"));
        java.math.BigDecimal bloodFatLdl = toDecimalOrDefault(body.get("bloodFatLdl"), old.get("blood_fat_ldl"));
        java.math.BigDecimal bloodFatHdl = toDecimalOrDefault(body.get("bloodFatHdl"), old.get("blood_fat_hdl"));
        java.math.BigDecimal bloodFatTg = toDecimalOrDefault(body.get("bloodFatTg"), old.get("blood_fat_tg"));
        Integer heartRate = toIntOrDefault(body.get("heartRate"), old.get("heart_rate"));
        java.math.BigDecimal weight = toDecimalOrDefault(body.get("weight"), old.get("weight"));
        java.math.BigDecimal uricAcid = toDecimalOrDefault(body.get("uricAcid"), old.get("uric_acid"));
        java.math.BigDecimal hemoglobin = toDecimalOrDefault(body.get("hemoglobin"), old.get("hemoglobin"));
        java.math.BigDecimal boneDensity = toDecimalOrDefault(body.get("boneDensity"), old.get("bone_density"));
        java.math.BigDecimal bmi = toDecimalOrDefault(body.get("bmi"), old.get("bmi"));
        java.math.BigDecimal bloodOxygen = toDecimalOrDefault(body.get("bloodOxygen"), old.get("blood_oxygen"));
        java.math.BigDecimal temperature = toDecimalOrDefault(body.get("temperature"), old.get("temperature"));
        Integer sleepDuration = toIntOrDefault(body.get("sleepDuration"), old.get("sleep_duration"));
        Integer stepCount = toIntOrDefault(body.get("stepCount"), old.get("step_count"));
        String bloodPressureLevel = toStrOrDefault(body.get("bloodPressureLevel"), old.get("blood_pressure_level"));
        String bloodSugarLevel = toStrOrDefault(body.get("bloodSugarLevel"), old.get("blood_sugar_level"));
        String healthRisk = toStrOrDefault(body.get("healthRisk"), old.get("health_risk"));
        String advice = toStrOrDefault(body.get("advice"), old.get("advice"));
        String remark = toStrOrDefault(body.get("remark"), old.get("remark"));
        String adminNote = toStrOrDefault(body.get("adminNote"), old.get("admin_note"));

        // 调用Mapper - 确保25个参数
        int rows = healthRecordMapper.updateAllByAdmin(
                id,                          // 1
                systolicPressure,            // 2
                diastolicPressure,           // 3
                bloodSugarFasting,           // 4
                bloodSugarPost,              // 5
                bloodFatTc,                  // 6
                bloodFatLdl,                 // 7
                bloodFatHdl,                 // 8
                bloodFatTg,                  // 9
                heartRate,                   // 10
                weight,                      // 11
                uricAcid,                    // 12
                hemoglobin,                  // 13
                boneDensity,                 // 14
                bmi,                         // 15
                bloodOxygen,                 // 16
                temperature,                 // 17
                sleepDuration,               // 18
                stepCount,                   // 19
                bloodPressureLevel,          // 20
                bloodSugarLevel,             // 21
                healthRisk,                  // 22
                advice,                      // 23
                remark,                      // 24
                adminNote                    // 25
        );

        return rows > 0 ? ok("更新成功") : fail("更新失败");
    }

    // ==================== SOS管理 ====================

    @PutMapping("/sos/{id}/status")
    public Map<String, Object> updateSosStatus(@PathVariable Long id,
                                               @RequestBody Map<String, Integer> body,
                                               HttpSession session) {
        if (notLogin(session)) return noAuth();

        Integer status = body.get("status");
        if (status == null || status < 0 || status > 2) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 400);
            result.put("msg", "status只能是0/1/2");
            return result;
        }

        int rows = sosRecordMapper.updateStatus(id, status);
        return rows > 0 ? ok("SOS状态已更新") : fail("更新失败");
    }

    @DeleteMapping("/sos/{id}")
    public Map<String, Object> deleteSos(@PathVariable Long id, HttpSession session) {
        if (notLogin(session)) return noAuth();
        int rows = sosRecordMapper.deleteById(id);
        return rows > 0 ? ok("SOS记录已删除") : fail("删除失败");
    }

    // ==================== 工具方法 ====================

    private Integer toIntOrDefault(Object v, Object def) {
        Integer x = toInt(v);
        return x != null ? x : toInt(def);
    }

    private BigDecimal toDecimalOrDefault(Object v, Object def) {
        BigDecimal x = toDecimal(v);
        return x != null ? x : toDecimal(def);
    }

    private String toStrOrDefault(Object v, Object def) {
        String x = toStr(v);
        return x != null ? x : toStr(def);
    }

    private Integer toInt(Object v) {
        if (v == null) return null;
        try {
            if (v instanceof Number) return ((Number) v).intValue();
            String s = String.valueOf(v).trim();
            if (s.isEmpty()) return null;
            return (int) Double.parseDouble(s);
        } catch (Exception e) {
            return null;
        }
    }

    private BigDecimal toDecimal(Object v) {
        if (v == null) return null;
        try {
            if (v instanceof BigDecimal) return (BigDecimal) v;
            if (v instanceof Number) return BigDecimal.valueOf(((Number) v).doubleValue());
            String s = String.valueOf(v).trim();
            if (s.isEmpty()) return null;
            return new BigDecimal(s);
        } catch (Exception e) {
            return null;
        }
    }

    private String toStr(Object v) {
        if (v == null) return null;
        return String.valueOf(v);
    }
}