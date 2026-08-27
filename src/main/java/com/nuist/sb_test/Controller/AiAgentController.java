package com.nuist.sb_test.Controller;

import com.nuist.sb_test.common.ErrorCode;
import com.nuist.sb_test.entity.R;
import com.nuist.sb_test.service.IAiAgentService;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai/agent")
public class AiAgentController {
    private final IAiAgentService aiAgentService;

    // 构造注入 AI Agent 业务服务
    public AiAgentController(IAiAgentService aiAgentService) {
        this.aiAgentService = aiAgentService;
    }

    /**
     * AI 客服对话入口
     * 三级处理链：敏感词拦截 -> FAQ 向量精准检索 -> LLM 兜底生成回答
     *
     * @param request 请求体 { "message": "用户问题" }
     * @return 统一响应 R，回答存放在 dataMap.response 中
     */
    @PostMapping("/chat")
    public R chat(@RequestBody ChatRequest request) {
        // 参数校验：问题内容不能为空
        if (!StringUtils.hasText(request.message())) {
            return R.error(ErrorCode.PARAMETER_ERROR);
        }
        // 调用 AI Agent 服务完成三级处理 并将回答放入统一响应结构中
        String answer = aiAgentService.chat(request.message().trim());
        return R.ok().data("response", answer);
    }

    // 请求体结构 { "message": "用户问题" }
    record ChatRequest(String message) {
    }
}
