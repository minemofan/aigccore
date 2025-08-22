package org.agent.aigccore.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.agent.aigccore.model.dto.LoginRequestDTO;
import org.agent.aigccore.model.vo.UserVO;
import org.springframework.web.bind.annotation.*;

/**
 * 测试控制器
 */
@RestController
@RequestMapping("/api/test")
@Tag(name = "测试接口", description = "用于测试API功能的接口")
public class TestController {

    /**
     * 测试接口
     *
     * @return 测试消息
     */
    @GetMapping("/hello")
    @Operation(summary = "测试接口", description = "返回一个简单的测试消息")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "成功返回测试消息")
    })
    public String hello() {
        return "Hello, AIGC Core API is working!";
    }

    /**
     * 测试登录接口
     *
     * @param loginRequest 登录请求
     * @return 模拟用户信息
     */
    @PostMapping("/login-test")
    @Operation(summary = "测试登录", description = "模拟登录接口，返回用户信息")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "登录成功"),
        @ApiResponse(responseCode = "400", description = "登录失败")
    })
    public UserVO testLogin(@RequestBody LoginRequestDTO loginRequest) {
        UserVO userVO = new UserVO();
        userVO.setUserId("test_user_123");
        userVO.setUsername(loginRequest.getUsername());
        userVO.setEmail("test@example.com");
        userVO.setRole("USER");
        userVO.setStatus("ACTIVE");
        return userVO;
    }
}