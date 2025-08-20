package org.agent.aigccore.controller;

import org.agent.aigccore.model.dto.ResponseDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
public class TestController {
    
    @GetMapping("/auth")
    public ResponseEntity<ResponseDTO<Map<String, Object>>> testAuth() {
        Map<String, Object> data = new HashMap<>();
        
        // 获取当前认证用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.isAuthenticated()) {
            data.put("authenticated", true);
            data.put("username", authentication.getName());
            data.put("authorities", authentication.getAuthorities());
            return ResponseEntity.ok(ResponseDTO.success(data, "认证成功"));
        } else {
            data.put("authenticated", false);
            return ResponseEntity.badRequest().body(ResponseDTO.error("未认证"));
        }
    }
}