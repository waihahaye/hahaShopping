package com.atguigu.ssyx.acl.service;

import com.atguigu.ssyx.common.model.acl.Role;
import com.atguigu.ssyx.common.vo.acl.RoleQueryVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.HashMap;

/**
 * ClassName: RoleService
 * Description:
 *
 * @Author waihaha
 * @Create 2025/9/26 15:46
 * @Version 1.0
 */

public interface RoleService extends IService<Role> {

    IPage<Role>selectpage(Page<Role> pageParam, RoleQueryVo roleQueryVo);

    HashMap<String, Object> getRoles(Long adminId);

    void doAssign(Long adminId, Long[] roleId);
}
