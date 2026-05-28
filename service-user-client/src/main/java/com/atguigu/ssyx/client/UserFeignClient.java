package com.atguigu.ssyx.client;

import com.atguigu.ssyx.common.vo.user.LeaderAddressVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * ClassName: UserFeignClient
 * Description:
 *
 * @Author waihaha
 * @Create 2025/10/29 11:12
 * @Version 1.0
 */
@FeignClient(value = "service-user")
public interface UserFeignClient {
    @GetMapping("/api/user/leader/inner/getUserAddressByUserId/{userId}")
    public LeaderAddressVo getUserAddressByUserId(@PathVariable(value = "userId") Long userId);
}
