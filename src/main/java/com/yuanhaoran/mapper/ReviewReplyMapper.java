package com.yuanhaoran.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yuanhaoran.entity.ReviewReply;
import com.yuanhaoran.vo.ReviewVO;
import java.util.List;

/**
 * 评价回复Mapper
 */
public interface ReviewReplyMapper extends BaseMapper<ReviewReply> {
    
    /**
     * 根据评价ID查询回复列表
     * @param reviewId 评价ID
     * @return 回复列表
     */
    List<ReviewVO.ReviewReplyVO> selectRepliesByReviewId(Long reviewId);
}