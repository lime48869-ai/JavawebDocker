package com.agritrace.service.impl;

import com.agritrace.common.UserContext;
import com.agritrace.dto.BaseDTO;
import com.agritrace.entity.FarmBase;
import com.agritrace.exception.BusinessException;
import com.agritrace.mapper.FarmBaseMapper;
import com.agritrace.mapper.ProductMapper;
import com.agritrace.mapper.TraceBatchMapper;
import com.agritrace.service.BaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BaseServiceImpl implements BaseService {

    private final FarmBaseMapper baseMapper;
    private final ProductMapper productMapper;
    private final TraceBatchMapper batchMapper;

    @Override
    public List<FarmBase> list(String keyword) {
        // 数据权限：农户只看自己的基地；企业与管理员可查看全部（便于为产品选择产地）
        Long managerId = "FARMER".equals(UserContext.getRole()) ? UserContext.getUserId() : null;
        return baseMapper.selectList(managerId, keyword);
    }

    @Override
    public FarmBase detail(Long id) {
        FarmBase base = baseMapper.selectById(id);
        if (base == null) {
            throw BusinessException.notFound("基地不存在");
        }
        checkPermission(base);
        return base;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(BaseDTO dto) {
        FarmBase base = new FarmBase();
        base.setBaseName(dto.getBaseName());
        base.setLocation(dto.getLocation());
        base.setArea(dto.getArea());
        base.setDescription(dto.getDescription());
        base.setManagerId(resolveManagerId(dto.getManagerId()));
        baseMapper.insert(base);
        log.info("新建基地: {} by {}", base.getBaseName(), UserContext.getUserId());
        return base.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(BaseDTO dto) {
        if (dto.getId() == null) {
            throw BusinessException.badRequest("缺少基地 id");
        }
        FarmBase exists = baseMapper.selectById(dto.getId());
        if (exists == null) {
            throw BusinessException.notFound("基地不存在");
        }
        checkPermission(exists);

        FarmBase base = new FarmBase();
        base.setId(dto.getId());
        base.setBaseName(dto.getBaseName());
        base.setLocation(dto.getLocation());
        base.setArea(dto.getArea());
        base.setDescription(dto.getDescription());
        if (UserContext.isAdmin() && dto.getManagerId() != null) {
            base.setManagerId(dto.getManagerId());
        }
        baseMapper.update(base);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        FarmBase exists = baseMapper.selectById(id);
        if (exists == null) {
            throw BusinessException.notFound("基地不存在");
        }
        checkPermission(exists);
        if (productMapper.countByBase(id) > 0) {
            throw BusinessException.conflict("该基地下仍有产品，无法删除");
        }
        if (batchMapper.countByBase(id) > 0) {
            throw BusinessException.conflict("该基地下仍有生产批次，无法删除");
        }
        baseMapper.deleteById(id);
        log.info("删除基地: id={}", id);
    }

    private Long resolveManagerId(Long given) {
        if (UserContext.isAdmin() && given != null) {
            return given;
        }
        return UserContext.getUserId();
    }

    private void checkPermission(FarmBase base) {
        if (UserContext.isAdmin()) {
            return;
        }
        if (!base.getManagerId().equals(UserContext.getUserId())) {
            throw BusinessException.forbidden("只能操作自己负责的基地");
        }
    }
}
