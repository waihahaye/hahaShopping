package com.atguigu.ssyx.activity.service.impl;

import com.atguigu.ssyx.activity.mapper.ActivityRuleMapper;
import com.atguigu.ssyx.activity.mapper.ActivitySkuMapper;
import com.atguigu.ssyx.activity.service.ActivityInfoService;

import com.atguigu.ssyx.activity.mapper.ActivityInfoMapper;
import com.atguigu.ssyx.activity.service.CouponInfoService;
import com.atguigu.ssyx.client.ProductFeignClient;
import com.atguigu.ssyx.common.enums.ActivityType;
import com.atguigu.ssyx.common.model.activity.*;
import com.atguigu.ssyx.common.model.order.CartInfo;
import com.atguigu.ssyx.common.model.product.SkuInfo;
import com.atguigu.ssyx.common.vo.activity.ActivityRuleVo;
import com.atguigu.ssyx.common.vo.order.CartInfoVo;
import com.atguigu.ssyx.common.vo.order.OrderConfirmVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.api.R;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sun.org.apache.xerces.internal.impl.dv.dtd.ENTITYDatatypeValidator;
import org.omg.IOP.ENCODING_CDR_ENCAPS;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 活动表 服务实现类
 * </p>
 *
 * @author waihaha
 * @since 2025-10-14
 */
@Service
public class ActivityInfoServiceImpl extends ServiceImpl<ActivityInfoMapper, ActivityInfo> implements ActivityInfoService {
    @Resource
    ActivityRuleMapper activityRuleMapper;
    @Resource
    ActivityInfoMapper activityInfoMapper;
    @Resource
    ActivitySkuMapper activitySkuMapper;

    @Resource
    ProductFeignClient productFeignClient;
    @Resource
    CouponInfoService couponInfoService;

