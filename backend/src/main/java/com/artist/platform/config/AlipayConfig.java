package com.artist.platform.config;

import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AlipayConfig {
    
    @Value("${alipay.gateway-url}")
    private String gatewayUrl;
    
    @Value("${alipay.app-id}")
    private String appId;
    
    @Value("${alipay.app-private-key}")
    private String appPrivateKey;
    
    @Value("${alipay.alipay-public-key}")
    private String alipayPublicKey;
    
    private static final String FORMAT = "json";
    private static final String CHARSET = "utf-8";
    private static final String SIGN_TYPE = "RSA2";
    
    @Bean
    public AlipayClient alipayClient() {
        return new DefaultAlipayClient(
                gatewayUrl,
                appId,
                appPrivateKey,
                FORMAT,
                CHARSET,
                alipayPublicKey,
                SIGN_TYPE
        );
    }
    
    public String getNotifyUrl() {
        return "http://localhost:8080/api/payment/notify";
    }
    
    public String getReturnUrl() {
        return "http://localhost:8080/api/payment/return";
    }
}
