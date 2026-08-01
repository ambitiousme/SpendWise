package com.Gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class GatewayServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(GatewayServiceApplication.class, args);
	}

}

/**
 ---> The architecture
Client → Gateway (single point of authentication)
              ├── AuthenticationWebFilter validates JWT, builds Authentication
              ├── authorizeExchange enforces role rules using that Authentication
              ├── GlobalFilter injects trusted X-User-Id / X-User-Roles headers
         → Downstream services (Expense, Notification, etc.)
              └── trust X-User-Id/X-User-Roles blindly — NEVER re-validate JWT
              └── NOT publicly reachable — only reachable via Gateway/internal network
**/