package org.agent.aigccore.basic.serializable;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Date;

/**
 * 基础PO模型类
 */
@Setter
@Getter
public class BasePOBaseModel implements Serializable {
    private static final long serialVersionUID = -20250329211688666L;
    
    /**
     * 主键ID
     */
    private Long id;
    
    /**
     * 创建时间
     */
    private Date gmtCreate;
    
    /**
     * 修改时间
     */
    private Date gmtModified;
    
    /**
     * 扩展信息
     */
    private String extInfo;
}
