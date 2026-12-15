package com.agritrace.mapper;

import com.agritrace.entity.FarmBase;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

public interface FarmBaseMapper extends BaseMapper<FarmBase> {

    long countAll();

    long countByManagerId(@Param("managerId") Long managerId);
}
