package com.nuist.sb_test.Controller;

import com.nuist.sb_test.service.OllamaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
// 给当前控制器的所有方法 添加路径前缀
@RequestMapping("/ai/ollama")
// 给当前类自动生成有参构造方法 方便完成对象赋值
@RequiredArgsConstructor
public class OllamaController {
    // 在当前类中引入刚刚所写的OllamaService
    private final OllamaService ollamaService;

    // localhost:8081/ai/ollama/chat
    @GetMapping("/chat")
    public String chat(@RequestParam("prompt") String prompt) {
        // 核心功能我们在service中已经做完了 在控制器中只需要调用获取返回值即可
        return ollamaService.chat(prompt);
    }

    /**
     * 健康检查 判断ollama是否可以正常使用
     *
     * @return
     */
    @GetMapping("/health")
    public String health() {
        return ollamaService.isAvailable() ? "Ollama服务正常" : "Ollama服务异常,请举手找管老师";
    }
}

