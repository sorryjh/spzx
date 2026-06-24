package com.atguigu.spzx.product.service.impl;

import com.atguigu.spzx.feign.user.UserFeignClient;
import com.atguigu.spzx.model.entity.product.ProductSku;
import com.atguigu.spzx.product.mapper.ProductSkuMapper;
import com.atguigu.spzx.product.service.RecommendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendServiceImpl implements RecommendService {

    private static final double BROWSE_WEIGHT = 1.0;
    private static final double COLLECT_WEIGHT = 3.0;
    private static final double CATEGORY_MATCH_WEIGHT = 1.0;
    private static final double BRAND_MATCH_WEIGHT = 0.5;
    private static final double HOT_SCORE_WEIGHT = 0.2;

    @Autowired
    private UserFeignClient userFeignClient;

    @Autowired
    private ProductSkuMapper productSkuMapper;

    @Override
    public List<ProductSku> getRecommendProductSkuList(Long userId) {
        Map<String, List<Long>> behaviorData = userFeignClient.getUserBehaviorSkuIds(userId);
        List<Long> browseSkuIds = behaviorData.getOrDefault("browseSkuIds", Collections.emptyList());
        List<Long> collectSkuIds = behaviorData.getOrDefault("collectSkuIds", Collections.emptyList());

        if (browseSkuIds.isEmpty() && collectSkuIds.isEmpty()) {
            return null;
        }

        List<Long> allBehaviorSkuIds = new ArrayList<>();
        allBehaviorSkuIds.addAll(browseSkuIds);
        allBehaviorSkuIds.addAll(collectSkuIds);
        allBehaviorSkuIds = allBehaviorSkuIds.stream().distinct().collect(Collectors.toList());

        List<Map<String, Object>> productInfoList = productSkuMapper.findProductInfoBySkuIds(allBehaviorSkuIds);
        if (productInfoList.isEmpty()) {
            return null;
        }

        Map<Long, Double> categoryWeightMap = new HashMap<>();
        Map<Long, Double> brandWeightMap = new HashMap<>();

        Set<Long> browseSet = new HashSet<>(browseSkuIds);
        Set<Long> collectSet = new HashSet<>(collectSkuIds);

        for (Map<String, Object> info : productInfoList) {
            Long skuId = ((Number) info.get("skuId")).longValue();
            Long category3Id = info.get("category3Id") != null ? ((Number) info.get("category3Id")).longValue() : null;
            Long brandId = info.get("brandId") != null ? ((Number) info.get("brandId")).longValue() : null;

            double weight = 0;
            if (browseSet.contains(skuId)) weight += BROWSE_WEIGHT;
            if (collectSet.contains(skuId)) weight += COLLECT_WEIGHT;

            if (category3Id != null) {
                categoryWeightMap.merge(category3Id, weight, Double::sum);
            }
            if (brandId != null) {
                brandWeightMap.merge(brandId, weight, Double::sum);
            }
        }

        if (categoryWeightMap.isEmpty() && brandWeightMap.isEmpty()) {
            return null;
        }

        List<Long> category3Ids = categoryWeightMap.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(10)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        List<Long> brandIds = brandWeightMap.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(5)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        if (category3Ids.isEmpty()) category3Ids.add(-1L);
        if (brandIds.isEmpty()) brandIds.add(-1L);

        Set<Long> excludeSkuIds = new HashSet<>(collectSkuIds);
        List<ProductSku> candidates = productSkuMapper.findRecommendCandidates(
                category3Ids, brandIds, new ArrayList<>(excludeSkuIds));

        if (candidates.isEmpty()) {
            return null;
        }

        candidates.sort((a, b) -> {
            double scoreA = calculateScore(a, categoryWeightMap, brandWeightMap);
            double scoreB = calculateScore(b, categoryWeightMap, brandWeightMap);
            return Double.compare(scoreB, scoreA);
        });

        return candidates.stream().limit(20).collect(Collectors.toList());
    }

    private double calculateScore(ProductSku sku, Map<Long, Double> categoryWeightMap, Map<Long, Double> brandWeightMap) {
        double score = 0;

        // Note: category3Id and brandId are on the Product entity, not ProductSku.
        // The candidates query already filters by category/brand, so we use saleNum as the primary score.
        // In a more sophisticated version, we'd join with Product to get category/brand for scoring.

        score += Math.log(sku.getSaleNum() + 1) * HOT_SCORE_WEIGHT;

        return score;
    }
}
