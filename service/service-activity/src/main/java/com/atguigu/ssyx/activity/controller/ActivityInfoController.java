package com.atguigu.ssyx.activity.controller;


import com.atguigu.ssyx.activity.service.ActivityInfoService;
import com.atguigu.ssyx.common.model.activity.ActivityInfo;
import com.atguigu.ssyx.common.model.activity.ActivitySku;
import com.atguigu.ssyx.common.model.product.SkuInfo;
import com.atguigu.ssyx.common.result.Result;
import com.atguigu.ssyx.common.vo.activity.ActivityRuleVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 活动表 前端控制器
 * </p>
 *
 * @author waihaha
 * @since 2025-10-14
 */
@RestController
@RequestMapping("/admin/activity/activityInfo")
@Api("营销活动接口")

public class ActivityInfoController {
    @Resource
    ActivityInfoService activityInfoService;
    @GetMapping("{page}/{limit}")
    @ApiOperation("分页查询")
    public Result pageList(@PathVariable Long page,@PathVariable Long limit){
        Page<ActivityInfo> infoPage = new Page<>(page, limit);
      IPage<ActivityInfo>iPage= activityInfoService.pageList(infoPage);
      return Result.ok(iPage);
    }
    @ApiOperation(value = "获取活动")
    @GetMapping("get/{id}")
    public Result get(@PathVariable Long id) {
        ActivityInfo activityInfo = activityInfoService.getById(id);
        activityInfo.setActivityTypeString(activityInfo.getActivityType().getComment());
        return Result.ok(activityInfo);
    }

    @ApiOperation(value = "新增活动")
    @PostMapping("save")
    public Result save(@RequestBody ActivityInfo activityInfo) {
        activityInfo.setCreateTime(new Date());
        activityInfoService.save(activityInfo);
        return Result.ok(null);
    }

    @ApiOperation(value = "修改活动")
    @PutMapping("update")
    public Result updateById(@RequestBody ActivityInfo activityInfo) {
        activityInfoService.updateById(activityInfo);
        return Result.ok(null);
    }

    @ApiOperation(value = "删除活动")
    @DeleteMapping("remove/{id}")
    public Result remove(@PathVariable Long id) {
        activityInfoService.removeById(id);
        return Result.ok(null);
    }

    @ApiOperation(value="根据id列表删除活动")
    @DeleteMapping("batchRemove")
    public Result batchRemove(@RequestBody List<String> idList){
        activityInfoService.removeByIds(idList);
        return Result.ok(null);
    }
    @ApiOperation("查询活动规则")
    @GetMapping("findActivityRuleList/{id}")
    public Result findActivityRuleList(@PathVariable Long id){
       Map<String,Object>map= activityInfoService.findActivityRuleList(id);
       return Result.ok(map);
    }
    @PostMapping("saveActivityRule")
    public Result saveActivityRule(@RequestBody ActivityRuleVo activityRuleVo){
        activityInfoService.saveActivityRule(activityRuleVo);
        return Result.ok(null);
    }
    @GetMapping("findSkuInfoByKeyword/{keyword}")
    public Result findSkuInfoByKeyword(@PathVariable String keyword){
       List<SkuInfo>skuInfos= activityInfoService.findSkuInfoByKeyword(keyword);
       return Result.ok(skuInfos);
    }
}

