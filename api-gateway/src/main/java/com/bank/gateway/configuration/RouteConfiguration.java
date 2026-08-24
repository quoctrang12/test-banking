package com.bank.gateway.configuration;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

@Configuration
public class RouteConfiguration {

    private static final List<Route> ROUTES = Arrays.asList(
            new Route("/api/auth/**", "AUTH-SERVICE"),
            new Route("/api/users/**", "AUTH-SERVICE"),
            new Route("/api/customers/**", "CUSTOMER-SERVICE"),
            new Route("/api/customer-types/**", "CUSTOMER-SERVICE"),
            new Route("/api/accounts/**", "ACCOUNT-SERVICE"),
            new Route("/api/transactions/**", "ACCOUNT-SERVICE"),
            new Route("/api/reports/**", "ACCOUNT-SERVICE"));

    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        RouteLocatorBuilder.Builder routes = builder.routes();
        for (Route r : ROUTES) {
            routes = routes.route(x -> x.path(r.path).uri("lb://" + r.service));
        }
        return routes.build();
    }

    private static class Route {
        private final String path;
        private final String service;

        Route(String path, String service) {
            this.path = path;
            this.service = service;
        }
    }
}
