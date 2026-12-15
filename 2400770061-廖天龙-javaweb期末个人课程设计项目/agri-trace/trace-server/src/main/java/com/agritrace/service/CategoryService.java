package com.agritrace.service;

import com.agritrace.dto.CategoryDTO;
import com.agritrace.entity.ProductCategory;
import com.agritrace.vo.CategoryTreeVO;

import java.util.List;

public interface CategoryService {

    List<CategoryTreeVO> tree();

    List<ProductCategory> list();

    Long create(CategoryDTO dto);

    void update(CategoryDTO dto);

    void delete(Long id);
}
