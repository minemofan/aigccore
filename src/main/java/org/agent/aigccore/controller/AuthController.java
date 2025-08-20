package org.agent.aigccore.controller;

import org.agent.aigccore.model.dto.ChangePasswordRequestDTO;
import org.agent.aigccore.model.dto.LoginRequestDTO;
import org.agent.aigccore.model.dto.ResponseDTO;
import org.agent.aigccore.model.po.UserInfoPO;
import org.agent.aigccore.model.vo.UserVO;
import org.agent.aigccore.service.AuthService;
import org.agent.aigccore.service.UserService;
import org.agent.aigccore.utils.UserConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private UserService userService;
    
    /**
     * 用户登录接口
     *
     * @param loginRequest 登录请求参数
     * @return JWT令牌
     */
    @PostMapping("/login")
    public ResponseEntity<ResponseDTO<String>> login(@RequestBody LoginRequestDTO loginRequest) {
        try {
            String token = authService.login(loginRequest.getUsername(), loginRequest.getPassword());
            return ResponseEntity.ok(ResponseDTO.success(token, "登录成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ResponseDTO.error(e.getMessage()));
        }
    }
    
    /**
     * 用户注册接口
     *
     * @param userInfoPO 用户信息
     * @return 注册结果
     */
    @PostMapping("/register")
    public ResponseEntity<ResponseDTO<Boolean>> register(@RequestBody UserInfoPO userInfoPO) {
        try {
            boolean result = authService.register(userInfoPO);
            return ResponseEntity.ok(ResponseDTO.success(result, "注册成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ResponseDTO.error(e.getMessage()));
        }
    }
    
    /**
     * 修改密码接口
     *
     * @param changePasswordRequest 修改密码请求参数
     * @return 修改结果
     */
    @PostMapping("/change-password")
    public ResponseEntity<ResponseDTO<Boolean>> changePassword(@RequestBody ChangePasswordRequestDTO changePasswordRequest) {
        try {
            boolean result = authService.changePassword(
                changePasswordRequest.getUsername(),
                changePasswordRequest.getOldPassword(),
                changePasswordRequest.getNewPassword()
            );
            return ResponseEntity.ok(ResponseDTO.success(result, "密码修改成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ResponseDTO.error(e.getMessage()));
        }
    }
    
    /**
     * 获取当前用户信息
     *
     * @return 当前用户信息
     */
    @GetMapping("/me")
    public ResponseEntity<ResponseDTO<UserVO>> getCurrentUser() {
        // 获取当前认证用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.isAuthenticated()) {
            UserInfoPO userInfoPO = userService.loadByUsername(authentication.getName());
            UserVO userVO = UserConverter.convertToUserVO(userInfoPO);
            return ResponseEntity.ok(ResponseDTO.success(userVO, "获取用户信息成功"));
        } else {
            return ResponseEntity.badRequest().body(ResponseDTO.error("未认证"));
        }
    }
}