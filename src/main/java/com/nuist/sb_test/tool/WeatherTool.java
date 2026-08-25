package com.nuist.sb_test.tool;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
public class WeatherTool {
    // 我们并没有真正的天气数据库 并且也没有学mysql 所以这里我们定义一个本地的模拟数据 用来进行工具调用测试
    private static final Map<String, WeatherInfo> WEATHER_DB = new ConcurrentHashMap<>();
    static {
        WEATHER_DB.put("北京", new WeatherInfo("北京", 35.0, "晴", 80, "七级大狂风"));
        WEATHER_DB.put("上海", new WeatherInfo("上海", 25.0, "特大暴雨", 90, "十二级微风"));
        WEATHER_DB.put("广州", new WeatherInfo("广州", 20.0, "小雨", 50, "三级微风"));
        WEATHER_DB.put("深圳", new WeatherInfo("深圳", 22.0, "大雨", 70, "四级微风"));
        WEATHER_DB.put("杭州", new WeatherInfo("杭州", 24.0, "中雨", 60, "五级微风"));
        WEATHER_DB.put("南京", new WeatherInfo("南京", 22.0, "多云", 80, "三级微风"));
    }

    @Bean // 将当前方法的返回值注册为一个Spring Bean 用于对象的自动创建和生命周期管理
    @Description("获取指定城市的实时天气信息") // 这里的信息是用来告诉大模型 该函数是做什么的 大模型会根据实际的问题场景选择调用该函数
    public FunctionToolCallback weatherFunction() {
        return FunctionToolCallback
                // 定义工具函数的名称为get\_weather 具体的工具函数代码为当前类的getWeather方法的代码
                .builder("get_weather", this::getWeather)
                .description("根据城市名称查询当前的天气情况,包括温度,天气状况,湿度,风向等等")
                // 规定工具函数接受的参数的类型为WeatherRequest
                .inputType(WeatherRequest.class)
                .build();
    }

    private WeatherResponse getWeather(WeatherRequest request){
        // 根据用户的天气请求信息中所包含的城市名称 在 WEATHER_DB中进行查询
// 如果存在对应城市的天气 则返回 如果不存在则返回未知城市
        WeatherInfo info = WEATHER_DB.getOrDefault(request.getCity(),
                new WeatherInfo("未知城市", 0.0, "未知", 0, "无"));
        //创建一个WeatherResponse对象 用于返回天气信息
        WeatherResponse weatherResponse = new WeatherResponse();
        // 将查询到的天气相关信息设置到WeatherResponse对象中 用于返回
        weatherResponse.setCity(info.getCity());
        weatherResponse.setTemperature(info.getTemperature());
        weatherResponse.setWeather(info.getWeather());
        weatherResponse.setHumidity(info.getHumidity());
        weatherResponse.setWind(info.getWind());
        // TODO 调用生成建议方法 给用户生成天气建议
        weatherResponse.setAdvice(generateAdvice(info));
        return weatherResponse;
    }

    private String generateAdvice(WeatherInfo info) {
        if (info.getTemperature() >= 40) {
            return "温度过高，不用穿衣服，待在家里吧";
        }
        if (info.getTemperature() >= 30) {
            return "温度较高，建议穿短袖,T恤,短裤";
        }
        if (info.getTemperature() >= 20) {
            return "温度适宜，建议穿着长袖,薄外套,长裤";
        }
        if (info.getTemperature() >= 10) {
            return "温度较低，建议穿着厚外套,长裤";
        }
        return "温度较低，建议穿着厚外套,长裤";

    }

    @Data
    public static class WeatherRequest {
        @JsonProperty(required = true)
        private String city;
    }

    @Data
    public static class WeatherResponse {
        private String city;// 城市
        private Double temperature; // 温度
        private String weather; // 天气
        private Integer humidity;// 湿度
        private String wind; // 风力
        private String advice; // 建议
    }

    @Data
    @AllArgsConstructor
    public static class WeatherInfo {
        private final String city;
        private final Double temperature;
        private final String weather;
        private final Integer humidity;
        private final String wind;
    }

}
