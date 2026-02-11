package com.sudhir.hacker.config;

import com.sudhir.hacker.service.HackerNewsService;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.service.registry.ImportHttpServices;

@Configuration(proxyBeanMethods = false)
@ImportHttpServices(HackerNewsService.class)
public class HttpClientConfig {
}
