package com.yuanhaoran.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;

/**
 * 头像文件访问控制器
 * 专门用于处理头像文件的访问，绕过Spring Security的认证
 */
@Slf4j
@RestController
@RequestMapping("/avatars")
public class AvatarController {

    @Value("${avatar.upload-path}")
    private String avatarUploadPath;

    /**
     * 获取头像文件
     * @param fileName 文件名
     * @param response 响应对象
     */
    @GetMapping("/{fileName}")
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
                log.debug("头像文件不存在: {}", file.getAbsolutePath());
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
            
            log.debug("头像文件访问成功: {}", fileName);
        } catch (Exception e) {
            log.error("获取头像文件失败: {}", e.getMessage(), e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
