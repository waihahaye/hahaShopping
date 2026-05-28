package com.atguigu.ssyx.activity.api;

import com.atguigu.ssyx.activity.service.ActivityInfoService;
import com.atguigu.ssyx.activity.service.CouponInfoService;
import com.atguigu.ssyx.common.model.activity.CouponInfo;
import com.atguigu.ssyx.common.model.order.CartInfo;
import com.atguigu.ssyx.common.vo.order.CartInfoVo;
import com.atguigu.ssyx.common.vo.order.OrderConfirmVo;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * ClassName: ActivityInfoApiController
 * Description:
 *
 * @Author waihaha
 * @Create 2025/10/30 16:28
 * @Version 1.0
 */
@RestController
@RequestMapping("/api/activity")
public class ActivityInfoApiController {
    @Resource
    ActivityInfoService activityInfoService;
    @Resource
    CouponInfoService couponInfoService;

    @PostMapping("inner/findActivity")
    public Map<Long, List<String>> findActivity(@RequestBody List<Long> skuIdList) {
        return activityInfoService.search(skuIdList);
    }

    @ApiOperation(value = "根据skuId获取促销与优惠券信息")
    @GetMapping("inner/findActivityAndCoupon/{skuId}/{userId}")
    public Map<String, Object> findActivityAndCoupon(@PathVariable Long skuId, @PathVariable("userId") Long userId) {
        return activityInfoService.findActivityAndCoupon(skuId, userId);
    }

    @ApiOperation(value = "获取购物车满足条件的促销与优惠券信息")
    @PostMapping("inner/findCartActivityAndCoupon/{userId}")
    public OrderConfirmVo findCartActivityAndCoupon(@RequestBody List<CartInfo> cartInfoList, @PathVariable("userId") Long userId) {
        return activityInfoService.findCartActivityAndCoupon(cartInfoList, userId);
    }

    @PostMapping("inner/findCartActivityList")
    List<CartInfoVo> findCartActivityList(@RequestBody List<CartInfo> cartInfoList){
        return activityInfoService.findCartActivityList(cartInfoList);
    }
    @PostMapping("inner/findRangeSkuIdList/{couponId}")
    public CouponInfo findRangeSkuIdList(@RequestBody List<CartInfo> cartInfoList, @PathVariable Long couponId){
        return couponInfoService.findRangeSkuIdList(cartInfoList,couponId);
    }
    @GetMapping("inner/updateCouponIdUserStatus/{couponId}/{userId}/{orderId}")
    public void updateCouponIdUserStatus(@PathVariable Long couponId, @PathVariable Long userId,@PathVariable Long orderId){
        couponInfoService.updateCouponIdUserStatus(couponId,userId,orderId);

    }
}
