package com.stockmonitor.config;

import okhttp3.OkHttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.concurrent.TimeUnit;

/**
 * HTTP客户端配置 - 使用OkHttp进行外部API调用
 */
@Configuration
public class RestTemplateConfig {

    @Bean
    public OkHttpClient okHttpClient() {
        return new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)   // 连接超时
                .readTimeout(10, TimeUnit.SECONDS)       // 读取超时
                .writeTimeout(10, TimeUnit.SECONDS)      // 写入超时
                .retryOnConnectionFailure(true)           // 失败重试
                .build();
    }
}
