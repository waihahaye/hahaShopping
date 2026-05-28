package com.atguigu.ssyx.activity.service;


import com.atguigu.ssyx.common.model.activity.ActivityInfo;
import com.atguigu.ssyx.common.model.activity.ActivityRule;
import com.atguigu.ssyx.common.model.order.CartInfo;
import com.atguigu.ssyx.common.model.product.SkuInfo;
import com.atguigu.ssyx.common.vo.activity.ActivityRuleVo;
import com.atguigu.ssyx.common.vo.order.CartInfoVo;
import com.atguigu.ssyx.common.vo.order.OrderConfirmVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 活动表 服务类
 * </p>
 *
 * @author waihaha
 * @since 2025-10-14
 */
public interface ActivityInfoService extends IService<ActivityInfo> {

    IPage<ActivityInfo> pageList(Page<ActivityInfo> infoPage);

    Map<String, Object> findActivityRuleList(Long id);

    void saveActivityRule(ActivityRuleVo activityRuleVo);

    List<SkuInfo> findSkuInfoByKeyword(String keyword);

    Map<Long, List<String>> search(List<Long> skuIdList);

    Map<String, Object> findActivityAndCoupon(Long skuId, Long userId);

    List<ActivityRule> findActivityRule(Long skuId);

    OrderConfirmVo findCartActivityAndCoupon(List<CartInfo> cartInfoList, Long userId);

    List<CartInfoVo> findCartActivityList(List<CartInfo> cartInfoList);
}
