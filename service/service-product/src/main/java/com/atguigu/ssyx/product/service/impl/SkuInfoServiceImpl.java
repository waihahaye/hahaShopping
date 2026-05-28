package com.atguigu.ssyx.product.service.impl;


import com.atguigu.ssyx.common.constant.RedisConst;
import com.atguigu.ssyx.common.exception.SsyxException;
import com.atguigu.ssyx.common.model.product.SkuAttrValue;
import com.atguigu.ssyx.common.model.product.SkuImage;
import com.atguigu.ssyx.common.model.product.SkuInfo;
import com.atguigu.ssyx.common.model.product.SkuPoster;
import com.atguigu.ssyx.common.result.ResultCodeEnum;
import com.atguigu.ssyx.common.vo.product.SkuInfoQueryVo;
import com.atguigu.ssyx.common.vo.product.SkuInfoVo;
import com.atguigu.ssyx.common.vo.product.SkuStockLockVo;
import com.atguigu.ssyx.mq.constant.MqConst;
import com.atguigu.ssyx.product.mapper.SkuInfoMapper;
import com.atguigu.ssyx.product.service.SkuAttrValueService;
import com.atguigu.ssyx.product.service.SkuImageService;
import com.atguigu.ssyx.product.service.SkuInfoService;
import com.atguigu.ssyx.product.service.SkuPosterService;
import com.atguigu.ssyx.mq.service.RabbitService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.redisson.Redisson;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * sku信息 服务实现类
 * </p>
 *
 * @author waihaha
 * @since 2025-10-09
 */
@Service
public class SkuInfoServiceImpl extends ServiceImpl<SkuInfoMapper, SkuInfo> implements SkuInfoService {
    @Resource
    SkuPosterService skuPosterService;
    @Resource
    SkuImageService skuImageService;
    @Resource
    SkuInfoService skuInfoService;
    @Resource
    SkuAttrValueService skuAttrValueService;
    @Resource
    SkuInfoMapper skuInfoMapper;
    @Resource
    RabbitService rabbitService;
    @Resource
    RedisTemplate redisTemplate;
    @Resource
    RedissonClient redissonClient;

    @Override
    public Boolean checkAndLock(List<SkuStockLockVo> skuStockLockVoList, String orderNo) {
        //首先，判断集合是否为空，再进行库存的验证和锁定
        if(CollectionUtils.isEmpty(skuStockLockVoList)){
            throw new SsyxException(ResultCodeEnum.DATA_ERROR);
        }
        //遍历每个商品项，进行商品的库存锁定和验证
        skuStockLockVoList.stream().forEach(skuStockLockVo ->{
            this.checkLock(skuStockLockVo);
        } );
        //通过checkLock方法更新对象里面的islocked属性，只要有一个锁定失败，则rollback，进行所以锁的解锁，即进行商品库存的回滚
        boolean flag = skuStockLockVoList.stream().anyMatch(skuStockLockVo -> !skuStockLockVo.getIsLock());
        if(flag){
            //进行所有的商品解锁
            skuStockLockVoList.stream().filter(SkuStockLockVo::getIsLock)
                                       .forEach(skuStockLockVo -> {
                                           baseMapper.unLockStock(skuStockLockVo.getSkuId(),skuStockLockVo.getSkuNum());
                                       });
            return false;
        }
        //如果所有商品锁定成功，则进行redis缓存相关数据
        redisTemplate.opsForValue().set(RedisConst.SECKILL_STOCK_PREFIX+orderNo,skuStockLockVoList);
        return true;
    }

    @Override
    public void minusStock(String orderNo) {
        List<SkuStockLockVo> skuStockLockVoList = (List<SkuStockLockVo>)this.redisTemplate.opsForValue().get(RedisConst.SROCK_INFO + orderNo);
        if (CollectionUtils.isEmpty(skuStockLockVoList)){
            return ;
        }

        // 减库存
        skuStockLockVoList.forEach(skuStockLockVo -> {
            skuInfoMapper.minusStock(skuStockLockVo.getSkuId(), skuStockLockVo.getSkuNum());
        });

        // 解锁库存之后，删除锁定库存的缓存。以防止重复解锁库存
        this.redisTemplate.delete(RedisConst.SROCK_INFO + orderNo);
    }

