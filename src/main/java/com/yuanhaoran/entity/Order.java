package com.yuanhaoran.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单实体类
 */
@Data
@TableName("`order`")
public class Order implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;

    private Long userId;

    private BigDecimal totalAmount;

    private BigDecimal actualAmount;

    private Integer status;

    private String paymentMethod;

    private Date paymentTime;

    private Long shippingAddressId;

    private String logisticsCompany;

    private String logisticsNo;

    /** 快递站/网点 */
    private String expressStation;

    /** 发货人姓名 */
    private String shipperName;

    /** 发货人电话 */
    private String shipperPhone;

    /** 发货人地址 */
    private String shipperAddress;

    private String consignee;

    private String consigneePhone;

    private String consigneeAddress;

    private Long couponId;

    private String remark;

    private Date createTime;

    private Date updateTime;

    /** 用户侧删除：1=已删除，用户列表不展示，管理员仍可见 */
    private Integer userDeleted;

}