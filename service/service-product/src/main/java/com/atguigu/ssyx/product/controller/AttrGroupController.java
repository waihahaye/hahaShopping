package com.atguigu.ssyx.product.controller;


import com.atguigu.ssyx.common.model.product.AttrGroup;
import com.atguigu.ssyx.common.result.Result;
import com.atguigu.ssyx.common.vo.product.AttrGroupQueryVo;
import com.atguigu.ssyx.product.service.AttrGroupService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 属性分组 前端控制器
 * </p>
 *
 * @author waihaha
 * @since 2025-10-09
 */
@RestController
@RequestMapping("/admin/product/attrGroup")

@Api(tags = "属性分组接口")
public class AttrGroupController {
    @Resource
    AttrGroupService attrGroupService;
    @GetMapping("{page}/{limit}")
    @ApiOperation("分页查询属性分组")
    public Result pageList(@PathVariable Long page, @PathVariable Long limit,
                           AttrGroupQueryVo attrGroupQueryVo){
        Page<AttrGroup> attrGroupPage = new Page<>(page,limit);
       IPage iPage= attrGroupService.pageList(attrGroupPage,attrGroupQueryVo);
       return Result.ok(iPage);
    }
    @GetMapping("findAllList")
    @ApiOperation("查询所有属性分组")
    public Result findAllList(){
        List<AttrGroup> list = attrGroupService.findAllList();
        return Result.ok(list);
    }
    @ApiOperation(value = "获取")
    @GetMapping("get/{id}")
    public Result get(@PathVariable Long id) {
        AttrGroup attrGroup = attrGroupService.getById(id);
        return Result.ok(attrGroup);
    }

    @ApiOperation(value = "新增")
    @PostMapping("save")
    public Result save(@RequestBody AttrGroup attrGroup) {
        attrGroupService.save(attrGroup);
        return Result.ok(null);
    }

    @ApiOperation(value = "修改")
    @PutMapping("update")
    public Result updateById(@RequestBody AttrGroup attrGroup) {
        attrGroupService.updateById(attrGroup);
        return Result.ok(null);
    }

    @ApiOperation(value = "删除")
    @DeleteMapping("remove/{id}")
    public Result remove(@PathVariable Long id) {
        attrGroupService.removeById(id);
        return Result.ok(null);
    }

    @ApiOperation(value = "根据id列表删除")
    @DeleteMapping("batchRemove")
    public Result batchRemove(@RequestBody List<Long> idList) {
        attrGroupService.removeByIds(idList);
        return Result.ok(null);
    }
}

