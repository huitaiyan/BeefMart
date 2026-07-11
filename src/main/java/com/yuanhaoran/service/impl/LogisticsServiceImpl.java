package com.yuanhaoran.service.impl;

import com.yuanhaoran.service.LogisticsService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 物流服务实现类
 */
@Service
public class LogisticsServiceImpl implements LogisticsService {

    /**
     * 查询物流轨迹
     * @param logisticsCompany 物流公司
     * @param logisticsNo 物流单号
     * @return 物流轨迹信息
     */
    @Override
    public Map<String, Object> queryLogisticsTrace(String logisticsCompany, String logisticsNo) {
        // 模拟物流轨迹查询，实际项目中需要集成第三方物流API
        Map<String, Object> result = new HashMap<>();
        result.put("code", "200");
        result.put("message", "success");
        
        Map<String, Object> data = new HashMap<>();
        data.put("logisticsCompany", logisticsCompany);
        data.put("logisticsNo", logisticsNo);
        
        // 模拟物流轨迹数据
        Map<String, String> trace1 = new HashMap<>();
        trace1.put("time", "2024-01-19 10:00:00");
        trace1.put("description", "快递已揽收");
        
        Map<String, String> trace2 = new HashMap<>();
        trace2.put("time", "2024-01-19 12:00:00");
        trace2.put("description", "快递已发出");
        
        Map<String, String> trace3 = new HashMap<>();
        trace3.put("time", "2024-01-19 18:00:00");
        trace3.put("description", "快递已到达中转站");
        
        Map<String, String> trace4 = new HashMap<>();
        trace4.put("time", "2024-01-20 08:00:00");
        trace4.put("description", "快递已到达目的地");
        
        Map<String, String> trace5 = new HashMap<>();
        trace5.put("time", "2024-01-20 10:00:00");
        trace5.put("description", "快递正在派送中");
        
        Map<String, String> trace6 = new HashMap<>();
        trace6.put("time", "2024-01-20 12:00:00");
        trace6.put("description", "快递已签收");
        
        java.util.List<Map<String, String>> traces = new java.util.ArrayList<>();
        traces.add(trace6);
        traces.add(trace5);
        traces.add(trace4);
        traces.add(trace3);
        traces.add(trace2);
        traces.add(trace1);
        
        data.put("traces", traces);
        result.put("data", data);
        
        return result;
    }

    /**
     * 获取物流公司列表
     * @return 物流公司列表
     */
    @Override
    public Map<String, String> getLogisticsCompanies() {
        // 模拟物流公司列表，实际项目中可能需要从配置或数据库中获取
        Map<String, String> companies = new HashMap<>();
        companies.put("SF", "顺丰速运");
        companies.put("YT", "圆通速递");
        companies.put("YD", "韵达快递");
        companies.put("ZT", "中通快递");
        companies.put("ST", "申通快递");
        companies.put("EMS", "EMS快递");
        companies.put("JD", "京东物流");
        companies.put("TT", "天天快递");
        
        return companies;
    }

}
