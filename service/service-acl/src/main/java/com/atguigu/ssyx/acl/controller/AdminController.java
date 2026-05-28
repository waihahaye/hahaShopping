package com.atguigu.ssyx.acl.controller;

import com.atguigu.ssyx.acl.service.AdminService;
import com.atguigu.ssyx.acl.service.RoleService;
import com.atguigu.ssyx.common.model.acl.Admin;
import com.atguigu.ssyx.common.result.Result;
import com.atguigu.ssyx.common.MD5;
import com.atguigu.ssyx.common.vo.acl.AdminQueryVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import org.springframework.web.bind.annotation.*;


import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;

/**
 * ClassName: AdminController
 * Description:
 *
 * @Author waihaha
 * @Create 2025/10/3 10:07
 * @Version 1.0
 */
@RestController
@Api(tags = "用户接口")
@RequestMapping("/admin/acl/user")

public class AdminController {
    @Resource
    AdminService adminService;
    @Resource
    RoleService roleService;

    @PostMapping("doAssign")
    @ApiOperation("为用户分配角色")
    public Result AssignRoleToAdmin(@RequestParam Long adminId, @RequestParam Long[]roleId){
        roleService.doAssign(adminId,roleId);
        return Result.ok(null);
    }


    @GetMapping("toAssign/{AdminId}")
    @ApiOperation("获取用户的所有角色")
    public Result getRoles(@PathVariable Long AdminId) {

        HashMap<String, Object> map =roleService.getRoles(AdminId);
        return Result.ok(map);
    }

    @GetMapping("{page}/{limit}")
    @ApiOperation("用户列表")
    public Result pageList(@PathVariable Long page, @PathVariable Long limit, AdminQueryVo adminQueryVo) {
        Page<Admin> adminPage = new Page<>(page, limit);
        IPage<Admin> iPage = adminService.pageList(adminPage, adminQueryVo);
        return Result.ok(iPage);
    }

    @GetMapping("get/{id}")
    @ApiOperation("根据id获取用户列表")
    public Result getById(@PathVariable Long id) {
        Admin admin = adminService.getById(id);
        return Result.ok(admin);
    }

    @ApiOperation("添加一个用户")
    @PostMapping("save")
    public Result save(@RequestBody Admin admin) {
        String password = admin.getPassword();
        String encrypt = MD5.encrypt(password);
        admin.setPassword(encrypt);
        boolean save = adminService.save(admin);
        if (save) {
            return Result.ok(null);
        } else
            return Result.fail(null);
    }

    @ApiOperation("更新用户")
    @PutMapping("update")
    public Result update(@RequestBody Admin admin) {
        boolean b = adminService.updateById(admin);
        if (b) {
            return Result.ok(null);
        } else
            return Result.fail(null);
    }

    @ApiOperation("删除用户")
    @DeleteMapping("remove/{id}")
    public Result removeById(@PathVariable Long id) {
        boolean b = adminService.removeById(id);
        return Result.ok(null);
    }

    @ApiOperation("批量删除")
    @DeleteMapping("batchRemove")
    public Result batchRemove(@RequestBody List<Long> list) {
        boolean b = adminService.removeByIds(list);
        return Result.ok(null);
    }
}
