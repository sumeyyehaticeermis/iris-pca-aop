package com.group.irispca.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@Configuration
@ComponentScan(basePackages = "com.group.irispca")
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class AppConfig {
}
