package com.assetrepair.system.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Web MVC 配置
 * 将本地文件上传目录映射为静态资源，使上传的文件可通过 HTTP 直接访问。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${app.upload.path}")
    private String uploadPath;

    @Value("${app.upload.url-prefix}")
    private String urlPrefix;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path uploadDir = Paths.get(uploadPath).toAbsolutePath().normalize();

        registry.addResourceHandler(urlPrefix)
                .addResourceLocations("file:" + uploadDir.toString().replace("\\", "/") + "/")
                .setCachePeriod(3600)  // 缓存 1 小时
                .resourceChain(true);

        // 同时映射根路径下的静态资源（前端打包后放入此目录）
        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/");
    }
}
