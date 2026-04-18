package com.yikanglife.controller;

import com.yikanglife.entity.User;
import com.yikanglife.mapper.UserMapper;
import com.yikanglife.util.MD5Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
@CrossOrigin  // 允许跨域（开发时用）
@ResponseBody
public class UserController {

    @Autowired
    private UserMapper userMapper;

    /** 登录接口 */
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        String password = params.get("password");

        Map<String, Object> result = new HashMap<>();

        if (phone == null || password == null) {
            result.put("code", 400);
            result.put("msg", "参数不能为空");
            return result;
        }
         //先根据手机号查用户
        User user = userMapper.findByPhone(phone);
        //加密输入的密码进行比对
        String encryptedInput = MD5Utils.encrypt(password);

        if (user != null && user.getPassword().equals(encryptedInput)) {
            // 登录成功，不要把密码返回给APP
            user.setPassword(null);
            result.put("code", 200);
            result.put("msg", "登录成功");
            result.put("data", user);
        } else {
            result.put("code", 400);
            result.put("msg", "手机号或密码错误");
        }
        return result;
    }

    /** 注册接口 */
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, Object> params) {
        String phone = (String) params.get("phone");
        String password = (String) params.get("password");
        String name = (String) params.get("name");

        Map<String, Object> result = new HashMap<>();

        // 检查手机号是否已注册
        User existing = userMapper.findByPhone(phone);
        if (existing != null) {
            result.put("code", 400);
            result.put("msg", "该手机号已注册");
            return result;
        }

        User user = new User();
        user.setPhone(phone);
        user.setPassword(MD5Utils.encrypt(password));
        user.setName(name);
        user.setAge(params.get("age") != null ? ((Number) params.get("age")).intValue() : 0);
        user.setGender(params.get("gender") != null ? ((Number) params.get("gender")).intValue() : 0);

        int rows = userMapper.insert(user);
        if (rows > 0) {
            result.put("code", 200);
            result.put("msg", "注册成功");
        } else {
            result.put("code", 500);
            result.put("msg", "注册失败，请重试");
        }
        return result;
    }

    @GetMapping("/all")
    public Map<String, Object> getAllUsers() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", userMapper.findAll()); // 稍后在Mapper加这个方法
        return result;
    }

    @GetMapping("/profile")
    public Map<String, Object> profile(@RequestParam Long userId) {
        Map<String, Object> result = new HashMap<>();
        User user = userMapper.findById(userId);
        if (user == null) {
            result.put("code", 404);
            result.put("msg", "用户不存在");
            return result;
        }
        user.setPassword(null);
        result.put("code", 200);
        result.put("data", user);
        return result;
    }

    @PostMapping("/updateProfile")
    public Map<String, Object> updateProfile(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        Long userId = params.get("userId") == null ? null : ((Number) params.get("userId")).longValue();
        if (userId == null) {
            result.put("code", 400);
            result.put("msg", "userId不能为空");
            return result;
        }

        User user = new User();
        user.setId(userId);
        user.setName((String) params.getOrDefault("name", ""));
        user.setAge(params.get("age") == null ? 0 : ((Number) params.get("age")).intValue());
        user.setGender(params.get("gender") == null ? 0 : ((Number) params.get("gender")).intValue());
        user.setBodyStatus((String) params.getOrDefault("bodyStatus", ""));
        user.setDiseaseStatus((String) params.getOrDefault("diseaseStatus", ""));

        int rows = userMapper.updateProfile(user);
        if (rows > 0) {
            result.put("code", 200);
            result.put("msg", "个人信息已更新");
        } else {
            result.put("code", 500);
            result.put("msg", "更新失败");
        }
        return result;
    }

    @PostMapping("/changePassword")
    public Map<String, Object> changePassword(@RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();

        Long userId = params.get("userId") == null ? null : Long.valueOf(params.get("userId"));
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");

        if (userId == null || oldPassword == null || newPassword == null) {
            result.put("code", 400);
            result.put("msg", "参数不能为空");
            return result;
        }
        if (newPassword.length() < 6) {
            result.put("code", 400);
            result.put("msg", "新密码至少6位");
            return result;
        }

        User user = userMapper.findById(userId);
        if (user == null) {
            result.put("code", 404);
            result.put("msg", "用户不存在");
            return result;
        }

        // 校验旧密码
        String oldEncrypted = MD5Utils.encrypt(oldPassword);
        if (!oldEncrypted.equals(user.getPassword())) {
            result.put("code", 400);
            result.put("msg", "旧密码不正确");
            return result;
        }

        // 更新新密码
        String newEncrypted = MD5Utils.encrypt(newPassword);
        int rows = userMapper.updatePasswordById(userId, newEncrypted);
        if (rows > 0) {
            result.put("code", 200);
            result.put("msg", "密码修改成功");
        } else {
            result.put("code", 500);
            result.put("msg", "修改失败");
        }
        return result;
    }
}
