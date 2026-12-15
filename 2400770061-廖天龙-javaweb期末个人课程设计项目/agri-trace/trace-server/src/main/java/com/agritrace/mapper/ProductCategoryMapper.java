package com.agritrace.mapper;

import com.agritrace.entity.ProductCategory;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ProductCategoryMapper extends BaseMapper<ProductCategory> {

    List<ProductCategory> selectAll();

    int countChildren(@Param("parentId") Long parentId);

    int countProducts(@Param("categoryId") Long categoryId);
}
