package com.atguigu.ssyx.user.Service.Impl;

import com.atguigu.ssyx.common.model.user.Leader;
import com.atguigu.ssyx.common.model.user.User;
import com.atguigu.ssyx.common.model.user.UserDelivery;
import com.atguigu.ssyx.common.vo.user.LeaderAddressVo;
import com.atguigu.ssyx.common.vo.user.UserLoginVo;
import com.atguigu.ssyx.user.Service.LeaderService;
import com.atguigu.ssyx.user.mapper.UserDeliveryMapper;
import com.atguigu.ssyx.user.mapper.UserMapper;
import com.atguigu.ssyx.user.Service.UserDeliveryService;
import com.atguigu.ssyx.user.Service.UserSerivce;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * ClassName: UserServiceImpl
 * Description:
 *
 * @Author waihaha
 * @Create 2025/10/17 15:21
 * @Version 1.0
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserSerivce {
    @Resource
    LeaderService leaderService;
    @Resource
    UserDeliveryService userDeliveryService;
    @Resource
    UserDeliveryMapper userDeliveryMapper;
    @Override
    public User selectByOpenId(String openid) {
        User user = baseMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getOpenId, openid));
        return user;
    }

    @Override
    public LeaderAddressVo getleaderAddressVoByUserid(Long id) {
      UserDelivery userDelivery= userDeliveryService.selectUserDelivery(id);
      if(userDelivery==null){
          return null;
      }
        Long leaderId = userDelivery.getLeaderId();
        Leader leader = leaderService.getById(leaderId);
        LeaderAddressVo leaderAddressVo = new LeaderAddressVo();
        BeanUtils.copyProperties(leader, leaderAddressVo);
        leaderAddressVo.setUserId(id);
        leaderAddressVo.setLeaderId(leader.getId());
        leaderAddressVo.setLeaderName(leader.getName());
        leaderAddressVo.setLeaderPhone(leader.getPhone());
        leaderAddressVo.setWareId(userDelivery.getWareId());
        leaderAddressVo.setStorePath(leader.getStorePath());
        return leaderAddressVo;
    }

    @Override
    public UserLoginVo getUserLoginVo(Long id) {
        UserLoginVo userLoginVo = new UserLoginVo();
        User user = this.getById(id);
        userLoginVo.setNickName(user.getNickName());
        userLoginVo.setUserId(id);
        userLoginVo.setPhotoUrl(user.getPhotoUrl());
        userLoginVo.setOpenId(user.getOpenId());
        userLoginVo.setIsNew(user.getIsNew());
        UserDelivery userDelivery = userDeliveryMapper.selectOne(new LambdaQueryWrapper<UserDelivery>().eq(UserDelivery::getUserId, id)
                .eq(UserDelivery::getIsDefault, 1));
        if(userDelivery!=null){
            userLoginVo.setLeaderId(userDelivery.getLeaderId());
            userLoginVo.setWareId(userDelivery.getWareId());
        }else {
            userLoginVo.setLeaderId(1L);
            userLoginVo.setWareId(1L);
        }
        return userLoginVo;
    }
}
