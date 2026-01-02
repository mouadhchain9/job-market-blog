package com.devops.gateway;

import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.*;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;

@SpringBootApplication
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }

    // Create RateLimiterRegistry as a Bean
    @Bean
    public RateLimiterRegistry rateLimiterRegistry() {
        // Create rate limiter configurations
        RateLimiterConfig defaultConfig = RateLimiterConfig.custom()
            .limitForPeriod(10)
            .limitRefreshPeriod(Duration.ofSeconds(1))
            .timeoutDuration(Duration.ofMillis(0)) // Fail fast
            .build();
            
        RateLimiterConfig companyConfig = RateLimiterConfig.custom()
            .limitForPeriod(20)
            .limitRefreshPeriod(Duration.ofSeconds(1))
            .timeoutDuration(Duration.ofMillis(0))
            .build();
            
        RateLimiterConfig jobConfig = RateLimiterConfig.custom()
            .limitForPeriod(15)
            .limitRefreshPeriod(Duration.ofSeconds(1))
            .timeoutDuration(Duration.ofMillis(0))
            .build();
        
        // Create registry with all configurations
        RateLimiterRegistry registry = RateLimiterRegistry.of(defaultConfig);
        
        // Add specific configurations
        registry.addConfiguration("companyRateLimiter", companyConfig);
        registry.addConfiguration("jobRateLimiter", jobConfig);
        registry.addConfiguration("reviewRateLimiter", defaultConfig);
        
        return registry;
    }

    // SINGLE customRouteLocator method (you had two!)
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder, 
                                          RateLimiterRegistry rateLimiterRegistry) {
        return builder.routes()
            .route("company_service", r -> r
                .path("/companies/**")
                .filters(f -> f
                    // Resilience4j Rate Limiter
                    .filter(createResilience4jRateLimiterFilter(
                        rateLimiterRegistry, "companyRateLimiter"))
                    // Circuit Breaker
                    .circuitBreaker(config -> config
                        .setName("companyServiceCB")
                        .setFallbackUri("forward:/fallback/company")
                    )
                    // Retry for GET requests
                    .retry(retryConfig -> retryConfig
                        .setRetries(3)
                        .setMethods(org.springframework.http.HttpMethod.GET)
                        .setStatuses(HttpStatus.INTERNAL_SERVER_ERROR)
                    )
                )
                .uri("http://localhost:8081"))
           
            .route("job_service", r -> r
                .path("/jobs/**")
                .filters(f -> f
                    // Resilience4j Rate Limiter
                    .filter(createResilience4jRateLimiterFilter(
                        rateLimiterRegistry, "jobRateLimiter"))
                    // Circuit Breaker
                    .circuitBreaker(config -> config
                        .setName("jobServiceCB")
                        .setFallbackUri("forward:/fallback/job")
                    )
                    // Retry
                    .retry(retryConfig -> retryConfig
                        .setRetries(3)
                        .setMethods(org.springframework.http.HttpMethod.GET)
                        .setStatuses(HttpStatus.INTERNAL_SERVER_ERROR)
                    )
                )
                .uri("http://localhost:8082"))
            
            .route("review_service", r -> r
                .path("/reviews/**")
                .filters(f -> f
                    // Resilience4j Rate Limiter (using default config)
                    .filter(createResilience4jRateLimiterFilter(
                        rateLimiterRegistry, "reviewRateLimiter"))
                    // Circuit Breaker
                    .circuitBreaker(config -> config
                        .setName("reviewServiceCB")
                        .setFallbackUri("forward:/fallback/review")
                    )
                    // Retry
                    .retry(retryConfig -> retryConfig
                        .setRetries(3)
                        .setMethods(org.springframework.http.HttpMethod.GET)
                        .setStatuses(HttpStatus.INTERNAL_SERVER_ERROR)
                    )
                )
                .uri("http://localhost:8083"))
            
            .build();
    }

    // Factory method to create rate limiter filters
    private GatewayFilter createResilience4jRateLimiterFilter(
            RateLimiterRegistry registry, 
            String rateLimiterName) {
        
        return (exchange, chain) -> {
            // Get rate limiter from registry
            RateLimiter rateLimiter = registry.rateLimiter(rateLimiterName);
            
            // Try to acquire permission
            boolean permission = rateLimiter.acquirePermission();
            
            if (permission) {
                // Add rate limit headers
                exchange.getRequest().mutate()
                    .header("X-RateLimit-Remaining", 
                            String.valueOf(rateLimiter.getMetrics().getAvailablePermissions()))
                    .header("X-RateLimit-Limit",
                            String.valueOf(rateLimiter.getRateLimiterConfig().getLimitForPeriod()))
                    .header("X-RateLimit-Reset", "1") // seconds until reset
                    .build();
                
                return chain.filter(exchange);
            } else {
                // Rate limit exceeded
                exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
                exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
                
                String responseBody = String.format(
                    "{\"error\":\"Rate limit exceeded\",\"service\":\"%s\"," +
                    "\"limit\":%d,\"period\":\"1 second\",\"status\":429}",
                    rateLimiterName, 
                    rateLimiter.getRateLimiterConfig().getLimitForPeriod()
                );
                
                return exchange.getResponse()
                    .writeWith(Mono.just(exchange.getResponse()
                        .bufferFactory()
                        .wrap(responseBody.getBytes())));
            }
        };
    }

    @Bean
    public RouterFunction<ServerResponse> fallbackRoutes() {
        return RouterFunctions.route(
            RequestPredicates.path("/fallback/**"),
            request -> {
                String path = request.path();
                String serviceName = extractServiceName(path);
                
                return ServerResponse.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(BodyInserters.fromValue(Map.of(
                        "error", "Service Unavailable",
                        "message", serviceName + " service is temporarily unavailable",
                        "suggestion", "Please try again in a few moments",
                        "timestamp", System.currentTimeMillis(),
                        "status", 503
                    )));
            }
        );
    }
    
    private String extractServiceName(String path) {
        if (path.contains("company")) return "Company";
        if (path.contains("job")) return "Job";
        if (path.contains("review")) return "Review";
        return "Service";
    }
}