package com.atguigu.ssyx.client;

import com.atguigu.ssyx.common.model.activity.CouponInfo;
import com.atguigu.ssyx.common.model.order.CartInfo;
import com.atguigu.ssyx.common.vo.order.CartInfoVo;
import com.atguigu.ssyx.common.vo.order.OrderConfirmVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * ClassName: activityFeignClient
 * Description:
 *
 * @Author waihaha
 * @Create 2025/10/30 16:52
 * @Version 1.0
 */
@FeignClient(value = "service-activity")
public interface activityFeignClient {
    @PostMapping("/api/activity/inner/findActivity")
    public Map<Long, List<String>> findActivity(@RequestBody List<Long> skuIdList);

    @GetMapping("/api/activity/inner/findActivityAndCoupon/{skuId}/{userId}")
    public Map<String, Object> findActivityAndCoupon(@PathVariable Long skuId, @PathVariable("userId") Long userId);

    @PostMapping("/api/activity/inner/findCartActivityAndCoupon/{userId}")
    public OrderConfirmVo findCartActivityAndCoupon(@RequestBody List<CartInfo> cartInfoList, @PathVariable("userId") Long userId);

    @PostMapping("/api/activity/inner/findCartActivityList")
    List<CartInfoVo> findCartActivityList(@RequestBody List<CartInfo> cartInfoList);

    @PostMapping("/api/activity/inner/findRangeSkuIdList/{couponId}")
    public CouponInfo findRangeSkuIdList(@RequestBody List<CartInfo> cartInfoList, @PathVariable Long couponId);

    @GetMapping("/api/activity/inner/updateCouponIdUserStatus/{couponId}/{userId}/{orderId}")
    public void updateCouponIdUserStatus(@PathVariable Long couponId, @PathVariable Long userId,@PathVariable Long orderId);
}
