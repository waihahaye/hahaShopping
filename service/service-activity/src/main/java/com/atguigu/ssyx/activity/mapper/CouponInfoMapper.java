package com.atguigu.ssyx.activity.mapper;


import com.atguigu.ssyx.common.model.activity.CouponInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.yaml.snakeyaml.events.Event;

import java.util.List;

/**
 * <p>
 * 优惠券信息 Mapper 接口
 * </p>
 *
 * @author waihaha
 * @since 2025-10-14
 */
public interface CouponInfoMapper extends BaseMapper<CouponInfo> {

    List<CouponInfo> findCouponInfo(@Param("skuId") Long id,@Param("categoryId") Long categoryId, @Param("userId") Long userId);

    List<CouponInfo> selectCartCouponInfoList(@Param("userId") Long userId);
}
