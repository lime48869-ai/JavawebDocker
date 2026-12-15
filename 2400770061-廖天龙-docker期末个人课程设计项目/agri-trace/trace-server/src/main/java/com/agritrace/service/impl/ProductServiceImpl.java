package com.agritrace.service.impl;

import com.agritrace.common.PageResult;
import com.agritrace.common.UserContext;
import com.agritrace.dto.ProductDTO;
import com.agritrace.dto.ProductQuery;
import com.agritrace.entity.Product;
import com.agritrace.exception.BusinessException;
import com.agritrace.mapper.ProductCategoryMapper;
import com.agritrace.mapper.ProductMapper;
import com.agritrace.mapper.TraceBatchMapper;
import com.agritrace.service.ProductService;
import com.agritrace.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final ProductCategoryMapper categoryMapper;
    private final TraceBatchMapper batchMapper;

    @Override
    public PageResult<ProductVO> page(ProductQuery query) {
        // 数据权限：企业默认只看自己的产品，管理员/监管员看全部
        Long producerId = null;
        if ("ENTERPRISE".equals(UserContext.getRole())) {
            producerId = UserContext.getUserId();
        } else if (Boolean.TRUE.equals(query.getOnlyMine())) {
            producerId = UserContext.getUserId();
        }
        long total = productMapper.countPage(query, producerId);
        List<ProductVO> list = total == 0 ? List.of() : productMapper.selectVoPage(query, producerId);
        return PageResult.of(total, query, list);
    }

    @Override
    public ProductVO detail(Long id) {
        ProductVO vo = productMapper.selectDetail(id);
        if (vo == null) {
            throw BusinessException.notFound("产品不存在");
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(ProductDTO dto) {
        if (categoryMapper.selectById(dto.getCategoryId()) == null) {
            throw BusinessException.badRequest("品类不存在");
        }
        Product product = new Product();
        product.setCategoryId(dto.getCategoryId());
        product.setProductName(dto.getProductName());
        product.setSpec(dto.getSpec());
        product.setUnit(dto.getUnit() == null || dto.getUnit().isBlank() ? "kg" : dto.getUnit());
        product.setBaseId(dto.getBaseId());
        product.setDescription(dto.getDescription());
        product.setCoverUrl(dto.getCoverUrl());
        product.setStatus(dto.getStatus() == null ? 0 : dto.getStatus());
        product.setProducerId(UserContext.isAdmin() && dto.getProducerId() != null
                ? dto.getProducerId() : UserContext.getUserId());
        productMapper.insert(product);
        log.info("新建产品: {} by {}", product.getProductName(), UserContext.getUserId());
        return product.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ProductDTO dto) {
        if (dto.getId() == null) {
            throw BusinessException.badRequest("缺少产品 id");
        }
        Product exists = productMapper.selectById(dto.getId());
        if (exists == null) {
            throw BusinessException.notFound("产品不存在");
        }
        checkPermission(exists);

        Product product = new Product();
        product.setId(dto.getId());
        product.setCategoryId(dto.getCategoryId());
        product.setProductName(dto.getProductName());
        product.setSpec(dto.getSpec());
        product.setUnit(dto.getUnit());
        product.setBaseId(dto.getBaseId());
        product.setDescription(dto.getDescription());
        product.setCoverUrl(dto.getCoverUrl());
        product.setStatus(dto.getStatus());
        productMapper.updateById(product);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Product exists = productMapper.selectById(id);
        if (exists == null) {
            throw BusinessException.notFound("产品不存在");
        }
        checkPermission(exists);
        if (batchMapper.countByProduct(id) > 0) {
            throw BusinessException.conflict("该产品已关联生产批次，无法删除，可改为下架");
        }
        productMapper.deleteById(id);
        log.info("删除产品: id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw BusinessException.badRequest("状态值只能是 0（上架）或 1（下架）");
        }
        Product exists = productMapper.selectById(id);
        if (exists == null) {
            throw BusinessException.notFound("产品不存在");
        }
        checkPermission(exists);
        productMapper.updateStatus(id, status);
    }

    private void checkPermission(Product product) {
        if (UserContext.isAdmin()) {
            return;
        }
        if (!product.getProducerId().equals(UserContext.getUserId())) {
            throw BusinessException.forbidden("只能操作本企业的产品");
        }
    }
}
