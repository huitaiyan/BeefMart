package com.yuanhaoran.config;

/**
 * 系统配置键常量，供公开配置与管理端配置接口统一使用。
 */
public final class SystemConfigKeys {

    private SystemConfigKeys() {}

    /** 基本信息配置键 */
    public static final String[] BASIC = {
        "site_name", "site_description", "service_phone", "service_wechat",
        "global_notice", "global_notice_enabled", "icp_no", "police_no"
    };

    /** 首页界面配置键 */
    public static final String[] HOME = {
        "home_notice", "home_recommend_ids"
    };
}
