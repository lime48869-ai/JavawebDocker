package com.agritrace.config;

import com.agritrace.interceptor.JwtInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;
import java.nio.file.Paths;

/**
 * Web 配置：拦截器注册、CORS、上传文件静态映射
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final JwtInterceptor jwtInterceptor;

    @Value("${agri.upload.dir:./uploads}")
    private String uploadDir;

    @Value("${agri.upload.url-prefix:/uploads/}")
    private String urlPrefix;

    /** 免登录白名单 */
    private static final String[] WHITE_LIST = {
            "/api/auth/login",
            "/api/auth/register",
            "/api/trace/query/**",
            "/api/trace/hot",
            "/api/trace/qrcode/**",
            // 服务间集成：凭 X-Patrol-Service 共享密钥，不走用户 JWT
            "/api/integration/**",
            "/doc.html",
            "/webjars/**",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-resources/**",
            "/favicon.ico",
            "/error",
            "/uploads/**"
    };

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(WHITE_LIST);
    }

    /**
     * 开发环境跨域支持（生产由 Nginx 同源反代，不依赖此配置）
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("Authorization")
                .maxAge(3600);
    }

    /**
     * 把上传目录映射为静态资源，供前端 <img> 直接访问
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String absolute = Paths.get(uploadDir).toAbsolutePath().normalize().toString();
        File dir = new File(absolute);
        if (!dir.exists() && dir.mkdirs()) {
            // 首次启动自动创建上传目录
        }
        registry.addResourceHandler(urlPrefix + "**")
                .addResourceLocations("file:" + absolute + File.separator);
    }
}
