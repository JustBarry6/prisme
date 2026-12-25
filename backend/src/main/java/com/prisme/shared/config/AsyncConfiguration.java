package com.prisme.shared.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Enables asynchronous event listeners (Spring Modulith application module listeners run asynchronously).
 */
@Configuration(proxyBeanMethods = false)
@EnableAsync
class AsyncConfiguration {}