    private void checkLock(SkuStockLockVo skuStockLockVo) {
        RLock rLock = redissonClient.getFairLock(RedisConst.SKUKEY_PREFIX + skuStockLockVo.getSkuId());
        //进行公平锁的加锁处理，后续逻辑都在锁里面
        rLock.lock();
        try {
            //进行库存查询以及解锁处理
                //先判断有没有满足购买数量少于库存的sku
           SkuInfo skuInfo= baseMapper.checkLock(skuStockLockVo.getSkuId(),skuStockLockVo.getSkuNum());
           if(skuInfo==null){
               skuStockLockVo.setIsLock(false);
               return;
           }
           //进行库存的锁定
           Integer rows= baseMapper.lockStock(skuStockLockVo.getSkuId(),skuStockLockVo.getSkuNum());
           if(rows==1){
               skuStockLockVo.setIsLock(true);
           }

        }finally {
            rLock.unlock();;
        }
    }


    @Override
    public void saveSkuInfoVo(SkuInfoVo skuInfoVo) {
        SkuInfo skuInfo = new SkuInfo();
        BeanUtils.copyProperties(skuInfoVo, skuInfo);
        skuInfoService.save(skuInfo);
        List<SkuAttrValue> skuAttrValueList = skuInfoVo.getSkuAttrValueList();
        for (SkuAttrValue skuAttrValue : skuAttrValueList) {
            skuAttrValue.setSkuId(skuInfo.getId());
        }
        skuAttrValueService.saveBatch(skuAttrValueList);

        List<SkuPoster> skuPosterList = skuInfoVo.getSkuPosterList();
        for (SkuPoster skuPoster : skuPosterList) {
            skuPoster.setSkuId(skuInfo.getId());
        }
        skuPosterService.saveBatch(skuPosterList);

        List<SkuImage> skuImagesList = skuInfoVo.getSkuImagesList();
        for (SkuImage skuImage : skuImagesList) {
            skuImage.setSkuId(skuInfo.getId());
        }
        skuImageService.saveBatch(skuImagesList);
    }


    @Override
    public IPage<SkuInfo> selectPage(Page<SkuInfo> pageParam, SkuInfoQueryVo skuInfoQueryVo) {
        //获取条件值
        String keyword = skuInfoQueryVo.getKeyword();
        String skuType = skuInfoQueryVo.getSkuType();
        Long categoryId = skuInfoQueryVo.getCategoryId();
        //封装条件
        LambdaQueryWrapper<SkuInfo> wrapper = new LambdaQueryWrapper<>();
        if (!StringUtils.isEmpty(keyword)) {
            wrapper.like(SkuInfo::getSkuName, keyword);
        }
        if (!StringUtils.isEmpty(skuType)) {
            wrapper.eq(SkuInfo::getSkuType, skuType);
        }
        if (!StringUtils.isEmpty(categoryId)) {
            wrapper.eq(SkuInfo::getCategoryId, categoryId);
        }
        //调用方法查询
        IPage<SkuInfo> skuInfoPage = baseMapper.selectPage(pageParam, wrapper);
        return skuInfoPage;
    }

    @Override
    public SkuInfoVo getSkuById(Long id) {
        SkuInfoVo skuInfoVo = new SkuInfoVo();
        SkuInfo info = skuInfoService.getById(id);
        BeanUtils.copyProperties(info, skuInfoVo);
        List<SkuAttrValue> skuAttrValueList = skuAttrValueService.getAttrById(id);
        for (SkuAttrValue skuAttrValue : skuAttrValueList) {
            skuAttrValue.setSkuId(info.getId());
        }
        skuInfoVo.setSkuAttrValueList(skuAttrValueList);


        List<SkuImage> skuImageList = skuImageService.getImageById(id);
        for (SkuImage skuImage : skuImageList) {
            skuImage.setSkuId(info.getId());
        }
        skuInfoVo.setSkuImagesList(skuImageList);


        List<SkuPoster> skuPosterList = skuPosterService.getPosterById(id);
        for (SkuPoster skuPoster : skuPosterList) {
            skuPoster.setSkuId(info.getId());
        }
        skuInfoVo.setSkuPosterList(skuPosterList);
        return skuInfoVo;
    }

