package com.agritrace.mapper;

import com.agritrace.dto.ProductQuery;
import com.agritrace.entity.Product;
import com.agritrace.vo.ProductVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ProductMapper extends BaseMapper<Product> {

    ProductVO selectDetail(@Param("id") Long id);

    List<ProductVO> selectVoPage(@Param("q") ProductQuery query, @Param("producerId") Long producerId);

    long countPage(@Param("q") ProductQuery query, @Param("producerId") Long producerId);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    long countAll();

    long countByProducer(@Param("producerId") Long producerId);

    long countByBase(@Param("baseId") Long baseId);
}
