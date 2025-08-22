package org.agent.aigccore.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

import jakarta.annotation.Resource;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/api/test")
@Tag(name = "测试接口", description = "用于测试认证状态的接口")
public class TestController {
    
    @GetMapping("/auth")
    @Operation(summary = "测试认证状态", description = "测试当前用户的认证状态")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "获取认证状态成功"),
        @ApiResponse(responseCode = "400", description = "获取认证状态失败")
    })
    public ResponseEntity<Map<String, Object>> testAuth() {
        Map<String, Object> data = new HashMap<>();
        
        // 获取当前认证用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.isAuthenticated()) {
            data.put("authenticated", true);
            data.put("username", authentication.getName());
            data.put("authorities", authentication.getAuthorities());
            return ResponseEntity.ok(data);
        } else {
            data.put("authenticated", false);
            return ResponseEntity.badRequest().body(data);
        }
    }
}