    @Override
    public void updateSkuInfoVo(SkuInfoVo skuInfoVo) {
        SkuInfo skuInfo = new SkuInfo();
        BeanUtils.copyProperties(skuInfoVo, skuInfo);
        this.updateById(skuInfo);
        Long id = skuInfo.getId();

        skuAttrValueService.remove(new LambdaQueryWrapper<SkuAttrValue>().eq(SkuAttrValue::getSkuId, id));
        List<SkuAttrValue> skuAttrValueList = skuInfoVo.getSkuAttrValueList();
        for (SkuAttrValue skuAttrValue : skuAttrValueList) {
            skuAttrValue.setSkuId(skuInfo.getId());
        }
        skuAttrValueService.saveBatch(skuAttrValueList);

        skuImageService.remove(new LambdaQueryWrapper<SkuImage>().eq(SkuImage::getSkuId, id));
        List<SkuImage> skuImagesList = skuInfoVo.getSkuImagesList();
        for (SkuImage skuImage : skuImagesList) {
            skuImage.setSkuId(skuInfo.getId());
        }
        skuImageService.saveBatch(skuImagesList);

        skuPosterService.remove(new LambdaQueryWrapper<SkuPoster>().eq(SkuPoster::getSkuId, id));
        List<SkuPoster> skuPosterList = skuInfoVo.getSkuPosterList();
        for (SkuPoster skuPoster : skuPosterList) {
            skuPoster.setSkuId(skuInfo.getId());
        }
        skuPosterService.saveBatch(skuPosterList);

    }

    @Override
    public void check(Long skuId, Integer status) {
        // 更改发布状态
        SkuInfo skuInfoUp = new SkuInfo();
        skuInfoUp.setId(skuId);
        skuInfoUp.setCheckStatus(status);
        baseMapper.updateById(skuInfoUp);
    }

    @Override
    public void publish(Long skuId, Integer status) {
        if (status == 1) {
            SkuInfo skuInfoUp = new SkuInfo();
            skuInfoUp.setId(skuId);
            skuInfoUp.setPublishStatus(1);
            skuInfoMapper.updateById(skuInfoUp);
            //TODO 商品上架 后续会完善：发送mq消息更新es数据
            rabbitService.sendMessage(MqConst.EXCHANGE_GOODS_DIRECT, MqConst.ROUTING_GOODS_UPPER, skuId);
        } else {
            SkuInfo skuInfoUp = new SkuInfo();
            skuInfoUp.setId(skuId);
            skuInfoUp.setPublishStatus(0);
            skuInfoMapper.updateById(skuInfoUp);
            //TODO 商品下架 后续会完善：发送mq消息更新es数据
            rabbitService.sendMessage(MqConst.EXCHANGE_GOODS_DIRECT, MqConst.ROUTING_GOODS_LOWER, skuId);
        }
    }

    @Override
    public void isNewPerson(Long skuId, Integer status) {
        SkuInfo skuInfoUp = new SkuInfo();
        skuInfoUp.setId(skuId);
        skuInfoUp.setIsNewPerson(status);
        skuInfoMapper.updateById(skuInfoUp);
    }

    @Override
    public List<SkuInfo> findAllSkunInfoList(List<Long> list) {
        if(list==null || list.isEmpty()){
            return new ArrayList<>();
        }
        return this.listByIds(list);
    }

    @Override
    public List<SkuInfo> findSkuInfoByKeyword(String keyword) {
        return skuInfoService.list(new LambdaQueryWrapper<SkuInfo>().like(
                SkuInfo::getSkuName,keyword
        ));
    }

    @Override
    public List<SkuInfo> findNewPersonList() {
        IPage<SkuInfo> page = new Page<>(1,3);
        LambdaQueryWrapper<SkuInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SkuInfo::getIsNewPerson,1);
        wrapper.eq(SkuInfo::getPublishStatus,1);
        wrapper.orderByDesc(SkuInfo::getStock);
        IPage<SkuInfo> iPage = baseMapper.selectPage(page, wrapper);
        List<SkuInfo> skuInfos = iPage.getRecords();
        return skuInfos;

    }

    @Override
    public SkuInfoVo getSkuInfoVo(Long skuId) {

        SkuInfoVo skuInfoVo = skuInfoService.getSkuById(skuId);
        return skuInfoVo;

    }


}
