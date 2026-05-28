package com.atguigu.ssyx.cart.service.Impl;

import com.atguigu.ssyx.cart.service.CartInfoService;
import com.atguigu.ssyx.client.ProductFeignClient;
import com.atguigu.ssyx.common.config.RedisConfig;
import com.atguigu.ssyx.common.constant.RedisConst;
import com.atguigu.ssyx.common.enums.SkuType;
import com.atguigu.ssyx.common.exception.SsyxException;
import com.atguigu.ssyx.common.model.activity.ActivitySku;
import com.atguigu.ssyx.common.model.order.CartInfo;
import com.atguigu.ssyx.common.model.product.SkuInfo;
import com.atguigu.ssyx.common.result.ResultCodeEnum;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.BoundHashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * ClassName: CartInfoServiceImpl
 * Description:
 *
 * @Author waihaha
 * @Create 2025/11/18 19:55
 * @Version 1.0
 */
@Service
public class CartInfoServiceImpl implements CartInfoService {
    @Resource
    RedisTemplate redisTemplate;
    @Resource
    ProductFeignClient productFeignClient;

    @Override
    public void addSkuToCart(Long userId, Long skuId, Integer skuNum) {
        String cartId = this.getCartName(userId);
        BoundHashOperations<String, String, CartInfo> boundHashOperations = redisTemplate.boundHashOps(cartId);
        CartInfo cartInfo = null;
        if (boundHashOperations.hasKey(skuId.toString())) {
            //有skuid的话就不用往里面添加keyvalue
            cartInfo = boundHashOperations.get(skuId.toString());
            int currentNum = cartInfo.getSkuNum() + skuNum;
            if (currentNum < 0) {
                return;
            }
            cartInfo.setCurrentBuyNum(currentNum);
            cartInfo.setSkuNum(currentNum);
            if (currentNum > cartInfo.getPerLimit()) {
                throw new SsyxException(ResultCodeEnum.SKU_LIMIT_ERROR);
            }
            cartInfo.setIsChecked(1);
            cartInfo.setUpdateTime(new Date());


        } else {
            skuNum = 1;
            cartInfo = new CartInfo();
            SkuInfo skuInfo = productFeignClient.getSkuInfo(skuId);
            if (skuInfo == null) {
                throw new SsyxException(ResultCodeEnum.DATA_ERROR);
            }
            cartInfo.setSkuId(skuId);
            cartInfo.setCategoryId(skuInfo.getCategoryId());
            cartInfo.setSkuType(skuInfo.getSkuType());
            cartInfo.setIsNewPerson(skuInfo.getIsNewPerson());
            cartInfo.setUserId(userId);
            cartInfo.setCartPrice(skuInfo.getPrice());
            cartInfo.setSkuNum(skuNum);
            cartInfo.setCurrentBuyNum(skuNum);
            cartInfo.setSkuType(SkuType.COMMON.getCode());
            cartInfo.setPerLimit(skuInfo.getPerLimit());
            cartInfo.setImgUrl(skuInfo.getImgUrl());
            cartInfo.setSkuName(skuInfo.getSkuName());
            cartInfo.setWareId(skuInfo.getWareId());
            cartInfo.setIsChecked(1);
            cartInfo.setStatus(1);
            cartInfo.setCreateTime(new Date());
            cartInfo.setUpdateTime(new Date());

        }
        boundHashOperations.put(skuId.toString(), cartInfo);
        redisTemplate.expire(cartId, RedisConst.SKUKEY_TIMEOUT, TimeUnit.SECONDS);
    }

    @Override
    public void deleteCart(Long userId, Long skuId) {
        String cartId = this.getCartName(userId);
        BoundHashOperations<String, String, CartInfo> boundHashOperations = redisTemplate.boundHashOps(cartId);
        if (boundHashOperations.hasKey(skuId.toString())) {
            boundHashOperations.delete(skuId.toString());
        }
    }

    @Override
    public void deleteAllCart(Long userId) {
        String cartId = this.getCartName(userId);
        BoundHashOperations<String, String, CartInfo> boundHashOperations = redisTemplate.boundHashOps(cartId);
        List<CartInfo> cartInfoList = boundHashOperations.values();
        for (CartInfo cartInfo : cartInfoList) {
            boundHashOperations.delete(cartInfo.getSkuId().toString());
        }

    }

