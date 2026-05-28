package com.atguigu.ssyx.activity.mapper;


import com.atguigu.ssyx.common.model.activity.ActivityInfo;
import com.atguigu.ssyx.common.model.activity.ActivityRule;
import com.atguigu.ssyx.common.model.activity.ActivitySku;
import com.atguigu.ssyx.common.model.product.SkuInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 活动表 Mapper 接口
 * </p>
 *
 * @author waihaha
 * @since 2025-10-14
 */
public interface ActivityInfoMapper extends BaseMapper<ActivityInfo> {

    List<Long> findSkuInfoByKeyword(@Param("list") List<Long> list);

    List<ActivityRule> findActivityRule(@Param("skuId") Long skuId);

    List<ActivitySku> findActivitySku(List<Long> skuIdList);
}
