package com.nuist.sb_test.Controller;

import com.nuist.sb_test.service.ToolService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai/tool")
public class ToolController {
    // 引入刚刚所写的ToolService
    private final ToolService toolService;

    // 提供有参构造函数完成对象赋值
    public ToolController(ToolService toolService) {
        this.toolService = toolService;
    }

    @GetMapping("/weather")
    public String queryWeather(@RequestParam("city") String city) {
        return toolService.callWithSingleTools(
                String.format("请问%s今天的天气怎么样?", city), "get_weather");
    }

    @GetMapping("/calculate")
    public String calculate(
            @RequestParam double a,
            @RequestParam String operator,
            @RequestParam double b
    ) {
        return toolService.callWithSingleTools(
                String.format("请计算%f %s %f", a, operator, b), "calculate");
    }
    //    告诉大模型所使用的所有工具 让LLM在调用的时候自动根据用户问题选择合适的工具函数进行问题处理
    @GetMapping("/multi")
    public String multiTools(@RequestParam("query") String query){
        return toolService.callWithMultipleTools(query,"get_weather","calculate");
    }


}