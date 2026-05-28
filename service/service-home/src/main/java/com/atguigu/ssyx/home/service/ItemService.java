package com.atguigu.ssyx.home.service;

import java.util.Map;

/**
 * ClassName: ItemService
 * Description:
 *
 * @Author waihaha
 * @Create 2025/11/12 8:50
 * @Version 1.0
 */
public interface ItemService {
    Map<String, Object> item(Long id, Long userId);
}
