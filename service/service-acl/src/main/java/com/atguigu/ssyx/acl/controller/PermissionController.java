package com.atguigu.ssyx.acl.controller;

import com.atguigu.ssyx.acl.service.PermissionService;
import com.atguigu.ssyx.common.model.acl.Permission;
import com.atguigu.ssyx.common.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * ClassName: PermissionController
 * Description:
 *
 * @Author waihaha
 * @Create 2025/10/4 11:38
 * @Version 1.0
 */
@RestController
@Api(tags = "菜单接口")
@RequestMapping("/admin/acl/permission")

public class PermissionController {
    @Resource
    private PermissionService permissionService;
    @GetMapping
    @ApiOperation("查询所有菜单")
    public Result getList(){
      List<Permission> list= permissionService.getAllList();
      return Result.ok(list);
    }

    @PostMapping("save")
    @ApiOperation("添加菜单")
    public Result SavePermission(@RequestBody Permission permission){
        boolean save = permissionService.save(permission);
        if(save){
            return Result.ok(null);
        }
        else{
            return Result.fail(null);
        }
    }
    @PutMapping("update")
    @ApiOperation("更新菜单")
    public Result updatePermission(@RequestBody Permission permission){
        boolean save = permissionService.updateById(permission);
        if(save){
            return Result.ok(null);
        }
        else{
            return Result.fail(null);
        }
    }

    @DeleteMapping("remove/{id}")
    @ApiOperation("删除菜单以及对应子菜单")
    public Result deletePermission(@PathVariable Long id){
      boolean flag=  permissionService.removeAllById(id);
        if(flag){
            return Result.ok(null);
        }
        else{
            return Result.fail(null);
        }
    }

    @GetMapping("toAssign/{roleId}")
    @ApiOperation("查看角色的权限列表")
    public Result toAssign(@PathVariable Long roleId){
      List<Permission> permission=permissionService.getRolesPermission(roleId);
      return Result.ok(permission);
    }

    @PostMapping("doAssign")
    @ApiOperation("为角色授权")
    public Result doAssign(@RequestParam Long roleId,@RequestParam Long[] permissionId){
            permissionService.doAssign(roleId,permissionId);
            return Result.ok(null);
    }
}
