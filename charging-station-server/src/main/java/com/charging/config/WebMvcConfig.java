package com.charging.config;

import com.charging.interceptor.AdminAuthInterceptor;
import com.charging.interceptor.MiniappAuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final AdminAuthInterceptor adminAuthInterceptor;
    private final MiniappAuthInterceptor miniappAuthInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminAuthInterceptor)
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/login");

        registry.addInterceptor(miniappAuthInterceptor)
                .addPathPatterns("/miniapp/**")
                .excludePathPatterns("/miniapp/user/login", "/miniapp/user/register",
                        "/miniapp/station/nearby", "/miniapp/station/**");
    }
}
