package com.agritrace.service;

import com.agritrace.common.PageResult;
import com.agritrace.dto.PasswordDTO;
import com.agritrace.dto.UserQuery;
import com.agritrace.dto.UserUpdateDTO;
import com.agritrace.vo.UserVO;

public interface UserService {

    PageResult<UserVO> page(UserQuery query);

    UserVO detail(Long id);

    void updateStatus(Long id, Integer status);

    /** 管理员授予/变更角色（公开注册不再允许自选经营与监管角色） */
    void updateRole(Long id, String role);

    void updateProfile(UserUpdateDTO dto);

    void changePassword(PasswordDTO dto);

    /** 管理员重置密码为默认值 */
    void resetPassword(Long id);

    long countAll();
}
