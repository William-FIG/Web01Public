package com.web01.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import com.web01.entity.LoginAppUser;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;

@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
        .csrf().disable()
        .cors().and()
        .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        .and()
        .authorizeRequests()
            // 暂时允许所有请求，用于调试
            .anyRequest().permitAll()
        .and()
        .addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    @Override
    public org.springframework.security.authentication.AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Bean
    public OncePerRequestFilter jwtAuthenticationFilter() {
        return new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
                    throws ServletException, IOException {
                
                String token = request.getHeader("Authorization");
                
                // 如果是允许的路径，直接放行
                String requestURI = request.getRequestURI();
                String requestMethod = request.getMethod();
                System.out.println("JWT过滤器处理请求: " + requestMethod + " " + requestURI);
                
                if (requestURI.startsWith("/api/auth/") || 
                    requestURI.startsWith("/uploads/") ||
                    requestURI.startsWith("/ws/") ||
                    requestURI.startsWith("/ws/chat/") ||
                    requestURI.startsWith("/swagger-ui.html") ||
                    requestURI.startsWith("/swagger-resources/") ||
                    requestURI.startsWith("/v2/api-docs") ||
                    requestURI.startsWith("/webjars/") ||
                    requestURI.equals("/test") ||
                    requestURI.equals("/api/test") ||
                    requestURI.startsWith("/api/aliyun-video/")) {
                    System.out.println("JWT过滤器放行路径: " + requestMethod + " " + requestURI);
                    chain.doFilter(request, response);
                    return;
                }
                
                // 验证token
                System.out.println("JWT过滤器 - 原始token: " + token);
                if (token != null && token.startsWith("Bearer ")) {
                    token = token.substring(7);
                    System.out.println("JWT过滤器 - 提取的token: " + token);
                    String userIdStr = redisTemplate.opsForValue().get("login:token:" + token);
                    System.out.println("JWT过滤器 - Redis中的userId: " + userIdStr);
                    if (userIdStr != null) {
                        // token有效，设置认证上下文
                        // 创建一个简单的LoginAppUser对象
                        LoginAppUser loginAppUser = new LoginAppUser();
                        loginAppUser.setId(Long.parseLong(userIdStr));
                        loginAppUser.setUsername("user"); // 可以根据需要从数据库获取
                        
                        UsernamePasswordAuthenticationToken authentication = 
                            new UsernamePasswordAuthenticationToken(loginAppUser, null, new ArrayList<>());
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                        System.out.println("JWT过滤器 - token验证成功，用户ID: " + userIdStr);
                        System.out.println("JWT过滤器 - 设置认证上下文完成");
                        
                        // 继续处理请求
                        chain.doFilter(request, response);
                        return;
                    } else {
                        System.out.println("JWT过滤器 - token在Redis中不存在或已过期");
                    }
                } else {
                    System.out.println("JWT过滤器 - token格式不正确或为空");
                }
                
                // token无效或不存在，返回403
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":1,\"msg\":\"未登录或token无效\"}");
            }
        };
    }
} 