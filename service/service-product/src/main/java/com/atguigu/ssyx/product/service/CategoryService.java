package com.atguigu.ssyx.product.service;


import com.atguigu.ssyx.common.model.product.Category;
import com.atguigu.ssyx.common.vo.product.CategoryQueryVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 商品三级分类 服务类
 * </p>
 *
 * @author waihaha
 * @since 2025-10-09
 */
public interface CategoryService extends IService<Category> {

    IPage<Category> selectPage(Page<Category> pageParam, CategoryQueryVo categoryQueryVo);

    List<Category> findCategoryList(List<Long> categoryIdList);
}
