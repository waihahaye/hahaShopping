package com.atguigu.ssyx.search.repository;

import com.atguigu.ssyx.common.model.search.SkuEs;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

/**
 * ClassName: SkuRepositorty
 * Description:
 *
 * @Author waihaha
 * @Create 2025/10/13 15:50
 * @Version 1.0
 */
public interface SkuRepositorty extends ElasticsearchRepository<SkuEs,Long> {

    Page<SkuEs> findByOrderByHotScoreDesc(Pageable pageable);

    Page<SkuEs> findByKeywordAndWareId(String keyword, Long wareId, Pageable pageable);

    Page<SkuEs> findByCategoryIdAndWareId(Long categoryId, Long wareId, Pageable pageable);
}
