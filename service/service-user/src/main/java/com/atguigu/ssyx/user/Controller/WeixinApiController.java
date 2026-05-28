package com.atguigu.ssyx.user.Controller;

import com.alibaba.fastjson.JSONObject;
import com.atguigu.ssyx.common.JwtHelper;
import com.atguigu.ssyx.common.auth.AuthContextHolder;
import com.atguigu.ssyx.common.constant.RedisConst;
import com.atguigu.ssyx.common.enums.UserType;
import com.atguigu.ssyx.common.exception.SsyxException;
import com.atguigu.ssyx.common.model.user.User;
import com.atguigu.ssyx.common.result.Result;
import com.atguigu.ssyx.common.result.ResultCodeEnum;
import com.atguigu.ssyx.common.vo.user.LeaderAddressVo;
import com.atguigu.ssyx.common.vo.user.UserLoginVo;
import com.atguigu.ssyx.user.Service.UserSerivce;
import com.atguigu.ssyx.user.utils.ConstantPropertiesUtil;
import com.atguigu.ssyx.user.utils.HttpClientUtils;
import io.swagger.annotations.ApiOperation;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * ClassName: WeixinApiController
 * Description:
 *
 * @Author waihaha
 * @Create 2025/10/17 15:22
 * @Version 1.0
 */
@RestController
@RequestMapping("/api/user/weixin")
public class WeixinApiController {
    @Resource
    UserSerivce userSerivce;
    @Resource
    RedisTemplate redisTemplate;

    @ApiOperation(value = "微信登录获取openid(小程序)")
    @GetMapping("/wxLogin/{code}")
    public Result loginWeixin(@PathVariable String code){
        //1 获取微信登录返回的code码
        //2 根据code+appid+appsecret  请求微信接口
        String wxOpenAppId = ConstantPropertiesUtil.WX_OPEN_APP_ID;
        String wxOpenAppSecret = ConstantPropertiesUtil.WX_OPEN_APP_SECRET;
        StringBuffer url=new StringBuffer();
        url.append("https://api.weixin.qq.com/sns/jscode2session")
                .append("?appid=%s")
                .append("&secret=%s")
                .append("&js_code=%s")
                .append("&grant_type=authorization_code");
        String tokenUrl = String.format(url.toString(), wxOpenAppId, wxOpenAppSecret, code);
            String result=null;
        try {
             result = HttpClientUtils.get(tokenUrl);
        } catch (Exception e) {
            throw new  SsyxException(ResultCodeEnum.FETCH_ACCESSTOKEN_FAILD);
        }
        //3 跟据请求返回的值获取session_key 和 openid
        JSONObject jsonObject = JSONObject.parseObject(result);
        String session_key = jsonObject.getString("session_key");
        String openid = jsonObject.getString("openid");
        //4 查询是不是第一次登录 不是则向数据库添加用户数据
        User user=userSerivce.selectByOpenId(openid);
        if(user==null){
            user = new User();
            user.setOpenId(openid);
            user.setNickName(openid);
            user.setPhotoUrl("");
            user.setUserType(UserType.USER);
            user.setIsNew(0);
            userSerivce.save(user);
        }
        //5根据userid查询团长信息和提货点信息
          LeaderAddressVo leaderAddressVo= userSerivce.getleaderAddressVoByUserid(user.getId());
        //6使用jwt根据userid和username生成token
        Map<String, Object> map = new HashMap<>();
        String name = user.getNickName();
        map.put("user", user);
        map.put("leaderAddressVo", leaderAddressVo);
        String token = JwtHelper.createToken(user.getId(), name);
        map.put("token", token);
        //7将当前用户信息放入redis，并且设置登录失效时间
        UserLoginVo userLoginVo = this.userSerivce.getUserLoginVo(user.getId());
        redisTemplate.opsForValue().set(RedisConst.USER_LOGIN_KEY_PREFIX + user.getId(), userLoginVo, RedisConst.USERKEY_TIMEOUT, TimeUnit.DAYS);
        return Result.ok(map);
        //将信息封装到map集合返回给前端

    }
    @PostMapping("/auth/updateUser")
    @ApiOperation(value = "更新用户昵称与头像")
    public Result updateUser(@RequestBody User user) {
        User user1 =userSerivce.getById(AuthContextHolder.getUserId());
        //把昵称更新为微信用户
        user1.setNickName(user.getNickName().replaceAll("[ue000-uefff]", "*"));
        user1.setPhotoUrl(user.getPhotoUrl());
        userSerivce.updateById(user1);
        return Result.ok(null);
    }
}
