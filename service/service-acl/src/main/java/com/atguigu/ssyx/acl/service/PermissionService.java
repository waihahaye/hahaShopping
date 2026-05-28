package com.atguigu.ssyx.acl.service;

import com.atguigu.ssyx.common.model.acl.Permission;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * ClassName: PermissionService
 * Description:
 *
 * @Author waihaha
 * @Create 2025/10/4 11:39
 * @Version 1.0
 */
public interface PermissionService extends IService<Permission> {
    boolean removeAllById(Long id);

    List<Permission> getAllList();

    List<Permission> getRolesPermission(Long roleId);

    void doAssign(Long roleId, Long[] permissionId);
}
