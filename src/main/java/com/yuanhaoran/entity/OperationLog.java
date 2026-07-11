package com.yuanhaoran.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 操作日志实体
 */
@Data
@TableName("operation_log")
public class OperationLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 操作人ID */
    private Long userId;

    /** 操作人用户名 */
    private String username;

    /** 操作模块 */
    private String module;

    /** 操作描述 */
    private String description;

    /** 请求方法（类名.方法名） */
    private String method;

    /** 请求参数 */
    private String params;

    /** 响应结果 */
    private String result;

    /** 请求IP */
    private String ip;

    /** 耗时（毫秒） */
    private Long costTime;

    /** 状态：0-失败，1-成功 */
    private Integer status;

    /** 错误信息 */
    private String errorMsg;

    /** 创建时间 */
    private Date createTime;
}
