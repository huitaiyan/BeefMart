package com.yuanhaoran.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yuanhaoran.entity.SystemConfig;
import com.yuanhaoran.mapper.SystemConfigMapper;
import com.yuanhaoran.service.SystemConfigService;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统配置 Service 实现
 */
@Service
public class SystemConfigServiceImpl extends ServiceImpl<SystemConfigMapper, SystemConfig> implements SystemConfigService {

    @Override
    public String getValue(String key) {
        if (key == null || key.isEmpty()) return null;
        SystemConfig c = lambdaQuery().eq(SystemConfig::getConfigKey, key).one();
        return c != null ? c.getConfigValue() : null;
    }

    @Override
    public void setValue(String key, String value, String description) {
        if (key == null || key.isEmpty()) return;
        SystemConfig c = lambdaQuery().eq(SystemConfig::getConfigKey, key).one();
        String v = value != null ? value : "";
        if (c != null) {
            c.setConfigValue(v);
            if (description != null) c.setDescription(description);
            c.setUpdateTime(new Date());
            updateById(c);
        } else {
            c = new SystemConfig();
            c.setConfigKey(key);
            c.setConfigValue(v);
            c.setDescription(description);
            c.setCreateTime(new Date());
            c.setUpdateTime(new Date());
            save(c);
        }
    }

    @Override
    public Map<String, String> getByKeys(String... keys) {
        Map<String, String> out = new HashMap<>();
        if (keys == null || keys.length == 0) return out;
        List<SystemConfig> list = lambdaQuery().in(SystemConfig::getConfigKey, java.util.Arrays.asList(keys)).list();
        for (SystemConfig c : list) {
            if (c.getConfigKey() != null) out.put(c.getConfigKey(), c.getConfigValue());
        }
        for (String k : keys) {
            if (k != null && !out.containsKey(k)) out.put(k, "");
        }
        return out;
    }

    @Override
    public void setBatch(Map<String, String> map) {
        if (map == null || map.isEmpty()) return;
        for (Map.Entry<String, String> e : map.entrySet()) {
            setValue(e.getKey(), e.getValue(), null);
        }
    }
}
