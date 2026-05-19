package com.excelabs.keycloak;

import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackages = "com.excelabs.keycloak")
@ConfigurationPropertiesScan(basePackages = "com.excelabs.keycloak")
public class KeycloakAutoConfiguration {
}
