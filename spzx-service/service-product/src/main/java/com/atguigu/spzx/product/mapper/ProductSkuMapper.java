package com.atguigu.spzx.product.mapper;

import com.atguigu.spzx.model.dto.h5.ProductSkuDto;
import com.atguigu.spzx.model.entity.product.ProductSku;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface ProductSkuMapper {
    List<ProductSku> findProductSkuSale();

    ProductSku getById(Long skuId);

    List<ProductSku> findByProductId(Long productId);

    List<ProductSku> findByPage(ProductSkuDto productSkuDto);

    void updateSale(Long skuId, Integer num);

    List<Map<String, Object>> findProductInfoBySkuIds(@Param("skuIds") List<Long> skuIds);

    List<ProductSku> findRecommendCandidates(@Param("category3Ids") List<Long> category3Ids,
                                              @Param("brandIds") List<Long> brandIds,
                                              @Param("excludeSkuIds") List<Long> excludeSkuIds);
}
