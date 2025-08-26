package org.agent.aigccore.model.po;

import lombok.Data;

@Data
public class OpsLogPO {
    private Long id;
    private java.time.OffsetDateTime ts;
    private String level;
    private String app;
    private String module;
    private String action;
    private String tenantId;
    private Long userId;
    private java.util.UUID requestId;
    private String sessionId;
    private String ip; // store as string text of INET
    private String method;
    private String path;
    private Integer statusCode;
    private Boolean success;
    private Integer durationMs;
    private String errorCode;
    private String message;
    private String stack;
    private String extra;
}


