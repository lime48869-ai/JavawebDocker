package com.agritrace.mapper;

import com.agritrace.dto.ProductQuery;
import com.agritrace.entity.Product;
import com.agritrace.vo.ProductVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ProductMapper {

    Product selectById(@Param("id") Long id);

    ProductVO selectDetail(@Param("id") Long id);

    List<ProductVO> selectPage(@Param("q") ProductQuery query, @Param("producerId") Long producerId);

    long countPage(@Param("q") ProductQuery query, @Param("producerId") Long producerId);

    int insert(Product product);

    int update(Product product);

    int deleteById(@Param("id") Long id);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    long countAll();

    long countByProducer(@Param("producerId") Long producerId);

    long countByBase(@Param("baseId") Long baseId);
}
