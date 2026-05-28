package com.atguigu.ssyx.acl.service.impl;

import com.atguigu.ssyx.acl.mapper.RolePermissionMapper;
import com.atguigu.ssyx.acl.mapper.permissionMapper;
import com.atguigu.ssyx.acl.service.PermissionService;
import com.atguigu.ssyx.acl.service.RolePermissionService;
import com.atguigu.ssyx.acl.utils.PermissionHelper;
import com.atguigu.ssyx.common.model.acl.Permission;
import com.atguigu.ssyx.common.model.acl.RolePermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ClassName: permissionServiceImpl
 * Description:
 *
 * @Author waihaha
 * @Create 2025/10/4 11:40
 * @Version 1.0
 */
@Service
public class permissionServiceImpl extends ServiceImpl<com.atguigu.ssyx.acl.mapper.permissionMapper, Permission> implements PermissionService {
    @Resource
    permissionMapper permissionMapper;
    @Resource
    RolePermissionMapper rolePermissionMapper;
    @Resource
    RolePermissionService rolePermissionService;

    @Override
    public boolean removeAllById(Long id) {
        ArrayList list1 = new ArrayList<>();
        this.getAllPermission(id, list1);
        list1.add(id);
        int i = permissionMapper.deleteBatchIds(list1);
        if (i > 0) {
            return true;
        } else {
            return false;
        }

    }

    private void getAllPermission(Long id, ArrayList list1) {
        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Permission::getPid, id);
        List<Permission> list = permissionMapper.selectList(wrapper);
        list.stream().forEach(item -> {
            list1.add(item.getId());
            this.getAllPermission(item.getId(), list1);
        });
    }

    @Override
    public List<Permission> getAllList() {
        List<Permission> AllPermissions = permissionMapper.selectList(null);
        return PermissionHelper.buildPermission(AllPermissions);
    }

    @Override
    public List<Permission> getRolesPermission(Long roleId) {
        List<Permission> list = permissionMapper.selectList(null);
        LambdaQueryWrapper<RolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RolePermission::getRoleId,roleId);
        //获取对于roleid对应的相关表
        List<RolePermission> rolePermissionList = rolePermissionMapper.selectList(wrapper);
        List<Long> permissionIdLists = rolePermissionList.stream().map(item -> item.getPermissionId()).collect(Collectors.toList());
     list.stream().forEach(item->{
         if(permissionIdLists.contains(item.getId())){
             item.setSelect(true);
         }else {
             item.setSelect(false);
         }
     });
        List<Permission> list1 = PermissionHelper.buildPermission(list);
        return list1;
    }

    @Override
    public void doAssign(Long roleId, Long[] permissionId) {
        LambdaQueryWrapper<RolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RolePermission::getRoleId,roleId);
        rolePermissionMapper.delete(wrapper);
        ArrayList<RolePermission> list = new ArrayList<>();
        for (Long permission:permissionId){
            RolePermission rolePermission = new RolePermission();
            rolePermission.setRoleId(roleId);
            rolePermission.setPermissionId(permission);
            list.add(rolePermission);
        }
        rolePermissionService.saveBatch(list);
    }
}
