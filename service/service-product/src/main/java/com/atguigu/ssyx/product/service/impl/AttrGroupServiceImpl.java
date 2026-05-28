package com.atguigu.ssyx.product.service.impl;


import com.atguigu.ssyx.common.model.product.AttrGroup;
import com.atguigu.ssyx.common.vo.product.AttrGroupQueryVo;
import com.atguigu.ssyx.product.mapper.AttrGroupMapper;
import com.atguigu.ssyx.product.service.AttrGroupService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 属性分组 服务实现类
 * </p>
 *
 * @author waihaha
 * @since 2025-10-09
 */
@Service
public class AttrGroupServiceImpl extends ServiceImpl<AttrGroupMapper, AttrGroup> implements AttrGroupService {

    @Resource
    AttrGroupMapper mapper;
    @Override
    public IPage pageList(Page<AttrGroup> attrGroupPage, AttrGroupQueryVo attrGroupQueryVo) {

        LambdaQueryWrapper<AttrGroup> wrapper = new LambdaQueryWrapper<>();
        if(!StringUtils.isEmpty(attrGroupQueryVo.getName())){
            wrapper.like(AttrGroup::getName,attrGroupQueryVo.getName());
        }
        IPage<AttrGroup> page = mapper.selectPage(attrGroupPage, wrapper);
        return page;
    }

    @Override
    public List<AttrGroup> findAllList() {
        QueryWrapper<AttrGroup> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("id");
        List<AttrGroup> attrGroups = mapper.selectList(wrapper);
        return attrGroups;
    }
}
