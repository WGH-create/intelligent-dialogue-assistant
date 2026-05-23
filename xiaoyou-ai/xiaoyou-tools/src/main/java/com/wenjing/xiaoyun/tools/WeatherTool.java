package com.wenjing.xiaoyun.tools;

import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
public class WeatherTool {

    // 这里换成你自己的高德 KEY
    private static final String AMAP_KEY = "${AMAP_KEY}";
    private static final String WEATHER_URL = "https://restapi.amap.com/v3/weather/weatherInfo";

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * LangChain4j 工具注解
     * AI 发现用户问天气，会自动调用这个方法
     */
    @Tool("查询指定城市的实时天气，参数city：城市名，例如：北京、上海、广州")
    public String getWeather(String city) {
        try {
            String url = WEATHER_URL
                    + "?city=" + city
                    + "&key=" + AMAP_KEY
                    + "&extensions=base"
                    + "&output=json";

            Map<String, Object> result = restTemplate.getForObject(url, Map.class);
            if (result == null || !"1".equals(result.get("status"))) {
                return "获取天气失败，请检查城市名称是否正确";
            }

            // 解析天气
            Map<String, Object> lives = ((Map<String, Object>) ((java.util.List<?>) result.get("lives")).get(0));
            String weather = lives.get("weather").toString();
            String temperature = lives.get("temperature").toString();
            String windDirection = lives.get("winddirection").toString();
            String windPower = lives.get("windpower").toString();
            String reportTime = lives.get("reporttime").toString();

            return city + " 当前天气：" + weather +
                    "\n温度：" + temperature + "℃" +
                    "\n风向：" + windDirection +
                    "\n风力：" + windPower +
                    "\n发布时间：" + reportTime;

        } catch (Exception e) {
            return "查询天气失败：" + e.getMessage();
        }
    }
}
