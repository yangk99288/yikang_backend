package com.yikanglife.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.CharacterEncodingFilter;

@Configuration
public class WebConfig {

    @Bean
    public FilterRegistrationBean<CharacterEncodingFilter> encodingFilter() {
        CharacterEncodingFilter filter = new CharacterEncodingFilter();

        // 设置编码为 UTF-8
        filter.setEncoding("UTF-8");

        // 强制请求和响应都使用这个编码
        // 注意：这里我们改用 setForceEncoding(true)，它会同时开启请求和响应的强制编码
        filter.setForceEncoding(true);

        FilterRegistrationBean<CharacterEncodingFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(filter);
        registration.addUrlPatterns("/*"); // 对所有接口生效
        return registration;
    }
}