package com.atguigu.ssyx.sys.service;


import com.atguigu.ssyx.common.model.sys.Region;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 地区表 服务类
 * </p>
 *
 * @author waihaha
 * @since 2025-10-07
 */
public interface RegionService extends IService<Region> {

    List<Region> findRegionByKey(String keyword);
}
