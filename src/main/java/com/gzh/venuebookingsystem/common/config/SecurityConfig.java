package com.gzh.venuebookingsystem.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 禁用 CSRF，方便开发阶段用APIFox等工具测试
                .csrf(csrf -> csrf.disable())
                .cors(withDefaults())
                // 核心改动在这里！
                .authorizeHttpRequests(auth -> auth
                        // 放行所有 OPTIONS 类型的预检请求
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // 将原有的 .anyRequest().authenticated() 规则注释掉或删除
                        // .requestMatchers("/api/v1/auth/login").permitAll()
                        // .anyRequest().authenticated()

                        // 替换为下面这行，允许所有路径的匿名访问
                        .anyRequest().permitAll()
                        // .requestMatchers("/**").permitAll()
                );

        // 如果你已经添加了JWT过滤器，可以暂时注释掉它
        // .addFilterBefore(jwtAuthenticationTokenFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
