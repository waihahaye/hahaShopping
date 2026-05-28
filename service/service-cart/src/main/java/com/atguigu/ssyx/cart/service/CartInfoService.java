package com.atguigu.ssyx.cart.service;

import com.atguigu.ssyx.common.model.order.CartInfo;

import java.util.List;

/**
 * ClassName: CartInfoService
 * Description:
 *
 * @Author waihaha
 * @Create 2025/11/18 19:55
 * @Version 1.0
 */
public interface CartInfoService {
    void addSkuToCart(Long userId, Long skuId, Integer skuNum);

    void deleteCart(Long userId, Long skuId);

    void deleteAllCart(Long userId);

    void batchDeleteCart(List<Long> skuIdList, Long userId);

    List<CartInfo> getCartList(Long userId);

    void checkCart(Long userId, Long skuId, Integer isChecked);

    void checkAllCart(Long userId, Integer isChecked);

    void batchCheckCart(List<Long> skuIdList, Long userId, Integer isChecked);

    List<CartInfo> getCartCheckedList(Long userId);

    void deleteCartInfo(Long userId);
}
