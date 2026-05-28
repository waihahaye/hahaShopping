package com.atguigu.ssyx.home.service.impl;

import com.atguigu.ssyx.client.ProductFeignClient;
import com.atguigu.ssyx.client.UserFeignClient;
import com.atguigu.ssyx.client.searchFeignClient;
import com.atguigu.ssyx.common.model.product.Category;
import com.atguigu.ssyx.common.model.product.SkuInfo;
import com.atguigu.ssyx.common.model.search.SkuEs;
import com.atguigu.ssyx.common.vo.user.LeaderAddressVo;
import com.atguigu.ssyx.home.service.homeService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ClassName: homeServiceImpl
 * Description:
 *
 * @Author waihaha
 * @Create 2025/10/29 11:00
 * @Version 1.0
 */
@Service
public class homeServiceImpl implements homeService {
    @Resource
    UserFeignClient userFeignClient;
    @Resource
    ProductFeignClient productFeignClient;
    @Resource
   searchFeignClient searchFeignClient;

    @Override
    public Map<String, Object> index(Long userId) {
        Map<String, Object> result = new HashMap<>();
        LeaderAddressVo userAddressByUserId = userFeignClient.getUserAddressByUserId(userId);
        result.put("leaderAddressVo", userAddressByUserId);

        List<Category> allCategoryList = productFeignClient.findAllCategoryList();
        result.put("categoryList", allCategoryList);

        List<SkuInfo> newPersonSkuInfoList = productFeignClient.findNewPersonSkuInfoList();
        result.put("newPersonSkuInfoList", newPersonSkuInfoList);

        List<SkuEs> hotSkuList = searchFeignClient.findHotSkuList();
        result.put("hotSkuList", hotSkuList);
        return result;
    }
}
