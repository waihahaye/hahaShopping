package com.atguigu.ssyx.user.Service;

import com.atguigu.ssyx.common.model.user.UserDelivery;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * ClassName: UserDeliveryService
 * Description:
 *
 * @Author waihaha
 * @Create 2025/10/17 16:05
 * @Version 1.0
 */
public interface UserDeliveryService extends IService<UserDelivery> {
    UserDelivery selectUserDelivery(Long id);
}
