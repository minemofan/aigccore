package org.agent.aigccore.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 令牌信息VO类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "令牌信息")
public class TokenVO {
    
    /**
     * JWT令牌
     */
    @Schema(description = "JWT令牌", example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsImV4cCI6MTY4NTc3Mjg4M30.xxxx")
    private String token;
}