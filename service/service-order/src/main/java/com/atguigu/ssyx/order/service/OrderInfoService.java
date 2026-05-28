package com.atguigu.ssyx.order.service;


import com.atguigu.ssyx.common.model.order.OrderInfo;
import com.atguigu.ssyx.common.vo.order.OrderConfirmVo;
import com.atguigu.ssyx.common.vo.order.OrderSubmitVo;
import com.atguigu.ssyx.common.vo.order.OrderUserQueryVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 订单 服务类
 * </p>
 *
 * @author waihaha
 * @since 2025-11-26
 */
public interface OrderInfoService extends IService<OrderInfo> {

    OrderConfirmVo confirmOrder(Long userId);

    Long submitOrder(OrderSubmitVo orderParamVo);


    OrderInfo getOrderInfoById(Long orderId);

    OrderInfo getOrderInfoByOrderNo(String orderNo);

    void orderPay(String orderNo);

    IPage<OrderInfo> findUserOrderPage(Page<OrderInfo> pageParam, OrderUserQueryVo orderUserQueryVo);
}
