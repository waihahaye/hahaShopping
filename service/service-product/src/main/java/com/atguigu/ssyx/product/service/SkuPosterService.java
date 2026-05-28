package com.atguigu.ssyx.product.service;


import com.atguigu.ssyx.common.model.product.SkuPoster;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 商品海报表 服务类
 * </p>
 *
 * @author waihaha
 * @since 2025-10-09
 */
public interface SkuPosterService extends IService<SkuPoster> {

    List<SkuPoster> getPosterById(Long id);
}
