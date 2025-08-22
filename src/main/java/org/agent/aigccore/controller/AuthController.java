package org.agent.aigccore.controller;

import org.agent.aigccore.model.dto.ChangePasswordRequestDTO;
import org.agent.aigccore.model.dto.LoginRequestDTO;
import org.agent.aigccore.model.po.UserInfoPO;
import org.agent.aigccore.model.vo.UserVO;
import org.agent.aigccore.service.AuthService;
import org.agent.aigccore.service.UserService;
import org.agent.aigccore.utils.UserConverter;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "认证接口", description = "处理用户认证相关操作")
public class AuthController {
    
    @Resource
    private AuthService authService;
    
    @Resource
    private UserService userService;
    
    /**
     * 用户登录接口
     *
     * @param loginRequest 登录请求参数
     * @return JWT令牌
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户登录接口，成功返回JWT令牌")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "登录成功"),
        @ApiResponse(responseCode = "400", description = "登录失败")
    })
    public ResponseEntity<String> login(@RequestBody LoginRequestDTO loginRequest) {
        try {
            String token = authService.login(loginRequest.getUsername(), loginRequest.getPassword());
            return ResponseEntity.ok(token);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    /**
     * 用户注册接口
     *
     * @param userInfoPO 用户信息
     * @return 注册结果
     */
    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "用户注册接口")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "注册成功"),
        @ApiResponse(responseCode = "400", description = "注册失败")
    })
    public ResponseEntity<Boolean> register(@RequestBody UserInfoPO userInfoPO) {
        try {
            boolean result = authService.register(userInfoPO);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(false);
        }
    }
    
    /**
     * 修改密码接口
     *
     * @param changePasswordRequest 修改密码请求参数
     * @return 修改结果
     */
    @PostMapping("/change-password")
    @Operation(summary = "修改密码", description = "修改用户密码接口")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "密码修改成功"),
        @ApiResponse(responseCode = "400", description = "密码修改失败")
    })
    public ResponseEntity<Boolean> changePassword(@RequestBody ChangePasswordRequestDTO changePasswordRequest) {
        try {
            boolean result = authService.changePassword(
                changePasswordRequest.getUsername(),
                changePasswordRequest.getOldPassword(),
                changePasswordRequest.getNewPassword()
            );
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(false);
        }
    }
    
    /**
     * 获取当前用户信息
     *
     * @return 当前用户信息
     */
    @GetMapping("/me")
    @Operation(summary = "获取当前用户信息", description = "获取当前认证用户的信息")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "获取用户信息成功"),
        @ApiResponse(responseCode = "400", description = "获取用户信息失败")
    })
    public ResponseEntity<UserVO> getCurrentUser() {
        // 获取当前认证用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.isAuthenticated()) {
            UserInfoPO userInfoPO = userService.loadByUsername(authentication.getName());
            UserVO userVO = UserConverter.convertToUserVO(userInfoPO);
            return ResponseEntity.ok(userVO);
        } else {
            return ResponseEntity.badRequest().body(null);
        }
    }
}