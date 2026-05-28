package com.atguigu.ssyx.acl.service.impl;

import com.atguigu.ssyx.acl.service.AdminRoleService;
import com.atguigu.ssyx.acl.service.RoleService;
import com.atguigu.ssyx.acl.mapper.RoleMapper;
import com.atguigu.ssyx.common.model.acl.AdminRole;
import com.atguigu.ssyx.common.model.acl.Role;
import com.atguigu.ssyx.common.vo.acl.RoleQueryVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ClassName: RoleServiceImpl
 * Description:
 *
 * @Author waihaha
 * @Create 2025/9/26 15:54
 * @Version 1.0
 */
@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {
    @Resource
    RoleMapper roleMapper;
    @Resource
    AdminRoleService adminRoleService;


    @Override
    public void doAssign(Long adminId, Long[]roleId) {

        LambdaQueryWrapper<AdminRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AdminRole::getAdminId,adminId);
        adminRoleService.remove(wrapper);
        ArrayList<AdminRole> list = new ArrayList<>();
        for (Long id :roleId){
            AdminRole adminRole = new AdminRole();
            adminRole.setAdminId(adminId);
            adminRole.setRoleId(id);
            list.add(adminRole);
        }
        adminRoleService.saveBatch(list);

    }


    @Override
    public IPage<Role> selectpage(Page<Role> pageParam, RoleQueryVo roleQueryVo) {
        String roleName = roleQueryVo.getRoleName();
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();

        if (!StringUtils.isEmpty(roleName)) {
            wrapper.like(Role::getRoleName, roleName);
        }
        IPage<Role> rolePage = roleMapper.selectPage(pageParam, wrapper);
        return rolePage;
    }

    @Override
    public HashMap<String, Object> getRoles(Long adminId) {
        List<Role> AllroleList = roleMapper.selectList(null);
        LambdaQueryWrapper<AdminRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AdminRole::getAdminId, adminId);
        List<AdminRole> list = adminRoleService.list(wrapper);
        List<Long> roleIdList = list.stream().map(item -> item.getRoleId()).collect(Collectors.toList());
        List<Role> assignRoles = new ArrayList<Role>();
        for (Role role : AllroleList) {
            if (roleIdList.contains(role.getId())) {
                assignRoles.add(role);
            }
        }
        HashMap<String, Object> map = new HashMap<>();
        map.put("allRolesList", AllroleList);
        map.put("assignRoles", assignRoles);
        return map;
    }


}
