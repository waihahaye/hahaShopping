package com.atguigu.ssyx.payment.service;

import com.atguigu.ssyx.common.enums.PaymentType;
import com.atguigu.ssyx.common.model.order.PaymentInfo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Map;

/**
 * ClassName: PaymentService
 * Description:
 *
 * @Author waihaha
 * @Create 2025/12/22 10:32
 * @Version 1.0
 */
public interface PaymentInfoService extends IService<PaymentInfo> {
    PaymentInfo selectByOrderNo(String orderNo);

    PaymentInfo savePaymentInfo(String orderNo);

    void paySuccess(String out_trade_no, PaymentType weixin, Map<String, String> resultMap);
}
