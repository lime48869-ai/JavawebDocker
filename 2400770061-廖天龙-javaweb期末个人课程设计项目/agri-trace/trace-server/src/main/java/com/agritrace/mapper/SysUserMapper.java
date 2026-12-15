package com.agritrace.mapper;

import com.agritrace.dto.UserQuery;
import com.agritrace.entity.SysUser;
import com.agritrace.vo.UserVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysUserMapper extends BaseMapper<SysUser> {

    SysUser selectByUsername(@Param("username") String username);

    int updateProfile(SysUser user);

    int updatePassword(@Param("id") Long id, @Param("passwordHash") String passwordHash);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /** 角色授予/撤销：只能由管理员调用，调用方负责校验目标角色合法性 */
    int updateRole(@Param("id") Long id, @Param("role") String role);

    List<UserVO> selectVoPage(@Param("q") UserQuery query);

    long countPage(@Param("q") UserQuery query);

    long countAll();

    long countByRole(@Param("role") String role);
}
