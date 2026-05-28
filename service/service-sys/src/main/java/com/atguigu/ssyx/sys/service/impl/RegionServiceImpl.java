package com.atguigu.ssyx.sys.service.impl;


import com.atguigu.ssyx.common.model.sys.Region;
import com.atguigu.ssyx.sys.mapper.RegionMapper;
import com.atguigu.ssyx.sys.service.RegionService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 地区表 服务实现类
 * </p>
 *
 * @author waihaha
 * @since 2025-10-07
 */
@Service
public class RegionServiceImpl extends ServiceImpl<RegionMapper, Region> implements RegionService {
    @Resource
    RegionMapper regionMapper;

    @Override
    public List<Region> findRegionByKey(String keyword) {
        LambdaQueryWrapper<Region> regionLambdaQueryWrapper = new LambdaQueryWrapper<>();
        regionLambdaQueryWrapper.like(Region::getName,keyword);
        List<Region> regions = regionMapper.selectList(regionLambdaQueryWrapper);
        return  regions;
    }
}
