package com.atguigu.ssyx.search.service;

import com.atguigu.ssyx.common.model.search.SkuEs;
import com.atguigu.ssyx.common.vo.search.SkuEsQueryVo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * ClassName: SkuService
 * Description:
 *
 * @Author waihaha
 * @Create 2025/10/13 15:48
 * @Version 1.0
 */
public interface SkuService {
    void upperSku(Long skuId);

    void lowerSku(Long skuId);

    List<SkuEs> findHotSkuList();

    Page<SkuEs> search(Pageable pageable, SkuEsQueryVo skuEsQueryVo);

    void incrHotScore(Long skuId);
}
