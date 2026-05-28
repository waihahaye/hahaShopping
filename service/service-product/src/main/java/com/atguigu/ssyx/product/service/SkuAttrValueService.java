package com.atguigu.ssyx.product.service;


import com.atguigu.ssyx.common.model.product.SkuAttrValue;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * spu属性值 服务类
 * </p>
 *
 * @author waihaha
 * @since 2025-10-09
 */
public interface SkuAttrValueService extends IService<SkuAttrValue> {

    List<SkuAttrValue> getAttrById(Long id);
}
