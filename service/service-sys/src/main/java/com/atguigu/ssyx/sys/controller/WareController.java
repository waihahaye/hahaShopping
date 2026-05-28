package com.atguigu.ssyx.sys.controller;


import com.atguigu.ssyx.common.model.sys.Ware;
import com.atguigu.ssyx.common.result.Result;
import com.atguigu.ssyx.sys.service.WareService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 仓库表 前端控制器
 * </p>
 *
 * @author waihaha
 * @since 2025-10-07
 */
@RestController
@RequestMapping("/admin/sys/ware")
@Api(tags = "仓库管理接口")

public class WareController {
    @Resource
    WareService wareService;
    @ApiOperation("查询所有仓库")
    @GetMapping("findAllList")
    public Result findAllWare(){
        List<Ware> list = wareService.list();
        return Result.ok(list);
    }
}

