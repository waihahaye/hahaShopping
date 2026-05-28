package com.atguigu.ssyx.user.Service;

import com.atguigu.ssyx.common.model.user.User;
import com.atguigu.ssyx.common.vo.user.LeaderAddressVo;
import com.atguigu.ssyx.common.vo.user.UserLoginVo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * ClassName: UserSerivce
 * Description:
 *
 * @Author waihaha
 * @Create 2025/10/17 15:20
 * @Version 1.0
 */
public interface UserSerivce extends IService<User> {
    User selectByOpenId(String openid);

    LeaderAddressVo getleaderAddressVoByUserid(Long id);

    UserLoginVo getUserLoginVo(Long id);
}
