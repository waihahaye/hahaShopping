package com.atguigu.ssyx.product.service;


import com.atguigu.ssyx.common.model.product.SkuImage;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 商品图片 服务类
 * </p>
 *
 * @author waihaha
 * @since 2025-10-09
 */
public interface SkuImageService extends IService<SkuImage> {

    List<SkuImage> getImageById(Long id);
}
