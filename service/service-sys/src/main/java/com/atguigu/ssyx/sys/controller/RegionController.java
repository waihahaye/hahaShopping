package com.atguigu.ssyx.sys.controller;


import com.atguigu.ssyx.common.model.sys.Region;
import com.atguigu.ssyx.common.result.Result;
import com.atguigu.ssyx.sys.service.RegionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 地区表 前端控制器
 * </p>
 *
 * @author waihaha
 * @since 2025-10-07
 */
@RestController
@RequestMapping("/admin/sys/region")
@Api(tags = "区域接口管理")

public class RegionController {
    @Resource
     RegionService regionService;
    @ApiOperation("根据关键字获取区域信息")
    @GetMapping("findRegionByKeyword/{keyword}")
    public Result findRegionByKey(@PathVariable String keyword){
        List<Region>region= regionService.findRegionByKey(keyword);
           return Result.ok(region);
    }
}

