package org.agent.aigccore.controller.openapi;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Agent聊天控制器
 */
@RestController  //@RestController 继承 @Controller ,解整合了@Controller和@ResponseBody。
@RequestMapping(value = "/agent")
@Tag(name = "Agent聊天接口", description = "处理Agent聊天相关操作")
public class AgentChatController {

}
