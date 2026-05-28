package com.atguigu.ssyx.sys.service;


import com.atguigu.ssyx.common.model.sys.RegionWare;
import com.atguigu.ssyx.common.vo.sys.RegionWareQueryVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 城市仓库关联表 服务类
 * </p>
 *
 * @author waihaha
 * @since 2025-10-07
 */
public interface RegionWareService extends IService<RegionWare> {

    IPage<RegionWare> SelectAll(Page<RegionWare> pageware, RegionWareQueryVo regionWareQueryVo);

    void saveRegionWare(RegionWare regionWare);

    void updateStatus(Long id, Integer status);
}
