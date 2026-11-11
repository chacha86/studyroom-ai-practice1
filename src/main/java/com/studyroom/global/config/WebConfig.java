package com.studyroom.global.config;

import com.studyroom.global.auth.AdminOnlyInterceptor;
import com.studyroom.global.auth.AuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;
    private final AdminOnlyInterceptor adminOnlyInterceptor;

    public WebConfig(AuthInterceptor authInterceptor, AdminOnlyInterceptor adminOnlyInterceptor) {
        this.authInterceptor = authInterceptor;
        this.adminOnlyInterceptor = adminOnlyInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/reservations/**", "/api/admin/**");
        registry.addInterceptor(adminOnlyInterceptor)
                .addPathPatterns("/api/admin/**");
    }
}
