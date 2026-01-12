package org.agent.aigccore.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 登录请求DTO类
 */
@Setter
@Getter
@Schema(description = "登录请求参数")
public class LoginRequestDTO {

    /**
     * 用户名
     */
    @Schema(description = "用户名", example = "admin", required = true)
    private String username;
    
    /**
     * 密码
     */
    @Schema(description = "密码", example = "123456", required = true)
    private String password;

}