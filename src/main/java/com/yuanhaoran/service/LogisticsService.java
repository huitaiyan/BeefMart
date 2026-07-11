package com.yuanhaoran.service;

import java.util.Map;

/**
 * 物流服务接口
 */
public interface LogisticsService {

    /**
     * 查询物流轨迹
     * @param logisticsCompany 物流公司
     * @param logisticsNo 物流单号
     * @return 物流轨迹信息
     */
    Map<String, Object> queryLogisticsTrace(String logisticsCompany, String logisticsNo);

    /**
     * 获取物流公司列表
     * @return 物流公司列表
     */
    Map<String, String> getLogisticsCompanies();

}