package com.atguigu.ssyx.client;

import com.atguigu.ssyx.common.model.order.CartInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * ClassName: cartFeginClient
 * Description:
 *
 * @Author waihaha
 * @Create 2025/11/26 9:00
 * @Version 1.0
 */
@FeignClient(value = "service-cart")
public interface cartFeignClient {

    @GetMapping("/api/cart/inner/getCartCheckedList/{userId}")
    List<CartInfo> getCartCheckedList(@PathVariable("userId") Long userId);
}
