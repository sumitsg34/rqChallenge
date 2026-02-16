package com.reliaquest.api.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.util.concurrent.TimeUnit;

@EnableCaching
@Configuration
public class ApiServiceConfigurations {

    @Getter
    @Value("${api.url}")
    private String apiUrl;

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager("employees", "highestSalary", "topTen");

        Caffeine<Object, Object> caffeine = Caffeine.newBuilder()
                .expireAfterWrite(5, TimeUnit.MINUTES)  // Cache entries expire after 5 minutes
                .maximumSize(1000);                      // Maximum cache size
        cacheManager.setCaffeine(caffeine);
        return cacheManager;
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }


}
