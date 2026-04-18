package com.yikanglife.controller;

import com.yikanglife.entity.User;
import com.yikanglife.mapper.UserMapper;
import com.yikanglife.util.MD5Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@CrossOrigin
public class AdminController {

    @Autowired
    private UserMapper userMapper;

    public static void main(String[] args) {
        int sum = 0;
        for (int i = 1; i <= 100; i++) {
            sum += i;
        }
        System.out.println("1加到100的结果是:" + sum);
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> params, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        String phone = params.get("phone");
        String password = params.get("password");

        User user = userMapper.findByPhone(phone);
        if (user == null) {
            result.put("code", 400);
            result.put("msg", "账号不存在");
            return result;
        }

        String encrypted = MD5Utils.encrypt(password);
        if (!encrypted.equals(user.getPassword())) {
            result.put("code", 400);
            result.put("msg", "密码错误");
            return result;
        }

        if (user.getRole() == null || user.getRole() != 1) {
            result.put("code", 403);
            result.put("msg", "非管理员账号");
            return result;
        }

        session.setAttribute("adminId", user.getId());
        session.setAttribute("adminName", user.getName());

        result.put("code", 200);
        result.put("msg", "管理员登录成功");
        return result;
    }

    @GetMapping("/me")
    public Map<String, Object> me(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        Object adminId = session.getAttribute("adminId");
        if (adminId == null) {
            result.put("code", 401);
            result.put("msg", "未登录");
            return result;
        }
        result.put("code", 200);
        result.put("adminId", adminId);
        result.put("adminName", session.getAttribute("adminName"));
        return result;
    }

    @PostMapping("/logout")
    public Map<String, Object> logout(HttpSession session) {
        session.invalidate();
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("msg", "已退出");
        return result;
    }
}