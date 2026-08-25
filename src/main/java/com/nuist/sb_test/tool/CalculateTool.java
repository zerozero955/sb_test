package com.nuist.sb_test.tool;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

@Configuration
public class CalculateTool {
    @Bean
    @Description("执行数学计算")
    public FunctionToolCallback calculateFunction(){
        // 将具体的代码操作定义为一个可以被AI调用的函数
        return FunctionToolCallback.builder("calculate", this::calculate)
                .description("执行基本的数学运算,例如加减乘除")
                .inputType(CalculatorRequest.class)
                .build();
    }

    private CalculatorResponse calculate(CalculatorRequest request){
        // 定义变量存放最终的运算结果
        double result = 0.0;
        String error = null;
        switch (request.getOperator()){
            case "+": result = request.getA() + request.getB();break;
            case "-": result = request.getA() - request.getB();break;
            case "*": result = request.getA() * request.getB();break;
            case "/":
                if (request.getB() == 0){
                    error = "除数不能为0";
                }else{
                    result = request.getA() / request.getB();
                }
            default:
                error = "不支持的运算符"+ request.getOperator();
        }
        // 运算完成之后 创建响应数据对象
        CalculatorResponse response = new CalculatorResponse();
        response.setResult(result);
        response.setError(error);
        response.setExpression(request.getA() + " " + request.getOperator() + " " + request.getB());
        return response;
    }

    @Data
    public static class CalculatorRequest{
        @JsonProperty(required = true)
        private Double a;
        @JsonProperty(required = true)
        private String operator;
        @JsonProperty(required = true)
        private Double b;
    }

    @Data
    public static class CalculatorResponse{
        private Double result;
        private String error;
        private String expression;
    }
}