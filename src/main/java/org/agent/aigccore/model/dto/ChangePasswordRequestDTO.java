package org.agent.aigccore.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 修改密码请求DTO类
 */
@Setter
@Getter
@Schema(description = "修改密码请求参数")
public class ChangePasswordRequestDTO {
    /**
     * 用户名
     */
    @Schema(description = "用户名", example = "admin", required = true)
    private String username;
    
    /**
     * 旧密码
     */
    @Schema(description = "旧密码", example = "123456", required = true)
    private String oldPassword;
    
    /**
     * 新密码
     */
    @Schema(description = "新密码", example = "newpassword", required = true)
    private String newPassword;

}