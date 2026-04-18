package com.yikanglife.controller;

import com.yikanglife.entity.EmergencyContact;
import com.yikanglife.mapper.EmergencyContactMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/contact")
@CrossOrigin
public class EmergencyContactController {

    @Autowired
    private EmergencyContactMapper contactMapper;

    /** 添加联系人 */
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody EmergencyContact contact) {
        Map<String, Object> result = new HashMap<>();
        int rows = contactMapper.insert(contact);
        if (rows > 0) {
            result.put("code", 200);
            result.put("msg", "保存成功");
        } else {
            result.put("code", 500);
            result.put("msg", "保存失败");
        }
        return result;
    }

    /** 获取联系人列表 */
    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam Long userId) {
        Map<String, Object> result = new HashMap<>();
        List<EmergencyContact> list = contactMapper.findByUserId(userId);
        result.put("code", 200);
        result.put("data", list);
        return result;
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody EmergencyContact contact) {
        Map<String, Object> result = new HashMap<>();
        if (contact.getId() == null || contact.getUserId() == null) {
            result.put("code", 400);
            result.put("msg", "id 和 userId 不能为空");
            return result;
        }
        int rows = contactMapper.update(contact);
        if (rows > 0) {
            result.put("code", 200);
            result.put("msg", "更新成功");
        } else {
            result.put("code", 500);
            result.put("msg", "更新失败");
        }
        return result;
    }

    @PostMapping("/delete")
    public Map<String, Object> delete(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        Long id = params.get("id")==null?null:((Number)params.get("id")).longValue();
        Long userId = params.get("userId")==null?null:((Number)params.get("userId")).longValue();
        if (id == null || userId == null) {
            result.put("code", 400);
            result.put("msg", "id 和 userId 不能为空");
            return result;
        }
        int rows = contactMapper.deleteById(id, userId);
        result.put("code", rows > 0 ? 200 : 500);
        result.put("msg", rows > 0 ? "删除成功" : "删除失败");
        return result;
    }
}
