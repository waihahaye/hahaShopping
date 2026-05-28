package com.atguigu.ssyx.client;

import com.atguigu.ssyx.common.model.order.OrderInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * ClassName: orderFeignClient
 * Description:
 *
 * @Author waihaha
 * @Create 2025/12/22 11:39
 * @Version 1.0
 */
@FeignClient(value = "service-order")
public interface orderFeignClient {
    @GetMapping("/api/order/inner/getOrderInfo/{orderNo}")
    public OrderInfo getOrderInfo(@PathVariable String orderNo);
}
