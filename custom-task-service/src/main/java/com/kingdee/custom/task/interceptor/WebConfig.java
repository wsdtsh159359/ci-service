// package com.kingdee.custom.task.interceptor;

// import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
// import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// public class WebConfig implements WebMvcConfigurer {
//     @Override
//     public void addInterceptors(InterceptorRegistry registry) {
//         registry.addInterceptor(new TokenInterceptor())
//                 .addPathPatterns("/**") // 拦截所有路径
//                 .excludePathPatterns("/health", "/info"); // 排除登录和错误处理路径
//     }
// }
