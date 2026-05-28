package com.atguigu.ssyx.activity.service;


import com.atguigu.ssyx.common.model.activity.CouponInfo;
import com.atguigu.ssyx.common.model.activity.CouponRange;
import com.atguigu.ssyx.common.model.order.CartInfo;
import com.atguigu.ssyx.common.vo.activity.CouponRuleVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 优惠券信息 服务类
 * </p>
 *
 * @author waihaha
 * @since 2025-10-14
 */
public interface CouponInfoService extends IService<CouponInfo> {

     List<CouponInfo> findCouponInfo(Long skuId, Long userId);


    IPage<CouponInfo> selectPage(Page<CouponInfo> pageParam);

    CouponInfo getCouponInfo(String id);

    Map<String,Object> findCouponRuleList(Long id);

    void saveCouponRule(CouponRuleVo couponRuleVo);

    List<CouponInfo> findCartCouponInfo(List<CartInfo> cartInfoList, Long userId);

    Map<Long, List<Long>> findCouponIdToSkuIdMap(List<CartInfo> cartInfoList, List<CouponRange> couponRangeList);

    CouponInfo findRangeSkuIdList(List<CartInfo> cartInfoList, Long couponId);

    void updateCouponIdUserStatus(Long couponId, Long userId, Long orderId);
}
