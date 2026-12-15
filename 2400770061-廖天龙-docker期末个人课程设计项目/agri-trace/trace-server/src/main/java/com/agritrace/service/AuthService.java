package com.agritrace.service;

import com.agritrace.dto.LoginDTO;
import com.agritrace.dto.RegisterDTO;
import com.agritrace.vo.LoginVO;
import com.agritrace.vo.UserVO;

public interface AuthService {

    LoginVO login(LoginDTO dto);

    UserVO register(RegisterDTO dto);

    UserVO currentUser();
}
