package com.agritrace.mapper;

import com.agritrace.entity.ProductCategory;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ProductCategoryMapper {

    List<ProductCategory> selectAll();

    ProductCategory selectById(@Param("id") Long id);

    int insert(ProductCategory category);

    int update(ProductCategory category);

    int deleteById(@Param("id") Long id);

    int countChildren(@Param("parentId") Long parentId);

    int countProducts(@Param("categoryId") Long categoryId);
}
