package com.atguigu.ssyx.product.service.impl;


import com.atguigu.ssyx.common.model.product.Category;
import com.atguigu.ssyx.common.vo.product.CategoryQueryVo;
import com.atguigu.ssyx.product.mapper.CategoryMapper;
import com.atguigu.ssyx.product.service.CategoryService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 商品三级分类 服务实现类
 * </p>
 *
 * @author waihaha
 * @since 2025-10-09
 */
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {
    @Resource
    CategoryMapper categoryMapper;
    @Resource
    CategoryService categoryService;

        @Override
        public IPage<Category> selectPage(Page<Category> pageParam, CategoryQueryVo categoryQueryVo) {
            String name = categoryQueryVo.getName();
            LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
            if(!StringUtils.isEmpty(name)) {
                queryWrapper.like(Category::getName,name);
            }
            IPage<Category> categoryPage = baseMapper.selectPage(pageParam, queryWrapper);
            return categoryPage;
        }

    @Override
    public List<Category> findCategoryList(List<Long> categoryIdList) {
       return categoryService.listByIds(categoryIdList);
    }

}

