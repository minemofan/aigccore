package org.agent.aigccore.controller;

import org.agent.aigccore.exception.AuthException;
import org.agent.aigccore.exception.UserException;
import org.agent.aigccore.model.dto.ChangePasswordRequestDTO;
import org.agent.aigccore.model.dto.LoginRequestDTO;
import org.agent.aigccore.model.dto.UserSearchRequestDTO;
import org.agent.aigccore.model.po.UserInfoPO;
import org.agent.aigccore.model.vo.UserVO;
import org.agent.aigccore.service.AuthService;
import org.agent.aigccore.service.UserService;
import org.agent.aigccore.utils.UserConverter;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.annotation.Resource;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "认证接口", description = "处理用户认证相关操作")
@Slf4j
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
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequestDTO loginRequest) {
        try {
            String token = authService.login(loginRequest.getUsername(), loginRequest.getPassword());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "登录成功");
            response.put("token", token);
            
            return ResponseEntity.ok(response);
        } catch (AuthException e) {
            log.error("登录失败, username={}: {}", loginRequest.getUsername(), e.getMessage(), e);
            throw e; // 让全局异常处理器处理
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
    public ResponseEntity<Map<String, Object>> register(@RequestBody UserInfoPO userInfoPO) {
        try {
            boolean result = authService.register(userInfoPO);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", result);
            response.put("message", result ? "注册成功" : "注册失败");
            
            return ResponseEntity.ok(response);
        } catch (UserException e) {
            log.error("注册失败, username={}, email={}: {}", userInfoPO.getUsername(), userInfoPO.getEmail(), e.getMessage(), e);
            throw e; // 让全局异常处理器处理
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
    public ResponseEntity<Map<String, Object>> changePassword(@RequestBody ChangePasswordRequestDTO changePasswordRequest) {
        try {
            boolean result = authService.changePassword(
                changePasswordRequest.getUsername(),
                changePasswordRequest.getOldPassword(),
                changePasswordRequest.getNewPassword()
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", result);
            response.put("message", result ? "密码修改成功" : "密码修改失败");
            
            return ResponseEntity.ok(response);
        } catch (AuthException e) {
            log.error("修改密码失败, username={}: {}", changePasswordRequest.getUsername(), e.getMessage(), e);
            throw e; // 让全局异常处理器处理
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
    public ResponseEntity<Map<String, Object>> getCurrentUser() {
        try {
            // 获取当前认证用户
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication != null && authentication.isAuthenticated()) {
                UserInfoPO userInfoPO = userService.loadByUsername(authentication.getName());
                if (userInfoPO != null) {
                    UserVO userVO = UserConverter.convertToUserVO(userInfoPO);
                    
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", true);
                    response.put("message", "获取用户信息成功");
                    response.put("data", userVO);
                    
                    return ResponseEntity.ok(response);
                } else {
                    throw new AuthException("USER_NOT_FOUND", "用户信息不存在");
                }
            } else {
                throw new AuthException("NOT_AUTHENTICATED", "用户未认证");
            }
        } catch (AuthException e) {
            log.error("获取用户信息失败: {}", e.getMessage(), e);
            throw e; // 让全局异常处理器处理
        }
    }

    /**
     * 管理员删除用户
     */
    @DeleteMapping("/admin/users/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "管理员删除用户", description = "根据 userId 删除用户，仅ADMIN可调用")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "删除成功"),
        @ApiResponse(responseCode = "400", description = "删除失败")
    })
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable("userId") String userId) {
        try {
            int affected = userService.delete(userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", affected > 0);
            response.put("message", affected > 0 ? "删除成功" : "删除失败");
            response.put("affected", affected);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("删除用户失败, userId={}: {}", userId, e.getMessage(), e);
            throw new UserException("DELETE_USER_FAILED", "删除用户失败: " + e.getMessage(), e);
        }
    }

    /**
     * 管理员分页搜索用户
     */
    @PostMapping("/admin/users/search")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "管理员搜索用户", description = "按用户名/手机号/邮箱关键字分页搜索用户，仅ADMIN可调用")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "查询成功",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = UserVO.class))))
    })
    public ResponseEntity<Map<String, Object>> searchUsers(@RequestBody UserSearchRequestDTO request) {
        try {
            int page = request.getPage() == null || request.getPage() < 1 ? 1 : request.getPage();
            int size = request.getSize() == null || request.getSize() < 1 ? 10 : request.getSize();
            java.util.List<UserInfoPO> list = userService.searchUsers(request.getKeyword(), request.getRole(), request.getStatus(), page, size);
            long total = userService.countSearchUsers(request.getKeyword(), request.getRole(), request.getStatus());
            java.util.List<UserVO> voList = new java.util.ArrayList<>();
            for (UserInfoPO po : list) {
                voList.add(UserConverter.convertToUserVO(po));
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("page", page);
            response.put("size", size);
            response.put("total", total);
            response.put("records", voList);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("搜索用户失败: {}", e.getMessage(), e);
            throw new UserException("SEARCH_USERS_FAILED", "搜索用户失败: " + e.getMessage(), e);
        }
    }

    /**
     * 管理员分页查询用户
     */
    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "管理员查询用户列表", description = "按关键字(用户名/手机号/邮箱)分页查询用户")
    public ResponseEntity<Map<String, Object>> listUsers(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "role", required = false) String role,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        try {
            java.util.List<UserInfoPO> users = userService.searchUsers(keyword, role, status, page, size);
            long total = userService.countSearchUsers(keyword, role, status);
            java.util.List<UserVO> list = new java.util.ArrayList<>();
            for (UserInfoPO po : users) {
                list.add(UserConverter.convertToUserVO(po));
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("total", total);
            response.put("page", page);
            response.put("size", size);
            response.put("list", list);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("查询用户列表失败: {}", e.getMessage(), e);
            throw new UserException("LIST_USERS_FAILED", "查询用户列表失败: " + e.getMessage(), e);
        }
    }
}