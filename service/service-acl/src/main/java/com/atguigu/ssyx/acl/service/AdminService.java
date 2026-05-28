package com.atguigu.ssyx.acl.service;

import com.atguigu.ssyx.common.model.acl.Admin;
import com.atguigu.ssyx.common.vo.acl.AdminQueryVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.stereotype.Service;

/**
 * ClassName: AdminService
 * Description:
 *
 * @Author waihaha
 * @Create 2025/10/3 10:08
 * @Version 1.0
 */
@Service
public interface AdminService extends IService<Admin> {
    IPage<Admin> pageList(Page<Admin> adminPage, AdminQueryVo adminQueryVo);


}
