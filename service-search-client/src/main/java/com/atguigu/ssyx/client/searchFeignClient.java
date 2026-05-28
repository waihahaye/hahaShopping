package com.atguigu.ssyx.client;

import com.atguigu.ssyx.common.model.search.SkuEs;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * ClassName: searchFeignClient
 * Description:
 *
 * @Author waihaha
 * @Create 2025/10/30 12:52
 * @Version 1.0
 */
@FeignClient(value = "service-search")
public interface searchFeignClient {
    @GetMapping("api/search/sku/inner/findHotSkuList")
    public List<SkuEs> findHotSkuList();
    @GetMapping("api/search/sku/inner/incrHotScore/{skuId}")
    public Boolean incrHotScore(@PathVariable("skuId") Long skuId);
}
