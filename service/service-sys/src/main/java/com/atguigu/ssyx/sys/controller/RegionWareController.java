package com.atguigu.ssyx.sys.controller;


import com.atguigu.ssyx.common.model.sys.RegionWare;
import com.atguigu.ssyx.common.result.Result;
import com.atguigu.ssyx.common.vo.sys.RegionWareQueryVo;
import com.atguigu.ssyx.sys.service.RegionWareService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * <p>
 * 城市仓库关联表 前端控制器
 * </p>
 *
 * @author waihaha
 * @since 2025-10-07
 */
@RestController
@RequestMapping("/admin/sys/regionWare")
@Api(tags = "开通区域接口")
public class RegionWareController {
    @Resource
    RegionWareService regionWareService;
    @ApiOperation("查询开通区域列表")
    @GetMapping("{page}/{limit}")
    public Result PageList(@PathVariable Long page, @PathVariable Long limit, RegionWareQueryVo regionWareQueryVo){
        Page<RegionWare> pageware = new Page<>(page,limit);
      IPage<RegionWare>iPage= regionWareService.SelectAll(pageware,regionWareQueryVo);
      return Result.ok(iPage);
    }
    @ApiOperation("保存一个开通仓库")
    @PostMapping("save")
    public Result save(@RequestBody RegionWare regionWare){
        regionWareService.saveRegionWare(regionWare);
        return Result.ok(null);
    }
    @ApiOperation(value = "删除")
    @DeleteMapping("remove/{id}")
    public Result remove(@PathVariable Long id) {
        regionWareService.removeById(id);
        return Result.ok(null);
    }
    @ApiOperation(value = "取消开通区域")
    @PostMapping("updateStatus/{id}/{status}")
    public Result updateStatus(@PathVariable Long id,@PathVariable Integer status) {
        regionWareService.updateStatus(id, status);
        return Result.ok(null);
    }
}

