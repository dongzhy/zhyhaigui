package com.zhy.zhyhaigui.config;

import com.volcengine.ark.runtime.service.ArkService;
import lombok.Data;
import okhttp3.ConnectionPool;
import okhttp3.Dispatcher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration

@Data
public class AiConfig {
    @Value("${ai.apiKey}")
    private String apiKey;
    String baseUrl = "https://ark.cn-beijing.volces.com/api/v3";
    static ConnectionPool connectionPool = new ConnectionPool(5, 1, TimeUnit.SECONDS);
    Dispatcher dispatcher = new Dispatcher();
    /**
     * 初始化ai客户端
     * @return
     */
    @Bean
    public ArkService arkService(){
        // 此为默认路径，您可根据业务所在地域进行配置
        return ArkService.builder()
                .dispatcher(dispatcher).connectionPool(connectionPool)
                .baseUrl(baseUrl).apiKey(apiKey)
                .build();
    }

}
