package com.atguigu.ssyx.payment.service;

import java.util.Map;

/**
 * ClassName: WeixinService
 * Description:
 *
 * @Author waihaha
 * @Create 2025/12/22 10:30
 * @Version 1.0
 */
public interface WeixinService {
    Map<String, String> createJsapi(String orderNo);

    Map<String, String> queryPayStatus(String orderNo, String name);
}
