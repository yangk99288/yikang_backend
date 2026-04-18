package com.yikanglife.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/hello")
    public String hello() {
        return "✅ 颐康生活后端已就绪！欢迎访问毕业设计系统";
    }
}