package com.atguigu.ssyx.acl.service.impl;

import com.atguigu.ssyx.acl.mapper.AdminMapper;
import com.atguigu.ssyx.acl.service.AdminService;
import com.atguigu.ssyx.common.model.acl.Admin;
import com.atguigu.ssyx.common.vo.acl.AdminQueryVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;

/**
 * ClassName: AdminServiceImpl
 * Description:
 *
 * @Author waihaha
 * @Create 2025/10/3 10:08
 * @Version 1.0
 */
@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, Admin> implements AdminService {
    @Resource
    AdminMapper adminMapper;
    @Override
    public IPage<Admin> pageList(Page<Admin> adminPage, AdminQueryVo adminQueryVo) {
        String username = adminQueryVo.getUsername();
        String name = adminQueryVo.getName();
        LambdaQueryWrapper<Admin> queryWrapper = new LambdaQueryWrapper<>();
        if(!StringUtils.isEmpty(username)){
        queryWrapper.eq(Admin::getUsername,username);
        }
        if (!StringUtils.isEmpty(name)){
            queryWrapper.like(Admin::getName,name);
        }
       return adminMapper.selectPage(adminPage,queryWrapper);
    }
}
