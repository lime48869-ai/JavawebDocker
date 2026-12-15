package com.agritrace.service.impl;

import com.agritrace.common.ResultCode;
import com.agritrace.common.RoleEnum;
import com.agritrace.common.UserContext;
import com.agritrace.dto.LoginDTO;
import com.agritrace.dto.RegisterDTO;
import com.agritrace.entity.SysUser;
import com.agritrace.exception.BusinessException;
import com.agritrace.mapper.SysUserMapper;
import com.agritrace.service.AuthService;
import com.agritrace.utils.JwtUtils;
import com.agritrace.vo.LoginVO;
import com.agritrace.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Override
    public LoginVO login(LoginDTO dto) {
        SysUser user = userMapper.selectByUsername(dto.getUsername().trim());
        // 统一提示，避免暴露"用户是否存在"
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 1) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号已被禁用，请联系管理员");
        }

        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setExpiresIn(jwtUtils.getExpireSeconds());
        vo.setUser(toVO(user));
        log.info("用户登录成功: {} ({})", user.getUsername(), user.getRole());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO register(RegisterDTO dto) {
        if (userMapper.selectByUsername(dto.getUsername()) != null) {
            throw BusinessException.conflict("用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername().trim());
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        // 安全兜底：无论请求体传什么，公开注册一律落为普通消费者，
        // 经营/监管角色只能由管理员通过 /api/users/{id}/role 授予。
        user.setRole(RoleEnum.CONSUMER.name());
        user.setPhone(dto.getPhone());
        user.setOrgName(dto.getOrgName());
        user.setStatus(0);
        userMapper.insert(user);
        log.info("新用户注册: {} ({})", user.getUsername(), user.getRole());
        return toVO(user);
    }

    @Override
    public UserVO currentUser() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        }
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户不存在");
        }
        return toVO(user);
    }

    static UserVO toVO(SysUser user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRole(user.getRole());
        vo.setRoleName(RoleEnum.labelOf(user.getRole()));
        vo.setPhone(user.getPhone());
        vo.setOrgName(user.getOrgName());
        vo.setAvatar(user.getAvatar());
        vo.setStatus(user.getStatus());
        vo.setCreatedAt(user.getCreatedAt());
        return vo;
    }
}
