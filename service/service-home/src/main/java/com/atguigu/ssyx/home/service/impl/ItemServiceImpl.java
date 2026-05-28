package com.atguigu.ssyx.home.service.impl;

import com.atguigu.ssyx.client.ProductFeignClient;
import com.atguigu.ssyx.client.activityFeignClient;
import com.atguigu.ssyx.client.searchFeignClient;
import com.atguigu.ssyx.common.vo.product.SkuInfoVo;
import com.atguigu.ssyx.home.service.ItemService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * ClassName: ItemServiceImpl
 * Description:
 *
 * @Author waihaha
 * @Create 2025/11/12 8:50
 * @Version 1.0
 */
@Service
public class ItemServiceImpl implements ItemService {
    @Resource
    ThreadPoolExecutor threadPoolExecutor;
    @Resource
    ProductFeignClient productFeignClient;
    @Resource
    searchFeignClient searchFeignClient;
    @Resource
    activityFeignClient activityFeignClient;
    @Override
    public Map<String, Object> item(Long skuId, Long userId) {
        HashMap<String, Object> result = new HashMap<>();
        //远程调用获取skuinfoVo的信息
        CompletableFuture SkuInfocompletableFuture=CompletableFuture.supplyAsync(()->{
            SkuInfoVo skuInfoVo=productFeignClient.getSkuInfoVo(skuId);
            result.put("skuInfoVo",skuInfoVo);
            return skuInfoVo;
        },threadPoolExecutor);
        //远程调用获取优惠券信息
        CompletableFuture CouponCompletableFuture=CompletableFuture.runAsync(()->{
           Map<String,Object>activityMap=activityFeignClient.findActivityAndCoupon(skuId,userId);
           result.putAll(activityMap);
        },threadPoolExecutor);
        //远程调用将热度+1
        CompletableFuture HotcompletableFuture=CompletableFuture.runAsync(()->{
        searchFeignClient.incrHotScore(skuId);
        },threadPoolExecutor);
        CompletableFuture.allOf(SkuInfocompletableFuture,
                                CouponCompletableFuture,
                                HotcompletableFuture).join();
        return result;
    }
}
