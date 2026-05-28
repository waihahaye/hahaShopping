package com.atguigu.ssyx.acl.controller;

import com.atguigu.ssyx.common.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * ClassName: IndexController
 * Description:
 *
 * @Author waihaha
 * @Create 2025/9/26 14:41
 * @Version 1.0
 */
@RestController
@RequestMapping("/admin/acl/index")
@Api(tags = "登录接口")

public class IndexController {
    @PostMapping("login")
    @ApiOperation("登录")
    public Result login() {
        Map<String, String> map = new HashMap<>();
        map.put("token", "token-admin");
        return Result.ok(map);
    }

    @GetMapping("info")
    @ApiOperation("获取信息")
    public Result info() {
        Map<String, Object> map = new HashMap<>();
        map.put("name", "atguigu");
        map.put("avatar", "https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif");
        return Result.ok(map);
    }

    /**
     * 3 退出
     */
    @PostMapping("logout")
    @ApiOperation("退出")
    public Result logout() {
        return Result.ok(null);
    }
}
