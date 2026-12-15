package com.agritrace.service.impl;

import com.agritrace.common.PageResult;
import com.agritrace.common.RoleEnum;
import com.agritrace.common.UserContext;
import com.agritrace.dto.PasswordDTO;
import com.agritrace.dto.UserQuery;
import com.agritrace.dto.UserUpdateDTO;
import com.agritrace.entity.SysUser;
import com.agritrace.exception.BusinessException;
import com.agritrace.mapper.SysUserMapper;
import com.agritrace.service.UserService;
import com.agritrace.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final String DEFAULT_PASSWORD = "123456";

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public PageResult<UserVO> page(UserQuery query) {
        long total = userMapper.countPage(query);
        List<UserVO> list = total == 0 ? List.of() : userMapper.selectVoPage(query);
        list.forEach(vo -> vo.setRoleName(RoleEnum.labelOf(vo.getRole())));
        return PageResult.of(total, query, list);
    }

    @Override
    public UserVO detail(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        return AuthServiceImpl.toVO(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw BusinessException.badRequest("状态值只能是 0 或 1");
        }
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        if (id.equals(UserContext.getUserId()) && status == 1) {
            throw BusinessException.conflict("不能禁用当前登录账号");
        }
        userMapper.updateStatus(id, status);
        log.info("用户状态变更: id={}, status={}", id, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(Long id, String role) {
        if (!RoleEnum.isValid(role)) {
            throw BusinessException.badRequest("角色不合法");
        }
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        if (id.equals(UserContext.getUserId())) {
            // 防止管理员误操作把自己降级后无人可管理
            throw BusinessException.conflict("不能变更当前登录账号的角色");
        }
        if (role.equals(user.getRole())) {
            return;
        }
        if (RoleEnum.ADMIN.name().equals(user.getRole())
                && userMapper.countByRole(RoleEnum.ADMIN.name()) <= 1) {
            throw BusinessException.conflict("系统至少需要保留一名管理员");
        }
        userMapper.updateRole(id, role);
        // 拦截器每次请求都按数据库角色鉴权，因此旧令牌在下一次请求即按新角色生效
        log.info("用户角色变更: id={}, {} -> {}, 操作人={}", id, user.getRole(), role,
                UserContext.getUserId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(UserUpdateDTO dto) {
        SysUser user = new SysUser();
        user.setId(UserContext.getUserId());
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setOrgName(dto.getOrgName());
        user.setAvatar(dto.getAvatar());
        userMapper.updateProfile(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(PasswordDTO dto) {
        Long userId = UserContext.getUserId();
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPasswordHash())) {
            throw BusinessException.badRequest("原密码不正确");
        }
        if (dto.getOldPassword().equals(dto.getNewPassword())) {
            throw BusinessException.badRequest("新密码不能与原密码相同");
        }
        userMapper.updatePassword(userId, passwordEncoder.encode(dto.getNewPassword()));
        log.info("用户修改密码: id={}", userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long id) {
        if (userMapper.selectById(id) == null) {
            throw BusinessException.notFound("用户不存在");
        }
        userMapper.updatePassword(id, passwordEncoder.encode(DEFAULT_PASSWORD));
        log.info("管理员重置密码: id={}", id);
    }

    @Override
    public long countAll() {
        return userMapper.countAll();
    }
}
