package com.atguigu.ssyx.mq.service;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * ClassName: RabbitService
 * Description:
 *
 * @Author waihaha
 * @Create 2025/10/13 17:25
 * @Version 1.0
 */
@Service
public class RabbitService {
    @Resource
    RabbitTemplate rabbitTemplate;
    public boolean sendMessage(String exchange,String routingKey, Object message){
        rabbitTemplate.convertAndSend(exchange,routingKey,message);
        return true;
    }
}