    @Override
    public void batchDeleteCart(List<Long> skuIdList, Long userId) {
        String cartId = this.getCartName(userId);
        BoundHashOperations<String, String, CartInfo> boundHashOperations = redisTemplate.boundHashOps(cartId);
        skuIdList.forEach(skuId -> {
            boundHashOperations.delete(skuId.toString());
        });
    }

    @Override
    public List<CartInfo> getCartList(Long userId) {
        String cartId = this.getCartName(userId);
        BoundHashOperations<String, String, CartInfo> boundHashOperations = redisTemplate.boundHashOps(cartId);
        List<CartInfo> cartInfoList = boundHashOperations.values();
        if (!CollectionUtils.isEmpty(cartInfoList)) {
            // 购物车列表显示有顺序：按照商品的更新时间 降序
            cartInfoList.sort(new Comparator<CartInfo>() {
                @Override
                public int compare(CartInfo o1, CartInfo o2) {
                    // str1 = ab str2 = ac;
                    return o2.getCreateTime().compareTo(o1.getCreateTime());
                }
            });
        }
        return cartInfoList;
    }

    @Override
    public void checkCart(Long userId, Long skuId, Integer isChecked) {
        String cartId = this.getCartName(userId);
        BoundHashOperations<String, String, CartInfo> boundHashOperations = redisTemplate.boundHashOps(cartId);
        CartInfo cartInfo = boundHashOperations.get(skuId.toString());
        if (cartInfo != null) {
            cartInfo.setIsChecked(isChecked);
            boundHashOperations.put(skuId.toString(), cartInfo);
        }
        redisTemplate.expire(cartId, RedisConst.SKUKEY_TIMEOUT, TimeUnit.SECONDS);
    }

    @Override
    public void checkAllCart(Long userId, Integer isChecked) {
        String cartKey = this.getCartName(userId);
        BoundHashOperations<String, String, CartInfo> boundHashOps = this.redisTemplate.boundHashOps(cartKey);
        boundHashOps.values().forEach(cartInfo -> {
            cartInfo.setIsChecked(isChecked);
            boundHashOps.put(cartInfo.getSkuId().toString(), cartInfo);
        });

    }

    @Override
    public void batchCheckCart(List<Long> skuIdList, Long userId, Integer isChecked) {
        String cartKey = getCartName(userId);
        //获取缓存对象
        BoundHashOperations<String, String, CartInfo> hashOperations = redisTemplate.boundHashOps(cartKey);
        skuIdList.forEach(skuId -> {
            CartInfo cartInfo = hashOperations.get(skuId.toString());
            cartInfo.setIsChecked(isChecked);
            hashOperations.put(cartInfo.getSkuId().toString(), cartInfo);
        });
        redisTemplate.expire(cartKey, RedisConst.SKUKEY_TIMEOUT, TimeUnit.SECONDS);
    }


    public String getCartName(Long userId) {
        return RedisConst.USER_KEY_PREFIX + userId + RedisConst.USER_CART_KEY_SUFFIX;
    }

    @Override
    public List<CartInfo> getCartCheckedList(Long userId) {
        String cartName = this.getCartName(userId);
        BoundHashOperations<String, String, CartInfo> boundHashOperations = redisTemplate.boundHashOps(cartName);
        List<CartInfo> cartInfoList = boundHashOperations.values();
        List<CartInfo> cartInfos = cartInfoList.stream().filter(cartInfo -> {
            return cartInfo.getIsChecked().intValue() == 1;
        }).collect(Collectors.toList());
        return cartInfos;
    }

    @Override
    public void deleteCartInfo(Long userId) {
        List<CartInfo> cartCheckedList = this.getCartCheckedList(userId);
        List<Long> skuIdList = cartCheckedList.stream().map(item -> item.getSkuId()).collect(Collectors.toList());
        String cartName = this.getCartName(userId);
        BoundHashOperations <String,String,CartInfo>boundHashOperations = redisTemplate.boundHashOps(cartName);
        skuIdList.forEach(skuId->{
            boundHashOperations.delete(skuId.toString());
        });
    }
}
