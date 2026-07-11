package com.yuanhaoran.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yuanhaoran.entity.OperationLog;
import com.yuanhaoran.mapper.OperationLogMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 操作日志管理控制器
 */
@RestController
@RequestMapping("/admin/logs")
@Tag(name = "操作日志管理")
@PreAuthorize("hasRole('ADMIN')")
public class AdminLogController {

    @Autowired
    private OperationLogMapper operationLogMapper;

    /**
     * 分页查询操作日志
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询操作日志")
    public ResponseEntity<?> getLogPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer status) {

        Page<OperationLog> pageObj = new Page<>(page, size);
        QueryWrapper<OperationLog> qw = new QueryWrapper<>();

        if (module != null && !module.trim().isEmpty()) {
            qw.eq("module", module);
        }
        if (username != null && !username.trim().isEmpty()) {
            qw.like("username", username);
        }
        if (status != null) {
            qw.eq("status", status);
        }
        qw.orderByDesc("create_time");

        IPage<OperationLog> result = operationLogMapper.selectPage(pageObj, qw);
        return ResponseEntity.ok(result);
    }

    /**
     * 获取操作日志详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取操作日志详情")
    public ResponseEntity<?> getLogDetail(@PathVariable Long id) {
        OperationLog log = operationLogMapper.selectById(id);
        if (log == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(log);
    }
}
