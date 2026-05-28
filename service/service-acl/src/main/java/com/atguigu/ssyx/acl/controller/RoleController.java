package com.atguigu.ssyx.acl.controller;

import com.atguigu.ssyx.acl.service.RoleService;
import com.atguigu.ssyx.common.model.acl.Role;
import com.atguigu.ssyx.common.result.Result;
import com.atguigu.ssyx.common.vo.acl.RoleQueryVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * ClassName: RoleController
 * Description:
 *
 * @Author waihaha
 * @Create 2025/9/26 15:41
 * @Version 1.0
 */
@RestController
@RequestMapping("/admin/acl/role")
@Api(tags = "角色管理")
public class RoleController {
    @Resource
    RoleService roleService;

    @GetMapping("{current}/{limit}")
    @ApiOperation("查询角色接口")
    public Result pageList(@ApiParam(name = "page", value = "当前页码", required = true) @PathVariable Long current
                , @ApiParam(name = "limit", value = "每页记录数", required = true)@PathVariable Long limit,
                           @ApiParam(name = "roleQueryVo", value = "查询对象", required = false) RoleQueryVo roleQueryVo) {
        Page<Role> pageParam = new Page<>(current, limit);
       IPage<Role>page= roleService.selectpage(pageParam,roleQueryVo);
       return Result.ok(page);
    }
    @ApiOperation("根据id查询角色详情")
    @GetMapping("get/{id}")
    public Result getById(@PathVariable long id){
        Role role = roleService.getById(id);
        return Result.ok(role);
    }
    @ApiOperation("保存一个角色")
    @PostMapping("save")
    public Result save(@RequestBody Role role){
        boolean b = roleService.save(role);
        if(b){
            return Result.ok(null);
        }
        else return Result.fail(null);
    }
    @ApiOperation("更新一个角色")
    @PutMapping("update")
    public Result updataRole(@RequestBody Role role){
        boolean b = roleService.updateById(role);
        if(b){
            return Result.ok(null);
        }
        else return Result.fail(null);
    }
    @ApiOperation("删除一个角色")
    @DeleteMapping("remove/{id}")
    public Result removeById(@PathVariable long id){
        boolean b = roleService.removeById(id);
        if(b){
            return Result.ok(null);
        }
        else return Result.fail(null);
    }
    @ApiOperation("批量删除角色")
    @DeleteMapping("batchRemove")
    public Result batchRemove(@RequestBody List<Long> list){
        boolean b = roleService.removeByIds(list);
        if(b){
            return Result.ok(null);
        }
        else return Result.fail(null);
    }
    }

