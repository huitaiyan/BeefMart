package com.yuanhaoran.vo;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 商品分类VO
 */
@Data
public class CategoryVO {

    private Long id;

    private String name;

    private Long parentId;

    private Integer level;

    private Integer sort;

    private Date createTime;

    private List<CategoryVO> children;

}