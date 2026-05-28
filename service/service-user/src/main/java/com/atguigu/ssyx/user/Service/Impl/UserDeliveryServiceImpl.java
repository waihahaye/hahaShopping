package com.atguigu.ssyx.user.Service.Impl;

import com.atguigu.ssyx.common.model.user.UserDelivery;
import com.atguigu.ssyx.user.mapper.UserDeliveryMapper;
import com.atguigu.ssyx.user.Service.UserDeliveryService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * ClassName: UserDeliveryServiceImpl
 * Description:
 *
 * @Author waihaha
 * @Create 2025/10/17 16:05
 * @Version 1.0
 */
@Service
public class UserDeliveryServiceImpl extends ServiceImpl<UserDeliveryMapper, UserDelivery> implements UserDeliveryService {
    @Resource
    UserDeliveryMapper userDeliveryMapper;
    @Override
    public UserDelivery selectUserDelivery(Long id) {
        UserDelivery userDelivery = userDeliveryMapper.selectOne(new LambdaQueryWrapper<UserDelivery>().eq(UserDelivery::getUserId, id)
                .eq(UserDelivery::getIsDefault, 1));
        return userDelivery;
    }
}
