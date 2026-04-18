package com.yikanglife.controller;

import com.yikanglife.entity.HealthRecord;
import com.yikanglife.entity.User;
import com.yikanglife.mapper.HealthRecordMapper;
import com.yikanglife.mapper.UserMapper;
import com.yikanglife.util.HealthAnalyzer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/health")
@CrossOrigin
public class HealthController {

    @Autowired
    private HealthRecordMapper healthRecordMapper;

    @Autowired
    private UserMapper userMapper;

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody HealthRecord record) {
        Map<String, Object> result = new HashMap<>();

        User user = userMapper.findById(record.getUserId());
        HealthAnalyzer.analyze(record, user);

        int rows = healthRecordMapper.insert(record);
        if (rows > 0) {
            result.put("code", 200);
            result.put("msg", "保存成功");
            result.put("data", record);
        } else {
            result.put("code", 500);
            result.put("msg", "保存失败");
        }
        return result;
    }

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam Long userId) {
        Map<String, Object> result = new HashMap<>();
        List<HealthRecord> list = healthRecordMapper.findByUserId(userId);
        result.put("code", 200);
        result.put("data", list);
        return result;
    }

    @GetMapping("/analysis")
    public Map<String, Object> getAnalysis(@RequestParam Long userId) {
        Map<String, Object> result = new HashMap<>();
        List<HealthRecord> recent = healthRecordMapper.findRecentByUserId(userId);
        User user = userMapper.findById(userId);

        Map<String, Object> analysis = new HashMap<>();
        analysis.put("recentRecords", recent);
        analysis.put("summary", generateSummary(recent, user));

        result.put("code", 200);
        result.put("data", analysis);
        return result;
    }

    private String generateSummary(List<HealthRecord> records, User user) {
        if (records == null || records.isEmpty()) return "暂无数据";

        StringBuilder sb = new StringBuilder();
        sb.append("最近7天记录").append(records.size()).append("次，");

        int riskCount = 0;
        for (HealthRecord r : records) {
            String risk = r.getHealthRisk();
            if (risk != null && (risk.contains("较差") || risk.contains("高风险"))) {
                riskCount++;
            }
        }

        if (riskCount == 0) {
            sb.append("整体状况良好！");
        } else {
            sb.append("有").append(riskCount).append("次需关注，请查看详情。");
        }
        return sb.toString();
    }

    @PostMapping("/delete")
    public Map<String, Object> delete(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        Long id = params.get("id") == null ? null : ((Number) params.get("id")).longValue();
        Long userId = params.get("userId") == null ? null : ((Number) params.get("userId")).longValue();

        if (id == null || userId == null) {
            result.put("code", 400);
            result.put("msg", "参数错误");
            return result;
        }

        int rows = healthRecordMapper.deleteByIdAndUserId(id, userId);
        result.put("code", rows > 0 ? 200 : 500);
        result.put("msg", rows > 0 ? "删除成功" : "删除失败");
        return result;
    }
}