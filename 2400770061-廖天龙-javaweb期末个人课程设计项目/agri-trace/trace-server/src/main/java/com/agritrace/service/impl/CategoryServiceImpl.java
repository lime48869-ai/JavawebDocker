package com.agritrace.service.impl;

import com.agritrace.dto.CategoryDTO;
import com.agritrace.entity.ProductCategory;
import com.agritrace.exception.BusinessException;
import com.agritrace.mapper.ProductCategoryMapper;
import com.agritrace.service.CategoryService;
import com.agritrace.vo.CategoryTreeVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final ProductCategoryMapper categoryMapper;

    @Override
    public List<CategoryTreeVO> tree() {
        List<ProductCategory> all = categoryMapper.selectAll();
        Map<Long, List<ProductCategory>> grouped = all.stream()
                .collect(Collectors.groupingBy(c -> c.getParentId() == null ? 0L : c.getParentId()));

        // 根节点：parentId 为 0 或父节点已不存在（容错）
        List<CategoryTreeVO> roots = new ArrayList<>();
        for (ProductCategory c : all) {
            boolean isRoot = c.getParentId() == null || c.getParentId() == 0
                    || all.stream().noneMatch(p -> p.getId().equals(c.getParentId()));
            if (isRoot) {
                roots.add(build(c, grouped));
            }
        }
        roots.sort(Comparator.comparing(v -> v.getSort() == null ? 0 : v.getSort()));
        return roots;
    }

    private CategoryTreeVO build(ProductCategory c, Map<Long, List<ProductCategory>> grouped) {
        CategoryTreeVO vo = new CategoryTreeVO();
        vo.setId(c.getId());
        vo.setName(c.getName());
        vo.setParentId(c.getParentId());
        vo.setSort(c.getSort());
        vo.setIcon(c.getIcon());
        List<ProductCategory> children = grouped.getOrDefault(c.getId(), List.of());
        children.stream()
                .sorted(Comparator.comparing(x -> x.getSort() == null ? 0 : x.getSort()))
                .forEach(child -> vo.getChildren().add(build(child, grouped)));
        return vo;
    }

    @Override
    public List<ProductCategory> list() {
        return categoryMapper.selectAll();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(CategoryDTO dto) {
        ProductCategory category = new ProductCategory();
        category.setName(dto.getName());
        category.setParentId(dto.getParentId() == null ? 0L : dto.getParentId());
        category.setSort(dto.getSort() == null ? 0 : dto.getSort());
        category.setIcon(dto.getIcon());
        categoryMapper.insert(category);
        return category.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(CategoryDTO dto) {
        if (dto.getId() == null) {
            throw BusinessException.badRequest("缺少品类 id");
        }
        if (categoryMapper.selectById(dto.getId()) == null) {
            throw BusinessException.notFound("品类不存在");
        }
        if (dto.getId().equals(dto.getParentId())) {
            throw BusinessException.conflict("父级品类不能是自己");
        }
        ProductCategory category = new ProductCategory();
        category.setId(dto.getId());
        category.setName(dto.getName());
        category.setParentId(dto.getParentId());
        category.setSort(dto.getSort());
        category.setIcon(dto.getIcon());
        categoryMapper.updateById(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (categoryMapper.selectById(id) == null) {
            throw BusinessException.notFound("品类不存在");
        }
        if (categoryMapper.countChildren(id) > 0) {
            throw BusinessException.conflict("该品类下还有子品类，请先删除子品类");
        }
        if (categoryMapper.countProducts(id) > 0) {
            throw BusinessException.conflict("该品类下还有产品，无法删除");
        }
        categoryMapper.deleteById(id);
        log.info("删除品类: id={}", id);
    }
}
