package com.yuanhaoran.controller;

import com.yuanhaoran.security.user.CustomUserDetails;
import com.yuanhaoran.utils.AliyunOSSOperator;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

/**
 * 文件上传控制器
 */
@Slf4j
@RestController
@RequestMapping("/file")
@Tag(name = "文件管理")
public class FileController {

    @Value("${avatar.upload-path}")
    private String avatarUploadPath;

    @Value("${avatar.base-url}")
    private String avatarBaseUrl;

    @Value("${server.servlet.context-path}")
    private String contextPath;

    @Autowired
    private AliyunOSSOperator aliyunOSSOperator;

    /**
     * 上传头像
     * @param file 头像文件
     * @param request HTTP请求对象
     * @return 上传结果，包含文件URL
     */
    @PostMapping("/avatar")
    @Operation(summary = "上传头像")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> uploadAvatar(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        return uploadFile(file, request);
    }

    /**
     * 通用图片上传（后续需要上传图片的功能统一走 OSS）
     * - 商品图片/轮播图/系统配置图片等均可复用
     */
    @PostMapping("/image")
    @Operation(summary = "上传图片（通用/OSS）")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> uploadImage(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        return uploadFile(file, request);
    }

    /**
     * 上传商品图片（语义化入口，实际同 uploadImage）
     */
    @PostMapping("/product-image")
    @Operation(summary = "上传商品图片（OSS）")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> uploadProductImage(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        return uploadFile(file, request);
    }
    
    /**
     * 上传评价图片
     * @param file 评价图片文件
     * @param request HTTP请求对象
     * @return 上传结果，包含文件URL
     */
    @PostMapping("/review-image")
    @Operation(summary = "上传评价图片")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> uploadReviewImage(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        return uploadFile(file, request);
    }
    
    /**
     * 通用文件上传方法
     * @param file 上传文件
     * @param request HTTP请求对象
     * @return 上传结果，包含文件URL
     */
    private ResponseEntity<?> uploadFile(MultipartFile file, HttpServletRequest request) {
        log.info("=== 开始处理文件上传请求 ===");
        log.info("请求IP: {}", request.getRemoteAddr());
        log.info("请求方法: {}", request.getMethod());
        log.info("请求路径: {}", request.getRequestURI());
        log.info("请求上下文路径: {}", request.getContextPath());
        log.info("请求完整URL: {}", request.getRequestURL().toString());
        log.info("请求参数: {}", request.getParameterMap());
        log.info("请求头信息:");
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            log.info("  {}: {}", headerName, request.getHeader(headerName));
        }
        
        try {
            // 从SecurityContext中获取当前用户（方法级已要求认证，此处必不为空）
            org.springframework.security.core.Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails)) {
                log.warn("未认证用户尝试上传文件");
                return ResponseEntity.status(401).body("请先登录");
            }
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            Long userId = userDetails.getUserId();
            log.info("获取到认证用户，用户ID: {}", userId);

            // 验证文件
            log.info("文件信息 - 原始文件名: {}, 大小: {} bytes, 类型: {}", 
                     file.getOriginalFilename(), file.getSize(), file.getContentType());
            
            if (file.isEmpty()) {
                log.warn("文件为空");
                return ResponseEntity.badRequest().body("文件不能为空");
            }

            // 检查文件类型
            String contentType = file.getContentType();
            log.info("文件类型检查 - 内容类型: {}", contentType);
            if (contentType == null || !contentType.startsWith("image/")) {
                log.warn("文件类型错误，不是图片文件");
                return ResponseEntity.badRequest().body("请上传图片文件");
            }

            // 检查文件大小
            log.info("文件大小检查 - 大小: {} bytes, 最大允许: 10MB", file.getSize());
            if (file.getSize() > 10 * 1024 * 1024) { // 10MB
                log.warn("文件大小超过限制");
                return ResponseEntity.badRequest().body("文件大小不能超过10MB");
            }
            
            log.info("文件验证通过，准备处理");

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            log.info("原始文件名: {}", originalFilename);

            // 上传文件到阿里云OSS
            log.info("开始上传文件到阿里云OSS");
            String fileUrl = null;
            try {
                // 将文件转换为字节数组
                byte[] fileBytes = file.getBytes();
                log.info("文件转换为字节数组成功，大小: {} bytes", fileBytes.length);
                
                // 调用OSS上传方法
                fileUrl = aliyunOSSOperator.upload(fileBytes, originalFilename);
                log.info("文件上传到阿里云OSS成功，URL: {}", fileUrl);
            } catch (Exception e) {
                log.error("文件上传到阿里云OSS失败: {}", e.getMessage());
                // 打印更详细的错误信息
                log.error("详细错误: ", e);
                // 直接抛出异常，不使用本地存储作为fallback
                throw e;
            }

            // 构建响应对象
            Map<String, String> response = new HashMap<>();
            response.put("url", fileUrl);

            return ResponseEntity.ok().body(response);
        } catch (IOException e) {
            log.error("上传文件失败: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body("上传文件失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("上传文件失败: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body("上传文件失败: " + e.getMessage());
        }
    }

    /**
     * 获取头像文件
     * @param fileName 文件名
     * @param response 响应对象
     */
    @GetMapping("/avatar/{fileName}")
    @Operation(summary = "获取头像文件")
    public void getAvatar(@PathVariable("fileName") String fileName, HttpServletResponse response) {
        try {
            // 获取项目根目录的绝对路径
            String projectRoot = System.getProperty("user.dir");
            
            // 构建绝对上传路径
            String absoluteUploadPath = projectRoot + "/" + avatarUploadPath;
            
            // 构建文件对象
            File file = new File(absoluteUploadPath, fileName);
            
            // 检查文件是否存在
            if (!file.exists()) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            
            // 设置响应头
            response.setContentType("image/*");
            response.setContentLengthLong(file.length());
            
            // 读取文件并写入响应
            try (FileInputStream fis = new FileInputStream(file);
                 OutputStream os = response.getOutputStream()) {
                byte[] buffer = new byte[1024];
                int len;
                while ((len = fis.read(buffer)) != -1) {
                    os.write(buffer, 0, len);
                }
                os.flush();
            }
        } catch (Exception e) {
            log.error("获取头像文件失败: {}", e.getMessage(), e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
