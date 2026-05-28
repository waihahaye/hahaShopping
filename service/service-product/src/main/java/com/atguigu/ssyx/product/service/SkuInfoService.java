package com.atguigu.ssyx.product.service;


import com.atguigu.ssyx.common.model.product.SkuInfo;
import com.atguigu.ssyx.common.vo.product.SkuInfoQueryVo;
import com.atguigu.ssyx.common.vo.product.SkuInfoVo;
import com.atguigu.ssyx.common.vo.product.SkuStockLockVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * sku信息 服务类
 * </p>
 *
 * @author waihaha
 * @since 2025-10-09
 */
public interface SkuInfoService extends IService<SkuInfo> {

    IPage<SkuInfo> selectPage(Page<SkuInfo> pageParam, SkuInfoQueryVo skuInfoQueryVo);

    void saveSkuInfoVo(SkuInfoVo skuInfoVo);

    SkuInfoVo getSkuById(Long id);

   void updateSkuInfoVo(SkuInfoVo skuInfoVo);

    void check(Long skuId, Integer status);

    void publish(Long skuId, Integer status);

    void isNewPerson(Long skuId, Integer status);

    List<SkuInfo> findAllSkunInfoList(List<Long> list);

    List<SkuInfo> findSkuInfoByKeyword(String keyword);

    List<SkuInfo> findNewPersonList();

    SkuInfoVo getSkuInfoVo(Long skuId);

    Boolean checkAndLock(List<SkuStockLockVo> skuStockLockVoList, String orderNo);

    void minusStock(String orderNo);
}
