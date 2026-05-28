package com.atguigu.ssyx.search.controller;

import com.atguigu.ssyx.common.model.search.SkuEs;
import com.atguigu.ssyx.common.result.Result;
import com.atguigu.ssyx.common.vo.search.SkuEsQueryVo;
import com.atguigu.ssyx.search.service.SkuService;
import io.swagger.annotations.ApiOperation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * ClassName: SkuapiController
 * Description:
 *
 * @Author waihaha
 * @Create 2025/10/13 15:47
 * @Version 1.0
 */
@RestController
@RequestMapping("api/search/sku")
public class SkuApiController {
    @Resource
    SkuService skuService;

    //查询分类商品

    @GetMapping("{page}/{limit}")
    public Result listSku(@PathVariable Integer page, @PathVariable Integer limit, SkuEsQueryVo skuEsQueryVo) {
        Pageable pageable= PageRequest.of(0,10);
       Page<SkuEs>skuEsPage= skuService.search(pageable,skuEsQueryVo);
       return Result.ok(skuEsPage);
    }

    @ApiOperation(value = "上架商品")
    @GetMapping("inner/upperSku/{skuId}")
    public Result upperGoods(@PathVariable("skuId") Long skuId) {
        skuService.upperSku(skuId);
        return Result.ok(null);
    }

    @ApiOperation(value = "下架商品")
    @GetMapping("inner/lowerSku/{skuId}")
    public Result lowerGoods(@PathVariable("skuId") Long skuId) {
        skuService.lowerSku(skuId);
        return Result.ok(null);
    }

    @ApiOperation(value = "获取爆品商品")
    @GetMapping("inner/findHotSkuList")
    public List<SkuEs> findHotSkuList() {
        return skuService.findHotSkuList();
    }

    @ApiOperation(value = "更新商品incrHotScore")
    @GetMapping("inner/incrHotScore/{skuId}")
    public Boolean incrHotScore(@PathVariable("skuId") Long skuId) {
        // 调用服务层
        skuService.incrHotScore(skuId);
        return true;
    }
}
