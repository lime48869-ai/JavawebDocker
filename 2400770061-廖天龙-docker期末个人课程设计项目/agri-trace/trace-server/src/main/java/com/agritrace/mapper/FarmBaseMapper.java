package com.agritrace.mapper;

import com.agritrace.entity.FarmBase;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface FarmBaseMapper {

    FarmBase selectById(@Param("id") Long id);

    /**
     * @param managerId 为空表示查询全部（管理员）
     * @param keyword   基地名称/位置模糊匹配
     */
    List<FarmBase> selectList(@Param("managerId") Long managerId, @Param("keyword") String keyword);

    int insert(FarmBase base);

    int update(FarmBase base);

    int deleteById(@Param("id") Long id);

    long countAll();

    long countByManagerId(@Param("managerId") Long managerId);
}
