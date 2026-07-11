package com.yuanhaoran.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yuanhaoran.entity.SystemConfig;

import java.util.Map;

/**
 * 系统配置 Service
 */
public interface SystemConfigService extends IService<SystemConfig> {

    String getValue(String key);

    void setValue(String key, String value, String description);

    Map<String, String> getByKeys(String... keys);

    void setBatch(Map<String, String> map);
}
