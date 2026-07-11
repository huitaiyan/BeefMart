package com.yuanhaoran.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yuanhaoran.entity.Product;
import com.yuanhaoran.mapper.ProductMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Slf4j
@Service
public class ProductSearchService {

    @Autowired
    private ProductMapper productMapper;

    public IPage<Product> search(String keyword, int page, int size) {
        Page<Product> pageObj = new Page<>(page, size);
        QueryWrapper<Product> qw = new QueryWrapper<>();
        qw.eq("status", 1);
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim();
            qw.and(w -> w.like("name", kw).or().like("description", kw)
                    .or().like("part", kw).or().like("grade", kw));
        }
        qw.orderByDesc("create_time");
        return productMapper.selectPage(pageObj, qw);
    }

    /** ES 需要 docker-compose 启动后手动开启 */
    public boolean isElasticsearchAvailable() {
        return false;
    }
}
