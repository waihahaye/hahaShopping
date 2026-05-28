package com.atguigu.ssyx.search.service.Impl;

import com.atguigu.ssyx.client.ProductFeignClient;
import com.atguigu.ssyx.client.activityFeignClient;
import com.atguigu.ssyx.common.auth.AuthContextHolder;
import com.atguigu.ssyx.common.enums.SkuType;
import com.atguigu.ssyx.common.model.product.Category;
import com.atguigu.ssyx.common.model.product.SkuInfo;
import com.atguigu.ssyx.common.model.search.SkuEs;
import com.atguigu.ssyx.common.vo.search.SkuEsQueryVo;
import com.atguigu.ssyx.search.repository.SkuRepositorty;
import com.atguigu.ssyx.search.service.SkuService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * ClassName: SkuServiceImpl
 * Description:
 *
 * @Author waihaha
 * @Create 2025/10/13 15:49
 * @Version 1.0
 */
@Service
public class SkuServiceImpl implements SkuService {
    @Resource
    ProductFeignClient productFeignClient;
    @Resource
    SkuRepositorty skuRepositorty;
    @Resource
    activityFeignClient activityFeignClient;
    @Resource
    RedisTemplate redisTemplate;
    @Override
    public void upperSku(Long skuId) {
        SkuEs skuEs = new SkuEs();
        SkuInfo skuInfo = productFeignClient.getSkuInfo(skuId);
        if(skuInfo==null){
            return;
        }
        Category category = productFeignClient.getCategory(skuInfo.getCategoryId());
        if (category != null) {
            skuEs.setCategoryId(category.getId());
            skuEs.setCategoryName(category.getName());
        }
        skuEs.setId(skuInfo.getId());
        skuEs.setKeyword(skuInfo.getSkuName()+","+skuEs.getCategoryName());
        skuEs.setWareId(skuInfo.getWareId());
        skuEs.setIsNewPerson(skuInfo.getIsNewPerson());
        skuEs.setImgUrl(skuInfo.getImgUrl());
        skuEs.setTitle(skuInfo.getSkuName());
        if(skuInfo.getSkuType() == SkuType.COMMON.getCode()) {
            skuEs.setSkuType(0);
            skuEs.setPrice(skuInfo.getPrice().doubleValue());
            skuEs.setStock(skuInfo.getStock());
            skuEs.setSale(skuInfo.getSale());
            skuEs.setPerLimit(skuInfo.getPerLimit());
        }
        skuRepositorty.save(skuEs);
    }

    @Override
    public void lowerSku(Long skuId) {
    skuRepositorty.deleteById(skuId);
    }

    @Override
    public List<SkuEs> findHotSkuList() {
       Pageable pageable = PageRequest.of(0,10);
       Page<SkuEs>page= skuRepositorty.findByOrderByHotScoreDesc(pageable);
        List<SkuEs> content = page.getContent();
        return content;
    }

    @Override
    public Page<SkuEs> search(Pageable pageable, SkuEsQueryVo skuEsQueryVo) {
       skuEsQueryVo.setWareId(AuthContextHolder.getWareId());
       Page<SkuEs>page=null;
       if(!StringUtils.isEmpty(skuEsQueryVo.getKeyword())){
           page=skuRepositorty.findByKeywordAndWareId(skuEsQueryVo.getKeyword(),skuEsQueryVo.getWareId(),pageable);
       }else {
           page=skuRepositorty.findByCategoryIdAndWareId(skuEsQueryVo.getCategoryId(),skuEsQueryVo.getWareId(),pageable);
       }

       //查询商品对应规则列表
        List<SkuEs> skuEsList = page.getContent();
       if(!CollectionUtils.isEmpty(skuEsList)){
        List<Long> skuIdList = skuEsList.stream().map(item -> item.getId()).collect(Collectors.toList());
           Map<Long,List<String>>map=activityFeignClient.findActivity(skuIdList);
           if(map!=null){
               skuEsList.forEach(
                       skuEs -> {
                           skuEs.setRuleList(map.get(skuEs.getId()));
                       }
               );
           }
       }
        return page;
    }

    @Override
    public void incrHotScore(Long skuId) {
        String key="hotScore";
        Double HotScore = redisTemplate.opsForZSet().incrementScore(key, "skuId" + skuId, 1L);
        if(HotScore%10==0){
            Optional<SkuEs> optional = skuRepositorty.findById(skuId);
            SkuEs skuEs = optional.get();
            skuEs.setHotScore(Math.round(HotScore));
            skuRepositorty.save(skuEs);
        }

    }
}
