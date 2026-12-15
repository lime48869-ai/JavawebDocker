package com.agritrace.service;

import com.agritrace.common.PageResult;
import com.agritrace.dto.ProductDTO;
import com.agritrace.dto.ProductQuery;
import com.agritrace.vo.ProductVO;

public interface ProductService {

    PageResult<ProductVO> page(ProductQuery query);

    ProductVO detail(Long id);

    Long create(ProductDTO dto);

    void update(ProductDTO dto);

    void delete(Long id);

    void updateStatus(Long id, Integer status);
}
