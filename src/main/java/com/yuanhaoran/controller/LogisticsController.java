package com.yuanhaoran.controller;

import com.yuanhaoran.service.LogisticsService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 物流控制器
 */
@RestController
@RequestMapping("/logistics")
@Tag(name = "物流管理")
public class LogisticsController {

    @Autowired
    private LogisticsService logisticsService;

    /**
     * 查询物流轨迹
     * @param logisticsCompany 物流公司
     * @param logisticsNo 物流单号
     * @return 物流轨迹信息
     */
    @GetMapping("/trace")
    @Operation(summary = "查询物流轨迹")
    public Map<String, Object> queryLogisticsTrace(
            @Parameter(name = "logisticsCompany", description = "物流公司", required = true) @RequestParam String logisticsCompany,
            @Parameter(name = "logisticsNo", description = "物流单号", required = true) @RequestParam String logisticsNo) {
        return logisticsService.queryLogisticsTrace(logisticsCompany, logisticsNo);
    }

    /**
     * 获取物流公司列表
     * @return 物流公司列表
     */
    @GetMapping("/companies")
    @Operation(summary = "获取物流公司列表")
    public Map<String, String> getLogisticsCompanies() {
        return logisticsService.getLogisticsCompanies();
    }

}
