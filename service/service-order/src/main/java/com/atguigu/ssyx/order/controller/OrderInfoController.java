package com.atguigu.ssyx.order.controller;


import com.atguigu.ssyx.common.auth.AuthContextHolder;
import com.atguigu.ssyx.common.model.order.OrderInfo;
import com.atguigu.ssyx.common.model.order.OrderItem;
import com.atguigu.ssyx.common.result.Result;
import com.atguigu.ssyx.common.vo.order.OrderConfirmVo;
import com.atguigu.ssyx.common.vo.order.OrderSubmitVo;
import com.atguigu.ssyx.common.vo.order.OrderUserQueryVo;
import com.atguigu.ssyx.order.service.OrderInfoService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * <p>
 * 订单 前端控制器
 * </p>
 *
 * @author waihaha
 * @since 2025-11-26
 */
@RestController
@RequestMapping("/api/order")
public class OrderInfoController {
        @Resource
        private OrderInfoService orderService;

        @ApiOperation("确认订单")
        @GetMapping("auth/confirmOrder")
        public Result confirm() {
            Long userId = AuthContextHolder.getUserId();
            OrderConfirmVo orderConfirmVo= orderService.confirmOrder(userId);
            return Result.ok(orderConfirmVo);
        }
    @ApiOperation("生成订单")
    @PostMapping("auth/submitOrder")
    public Result submitOrder(@RequestBody OrderSubmitVo orderParamVo) {
        // 获取到用户Id
        Long userId = AuthContextHolder.getUserId();
       Long orderNo= orderService.submitOrder(orderParamVo);
        return Result.ok(orderNo);
    }
    @ApiOperation("获取订单详情")
    @GetMapping("auth/getOrderInfoById/{orderId}")
    public Result getOrderInfoById(@PathVariable("orderId") Long orderId){
        OrderInfo orderInfo=orderService.getOrderInfoById(orderId);
        return Result.ok(orderInfo);
    }
    @GetMapping("inner/getOrderInfo/{orderNo}")
    public OrderInfo getOrderInfo(@PathVariable String orderNo){
         OrderInfo orderInfo= orderService.getOrderInfoByOrderNo(orderNo);
         return orderInfo;
    }
    @ApiOperation(value = "获取用户订单分页列表")
    @GetMapping("auth/findUserOrderPage/{page}/{limit}")
    public Result findUserOrderPage(
            @ApiParam(name = "page", value = "当前页码", required = true)
            @PathVariable Long page,

            @ApiParam(name = "limit", value = "每页记录数", required = true)
            @PathVariable Long limit,

            @ApiParam(name = "orderVo", value = "查询对象", required = false)
            OrderUserQueryVo orderUserQueryVo) {
        Long userId = AuthContextHolder.getUserId();
        orderUserQueryVo.setUserId(userId);
        Page<OrderInfo> pageParam = new Page<>(page, limit);
        IPage<OrderInfo> pageModel = orderService.findUserOrderPage(pageParam, orderUserQueryVo);
        return Result.ok(pageModel);
    }
}

