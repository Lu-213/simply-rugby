package gu2.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Autowired
    private JwtInterceptor jwtInterceptor;

    @Value("${file.upload.path}")
    private String uploadPath;

    @Value("${file.access.prefix}")
    private String accessPrefix;

    /**
     * JWT拦截器配置（保留不变）
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/static/**",
                        "/images/**",
                        "/avatar/**", // 放行头像访问路径
                        "/user/login",
                        "/user/register",
                        "/banner/getList",
                        "/product/getList",
                        "/user/checkEmail",
                        "/user/getUserIdByEmail",
                        "/user/verifySecretByEmail",
                        "/user/resetPassword",
                        "/product/getSpecList",
                        "/member/upload/**",
                        "/member/get/**",
                        "/training/**",
                        "/team/**",
                        "/schedule/**",
                        "/attendance/**",
                        "/**/*.options"
                );
    }

    /**
     * 跨域配置（保留不变）
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /**
     * 静态资源映射（核心修改）
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 1. 拼接真实的头像存储路径（uploads/avatar/）
        String avatarRealPath = uploadPath + File.separator + "avatar" + File.separator;
        // 2. 转换为Spring能识别的文件路径格式（前缀+绝对路径）
        String resourceLocation = "file:" + avatarRealPath;

        // 3. 关键修改：用/**匹配所有子路径，兼容任意文件名
        registry.addResourceHandler("/avatar/**") // 匹配/avatar/xxx.jpg
                .addResourceLocations(resourceLocation)
                .setCachePeriod(0); // 开发环境禁用缓存，避免图片不更新
    }
}