    @Override
    public OrderConfirmVo findCartActivityAndCoupon(List<CartInfo> cartInfoList, Long userId) {
        //获取购物车的购物项对应的活动规则，根据活动规则进行分组
        List<CartInfoVo> cartInfoVoList = this.findCartActivityList(cartInfoList);
        //计算参与活动之后减去的总金额
        BigDecimal activityReduceAmount = cartInfoVoList.stream().filter(cartInfoVo -> cartInfoVo.getActivityRule() != null)
                .map(cartInfoVo -> cartInfoVo.getActivityRule().getReduceAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        //获取购物车项对应可以使用的优惠券列表
        List<CouponInfo> couponInfoList = couponInfoService.findCartCouponInfo(cartInfoList, userId);

        //计算商品使用优惠券后优惠的金额，一次只能使用一张
        BigDecimal couponReduceAmount = new BigDecimal(0);
        if (!CollectionUtils.isEmpty(couponInfoList)) {
            couponReduceAmount = couponInfoList.stream()
                    .filter(couponInfo -> couponInfo.getIsOptimal().intValue() == 1)
                    .map(couponInfo -> couponInfo.getAmount())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

        }
        //没有参与活动的总金额
        BigDecimal PreAmount = cartInfoList.stream().filter(cartInfo -> cartInfo.getIsChecked() == 1)
                .map(cartInfo -> cartInfo.getCartPrice().multiply(new BigDecimal(cartInfo.getSkuNum())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        //参与活动后的金额
        BigDecimal EndAmount = PreAmount.subtract(activityReduceAmount).subtract(couponReduceAmount);

        OrderConfirmVo orderTradeVo = new OrderConfirmVo();
        orderTradeVo.setCarInfoVoList(cartInfoVoList);
        orderTradeVo.setActivityReduceAmount(activityReduceAmount);
        orderTradeVo.setCouponInfoList(couponInfoList);
        orderTradeVo.setCouponReduceAmount(couponReduceAmount);
        orderTradeVo.setOriginalTotalAmount(PreAmount);
        orderTradeVo.setTotalAmount(EndAmount);
        return orderTradeVo;
    }

    @Override
    //获取购物车的购物项对应的活动规则，根据活动规则进行分组
    public List<CartInfoVo> findCartActivityList(List<CartInfo> cartInfoList) {
        ArrayList<CartInfoVo> cartInfoVoList = new ArrayList<>();
        List<Long> SkuIdList = cartInfoList.stream().map(CartInfo::getSkuId).collect(Collectors.toList());
        List<ActivitySku> activitySkuList = baseMapper.findActivitySku(SkuIdList);
        Map<Long, Set<Long>> activityIdToSkuIdListMap = activitySkuList.stream().collect(Collectors.groupingBy(ActivitySku::getActivityId, Collectors
                        .mapping(ActivitySku::getSkuId, Collectors
                                .toSet()
                        )
                )
        );

        Map<Long, List<ActivityRule>> ActivityRuleMap = new HashMap<>();

        Set<Long> ActivityIdlist = activitySkuList.stream().map(ActivitySku::getActivityId).collect(Collectors.toSet());
        if(!CollectionUtils.isEmpty(ActivityIdlist)) {
            LambdaQueryWrapper<ActivityRule> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(ActivityRule::getActivityId, ActivityIdlist);
            wrapper.orderByDesc(ActivityRule::getConditionAmount, ActivityRule::getConditionNum);
            //获取所有活动对应的规则列表
            List<ActivityRule> activityRuleList = activityRuleMapper.selectList(wrapper);
            //根据活动id分组放入map中
             ActivityRuleMap = activityRuleList.stream().collect(
                    Collectors.groupingBy(activityRule -> activityRule.getActivityId())

            );
        }

        Set<Long> activitySkuIdSet = new HashSet<>();
        Iterator<Map.Entry<Long, Set<Long>>> iterator = activityIdToSkuIdListMap.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Long, Set<Long>> entry = iterator.next();
            Long ActivityId = entry.getKey();
            Set<Long> SkuIds = entry.getValue();
            //获取当前活动对应可以优惠的购物项列表
            List<CartInfo> CurrentCartinfos = cartInfoList.stream().filter(cartInfo -> SkuIds.contains(cartInfo.getSkuId())).collect(Collectors.toList());
            BigDecimal activityTotalAmount = this.computeTotalAmount(CurrentCartinfos);
            //当前活动的购物项总个数
            Integer activityTotalNum = this.computeCartNum(CurrentCartinfos);
            //计算当前活动对应的最优规则
            //活动当前活动对应的规则
            List<ActivityRule> currentActivityRuleList = ActivityRuleMap.get(ActivityId);
            ActivityType activityType = currentActivityRuleList.get(0).getActivityType();
            ActivityRule optimalActivityRule = null;
            if (activityType == ActivityType.FULL_REDUCTION) {
                optimalActivityRule = this.computeFullReduction(activityTotalAmount, currentActivityRuleList);
            } else {
                optimalActivityRule = this.computeFullDiscount(activityTotalNum, activityTotalAmount, currentActivityRuleList);
            }
            CartInfoVo carInfoVo = new CartInfoVo();
            carInfoVo.setCartInfoList(CurrentCartinfos);
            carInfoVo.setActivityRule(optimalActivityRule);
            cartInfoVoList.add(carInfoVo);
            //记录
            activitySkuIdSet.addAll(SkuIds);
        }
        //获取没有活动的购物项放入list中
        SkuIdList.removeAll(activitySkuIdSet);
        if(!CollectionUtils.isEmpty(SkuIdList)) {
            //获取skuId对应的购物项
            Map<Long, CartInfo> skuIdToCartInfoMap = cartInfoList.stream().collect(Collectors.toMap(CartInfo::getSkuId, CartInfo->CartInfo));
            CartInfoVo carInfoVo = new CartInfoVo();
            carInfoVo.setActivityRule(null);
            List<CartInfo> currentCartInfoList = new ArrayList<>();
            for(Long skuId : SkuIdList) {
                currentCartInfoList.add(skuIdToCartInfoMap.get(skuId));
            }
            carInfoVo.setCartInfoList(currentCartInfoList);
            cartInfoVoList.add(carInfoVo);
        }

        return cartInfoVoList;
    }


    @Override
    public IPage<ActivityInfo> pageList(Page<ActivityInfo> infoPage) {
        IPage<ActivityInfo> page = baseMapper.selectPage(infoPage, null);
        List<ActivityInfo> records = page.getRecords();
        records.stream().forEach(item -> {
            item.setActivityTypeString(item.getActivityType().getComment());
        });
        return page;
    }

    @Override
    public Map<String, Object> findActivityRuleList(Long id) {
        HashMap<String, Object> result = new HashMap<>();
        LambdaQueryWrapper<ActivityRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityRule::getActivityId, id);
        List<ActivityRule> activityRules = activityRuleMapper.selectList(wrapper);
        result.put("activityRuleList", activityRules);

        LambdaQueryWrapper<ActivitySku> wrapper1 = new LambdaQueryWrapper<>();
        wrapper1.eq(ActivitySku::getActivityId, id);
        List<ActivitySku> activitySkus = activitySkuMapper.selectList(wrapper1);
        List<Long> list = activitySkus.stream().map(ActivitySku::getSkuId).collect(Collectors.toList());
        List<SkuInfo> allSkunInfoList = productFeignClient.findAllSkunInfoList(list);
        result.put("skuInfoList", allSkunInfoList);
        return result;
    }

    @Override
    public void saveActivityRule(ActivityRuleVo activityRuleVo) {
        Long activityId = activityRuleVo.getActivityId();
        List<ActivityRule> activityRuleList = activityRuleVo.getActivityRuleList();
        activityRuleMapper.delete(new LambdaQueryWrapper<ActivityRule>().eq(ActivityRule::getActivityId, activityId));
        List<ActivitySku> activitySkuList = activityRuleVo.getActivitySkuList();
        activitySkuMapper.delete(new LambdaQueryWrapper<ActivitySku>().eq(ActivitySku::getActivityId, activityId));
        ActivityInfo activityInfo = activityInfoMapper.selectById(activityId);
        for (ActivityRule activityRule : activityRuleList) {
            activityRule.setActivityId(activityId);
            activityRule.setActivityType(activityInfo.getActivityType());
            activityRuleMapper.insert(activityRule);
        }
        for (ActivitySku activitySku : activitySkuList) {
            activitySku.setActivityId(activityRuleVo.getActivityId());
            activitySkuMapper.insert(activitySku);
        }

    }

    @Override
    public List<SkuInfo> findSkuInfoByKeyword(String keyword) {
        List<SkuInfo> skuInfoList = productFeignClient.findSkuInfoByKeyword(keyword);
        if (skuInfoList.size() == 0) {
            return skuInfoList;
        }
        List<Long> list = skuInfoList.stream().map(SkuInfo::getId).collect(Collectors.toList());

        List<Long> existSkuInfoList = baseMapper.findSkuInfoByKeyword(list);
        List<SkuInfo> skuInfos = new ArrayList<>();
        for (SkuInfo skuInfo : skuInfoList) {
            if (!existSkuInfoList.contains(skuInfo.getId())) {
                skuInfos.add(skuInfo);
            }
        }
        return skuInfos;
    }

    @Override
    public Map<Long, List<String>> search(List<Long> skuIdList) {
        Map<Long, List<String>> result = new HashMap<>();
        skuIdList.forEach(skuId -> {
            List<ActivityRule> activityRules = baseMapper.findActivityRule(skuId);
            if (!CollectionUtils.isEmpty(activityRules)) {
                List<String> ruleName = new ArrayList<>();
                for (ActivityRule activityRule : activityRules) {
                    ruleName.add(this.getRuleDesc(activityRule));
                }
                result.put(skuId, ruleName);
            }
        });
        return result;
    }

    @Override
    public Map<String, Object> findActivityAndCoupon(Long skuId, Long userId) {
//一个sku只能有一个促销活动，一个活动有多个活动规则（如满赠，满100送10，满500送50）
        List<ActivityRule> activityRuleList = this.findActivityRule(skuId);

        //获取优惠券信息
        List<CouponInfo> couponInfoList = couponInfoService.findCouponInfo(skuId, userId);

        Map<String, Object> map = new HashMap<>();
        map.put("activityRuleList", activityRuleList);
        map.put("couponInfoList", couponInfoList);
        return map;
    }

    @Override
    public List<ActivityRule> findActivityRule(Long skuId) {
        List<ActivityRule> activityRuleList = baseMapper.findActivityRule(skuId);
        for (ActivityRule activityRule : activityRuleList) {
            String ruleDesc = this.getRuleDesc(activityRule);
            activityRule.setRuleDesc(ruleDesc);
        }
        return activityRuleList;

    }


    private String getRuleDesc(ActivityRule activityRule) {
        ActivityType activityType = activityRule.getActivityType();
        StringBuffer ruleDesc = new StringBuffer();
        if (activityType == ActivityType.FULL_REDUCTION) {
            ruleDesc
                    .append("满")
                    .append(activityRule.getConditionAmount())
                    .append("元减")
                    .append(activityRule.getBenefitAmount())
                    .append("元");
        } else {
            ruleDesc
                    .append("满")
                    .append(activityRule.getConditionNum())
                    .append("元打")
                    .append(activityRule.getBenefitDiscount())
                    .append("折");
        }
        return ruleDesc.toString();
    }

    /**
     * 计算满量打折最优规则
     *
     * @param totalNum
     * @param activityRuleList //该活动规则skuActivityRuleList数据，已经按照优惠折扣从大到小排序了
     */
    private ActivityRule computeFullDiscount(Integer totalNum, BigDecimal totalAmount, List<ActivityRule> activityRuleList) {
        ActivityRule optimalActivityRule = null;
        //该活动规则skuActivityRuleList数据，已经按照优惠金额从大到小排序了
        for (ActivityRule activityRule : activityRuleList) {
            //如果订单项购买个数大于等于满减件数，则优化打折
            if (totalNum.intValue() >= activityRule.getConditionNum()) {
                BigDecimal skuDiscountTotalAmount = totalAmount.multiply(activityRule.getBenefitDiscount().divide(new BigDecimal("10")));
                BigDecimal reduceAmount = totalAmount.subtract(skuDiscountTotalAmount);
                activityRule.setReduceAmount(reduceAmount);
                optimalActivityRule = activityRule;
                break;
            }
        }
        if (null == optimalActivityRule) {
            //如果没有满足条件的取最小满足条件的一项
            optimalActivityRule = activityRuleList.get(activityRuleList.size() - 1);
            optimalActivityRule.setReduceAmount(new BigDecimal("0"));
            optimalActivityRule.setSelectType(1);

            StringBuffer ruleDesc = new StringBuffer()
                    .append("满")
                    .append(optimalActivityRule.getConditionNum())
                    .append("元打")
                    .append(optimalActivityRule.getBenefitDiscount())
                    .append("折，还差")
                    .append(totalNum - optimalActivityRule.getConditionNum())
                    .append("件");
            optimalActivityRule.setRuleDesc(ruleDesc.toString());
        } else {
            StringBuffer ruleDesc = new StringBuffer()
                    .append("满")
                    .append(optimalActivityRule.getConditionNum())
                    .append("元打")
                    .append(optimalActivityRule.getBenefitDiscount())
                    .append("折，已减")
                    .append(optimalActivityRule.getReduceAmount())
                    .append("元");
            optimalActivityRule.setRuleDesc(ruleDesc.toString());
            optimalActivityRule.setSelectType(2);
        }
        return optimalActivityRule;
    }

    /**
     * 计算满减最优规则
     *
     * @param totalAmount
     * @param activityRuleList //该活动规则skuActivityRuleList数据，已经按照优惠金额从大到小排序了
     */
    private ActivityRule computeFullReduction(BigDecimal totalAmount, List<ActivityRule> activityRuleList) {
        ActivityRule optimalActivityRule = null;
        //该活动规则skuActivityRuleList数据，已经按照优惠金额从大到小排序了
        for (ActivityRule activityRule : activityRuleList) {
            //如果订单项金额大于等于满减金额，则优惠金额
            if (totalAmount.compareTo(activityRule.getConditionAmount()) > -1) {
                //优惠后减少金额
                activityRule.setReduceAmount(activityRule.getBenefitAmount());
                optimalActivityRule = activityRule;
                break;
            }
        }
        if (null == optimalActivityRule) {
            //如果没有满足条件的取最小满足条件的一项
            optimalActivityRule = activityRuleList.get(activityRuleList.size() - 1);
            optimalActivityRule.setReduceAmount(new BigDecimal("0"));
            optimalActivityRule.setSelectType(1);

            StringBuffer ruleDesc = new StringBuffer()
                    .append("满")
                    .append(optimalActivityRule.getConditionAmount())
                    .append("元减")
                    .append(optimalActivityRule.getBenefitAmount())
                    .append("元，还差")
                    .append(totalAmount.subtract(optimalActivityRule.getConditionAmount()))
                    .append("元");
            optimalActivityRule.setRuleDesc(ruleDesc.toString());
        } else {
            StringBuffer ruleDesc = new StringBuffer()
                    .append("满")
                    .append(optimalActivityRule.getConditionAmount())
                    .append("元减")
                    .append(optimalActivityRule.getBenefitAmount())
                    .append("元，已减")
                    .append(optimalActivityRule.getReduceAmount())
                    .append("元");
            optimalActivityRule.setRuleDesc(ruleDesc.toString());
            optimalActivityRule.setSelectType(2);
        }
        return optimalActivityRule;
    }

    private BigDecimal computeTotalAmount(List<CartInfo> cartInfoList) {
        BigDecimal total = new BigDecimal("0");
        for (CartInfo cartInfo : cartInfoList) {
            //是否选中
            if (cartInfo.getIsChecked().intValue() == 1) {
                BigDecimal itemTotal = cartInfo.getCartPrice().multiply(new BigDecimal(cartInfo.getSkuNum()));
                total = total.add(itemTotal);
            }
        }
        return total;
    }

    private int computeCartNum(List<CartInfo> cartInfoList) {
        int total = 0;
        for (CartInfo cartInfo : cartInfoList) {
            //是否选中
            if (cartInfo.getIsChecked().intValue() == 1) {
                total += cartInfo.getSkuNum();
            }
        }
        return total;
    }
}