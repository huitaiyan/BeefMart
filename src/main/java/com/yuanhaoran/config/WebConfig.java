package com.yuanhaoran.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

/**
 * Web配置类
 */
@Slf4j
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${avatar.upload-path}")
    private String avatarUploadPath;

    @Value("${avatar.base-url}")
    private String avatarBaseUrl;

    @Value("${images.path:./images}")
    private String imagesPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 获取项目根目录的绝对路径
        String projectRoot = System.getProperty("user.dir");
        
        // 构建绝对上传路径
        String absoluteUploadPath = projectRoot + "/" + avatarUploadPath;
        
        // 确保上传目录存在
        File uploadDir = new File(absoluteUploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }
        
        // 配置静态资源路径，使上传的头像文件可以通过HTTP请求访问
        registry.addResourceHandler("/api/avatars/**", "/avatars/**", "/api/static/avatar/**", "/api/public/avatar/**")
                .addResourceLocations("file:" + absoluteUploadPath + "/")
                .setCachePeriod(3600);
        
        // 配置商品图片静态资源路径（支持绝对路径或相对项目根目录）
        File imagesDir = new File(imagesPath);
        if (!imagesDir.isAbsolute()) {
            imagesDir = new File(projectRoot, imagesPath);
        }
        String absoluteImagesPath = imagesDir.getAbsolutePath().replace("\\", "/") + "/";
        log.info("商品图片目录: {} (存在: {})", absoluteImagesPath, imagesDir.exists());
        registry.addResourceHandler("/api/images/**", "/images/**", "/api/static/images/**")
                .addResourceLocations("file:" + absoluteImagesPath)
                .setCachePeriod(3600);
    }
}
