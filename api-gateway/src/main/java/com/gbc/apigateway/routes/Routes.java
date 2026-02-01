package com.gbc.apigateway.routes;

import org.springframework.cloud.gateway.server.mvc.filter.CircuitBreakerFilterFunctions;
import java.net.URI;
import org.springframework.http.HttpStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.filter.FilterFunctions.setPath;

@Configuration
@Slf4j
public class Routes {

    @Value("${service.goal-tracking-url}")
    private String goalTrackingServiceUrl;

    @Value("${service.event-url}")
    private String eventServiceUrl;

    @Value("${service.wellness-url}")
    private String wellnessServiceUrl;

    //  Goal Tracking Service Swagger
    @Bean
    public RouterFunction<ServerResponse> goalSwaggerRoute() {
        return GatewayRouterFunctions.route("goal_service_swagger")
                .route(
                        RequestPredicates.path("/aggregate/goal-tracking-service/v3/api-docs"),
                        HandlerFunctions.http(goalTrackingServiceUrl)
                )
                .filter(CircuitBreakerFilterFunctions.circuitBreaker("goalServiceSwaggerRouteCircuitBreaker",
                        URI.create("forward:/fallBackRoute")))

                // api-docs
                .filter(setPath("/api-docs"))
                .build();
    }

    //  Event Service Swagger
    @Bean
    public RouterFunction<ServerResponse> eventSwaggerRoute() {
        return GatewayRouterFunctions.route("event_service_swagger")
                .route(
                        RequestPredicates.path("/aggregate/event-service/v3/api-docs"),
                        HandlerFunctions.http(eventServiceUrl)
                )
                .filter(CircuitBreakerFilterFunctions.circuitBreaker("eventServiceSwaggerRouteCircuitBreaker",
                        URI.create("forward:/fallBackRoute")))
                .filter(setPath("/api-docs"))
                .build();
    }

    //  Wellness Resource Service Swagger
    @Bean
    public RouterFunction<ServerResponse> wellnessSwaggerRoute() {
        return GatewayRouterFunctions.route("wellness_service_swagger")
                .route(
                        RequestPredicates.path("/aggregate/wellness-resource-service/v3/api-docs"),
                        HandlerFunctions.http(wellnessServiceUrl)
                )
                .filter(CircuitBreakerFilterFunctions.circuitBreaker("wellnessServiceSwaggerRouteCircuitBreaker",
                        URI.create("forward:/fallBackRoute")))

                .filter(setPath("/api-docs"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> goalApiRoute() {
        return GatewayRouterFunctions.route("goal_api_route")
                .route(
                        RequestPredicates.path("/goals/**"),
                        HandlerFunctions.http(goalTrackingServiceUrl)
                )
                .filter(CircuitBreakerFilterFunctions.circuitBreaker(
                        "goalApiCircuitBreaker",
                        URI.create("forward:/fallBackRoute")))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> eventApiRoute() {
        return GatewayRouterFunctions.route("event_api_route")
                .route(
                        RequestPredicates.path("/events/**"),
                        HandlerFunctions.http(eventServiceUrl)
                )
                .filter(CircuitBreakerFilterFunctions.circuitBreaker(
                        "eventApiCircuitBreaker",
                        URI.create("forward:/fallBackRoute")))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> wellnessApiRoute() {
        return GatewayRouterFunctions.route("wellness_api_route")
                .route(
                        RequestPredicates.path("/api/resource/**"),
                        HandlerFunctions.http(wellnessServiceUrl)
                )
                .filter(CircuitBreakerFilterFunctions.circuitBreaker(
                        "wellnessApiCircuitBreaker",
                        URI.create("forward:/fallBackRoute")))
                .build();
    }

    //Fallback route
    @Bean
    public RouterFunction<ServerResponse> fallbackRoute() {
        log.info("Registering fallback route...");

        return route("fallBackRoute")
                .route(
                        RequestPredicates.path("/fallBackRoute"),
                        request -> {
                            log.warn("Fallback handler invoked for original request: {}",
                                    request.attribute("org.springframework.cloud.gateway.server.mvc.HandlerFunctions.originalRequestUrl"));

                            return ServerResponse
                                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                                    .body("Service Unavailable, please try again later");
                        }
                )
                .build();
    }

}
