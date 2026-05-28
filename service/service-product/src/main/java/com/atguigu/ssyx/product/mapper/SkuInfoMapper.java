package com.atguigu.ssyx.product.mapper;


import com.atguigu.ssyx.common.model.product.SkuInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * sku信息 Mapper 接口
 * </p>
 *
 * @author waihaha
 * @since 2025-10-09
 */
public interface SkuInfoMapper extends BaseMapper<SkuInfo> {

    void unLockStock(@Param("skuId") Long skuId, @Param("SkuNum") Integer skuNum);
    //验证库存
    SkuInfo checkLock(@Param("skuId") Long skuId, @Param("SkuNum")Integer skuNum);

    Integer lockStock(@Param("skuId") Long skuId, @Param("SkuNum")Integer skuNum);

    void minusStock(Long skuId, Integer skuNum);
}
