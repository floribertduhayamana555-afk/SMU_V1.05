package com.smu.league.auth.core.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.List;

@Configuration
public class OpenApiConfig {


    @Bean
    public OpenAPI openAPI() throws UnknownHostException {
        String hostIp = InetAddress.getLocalHost().getHostAddress();
        var devServer = new Server();
        devServer.setUrl("http://" + hostIp + ":6006");
        devServer.setDescription("Server URL development environment");
        var prodServer = new Server();
        prodServer.setUrl("http://" + hostIp + ":6006");
        prodServer.setDescription("Server URL production environment");
        var contact = new Contact();
        contact.setEmail("floribert.biwep.com");
        contact.setName("BI-WEP");
        contact.setUrl("https://www.biwep.com");
        var license = new License()
                .name("Apache License")
                .url("https://www.biwep.com");
        var info = new Info()
                .title("WEB FLUX SMU BANK MOVEMENT RESTFUL API")
                .version("1.0.0")
                .contact(contact)
                .description("WEB FLUX SMU BANK MOVEMENT MICROSERVICE RESTFUL API")
                .termsOfService("https://www.biwep.com")
                .license(license);
        return new OpenAPI().info(info)
                .servers(List.of(devServer, prodServer))
                .addSecurityItem(new SecurityRequirement().addList("Token"))
                .components(new Components()
                        .addSecuritySchemes("Token", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP).scheme("Bearer").bearerFormat("JWT")
                                .description("JWT authentication with Token"))
                );
    }
}
//    @Bean
//    public OpenAPI openAPI() {
//        var devServer = new Server();
//        devServer.setUrl("http://${HOST_IP:localhost}:6006");
//        devServer.setDescription("Server URL development environment");
//        var prodServer = new Server();
//        prodServer.setUrl("http://${HOST_IP:localhost}:6006");
//        prodServer.setDescription("Server URL production environment");
//        var contact = new Contact();
//        contact.setEmail("floribert.biwep.com");
//        contact.setName("BI-WEP");
//        contact.setUrl("https://www.biwep.com");
//        var license = new License()
//                .name("Apache License")
//                .url("https://www.biwep.com");
//        var info = new Info()
//                .title("WEB FLUX SMU BANK MOVEMENT RESTFUL API")
//                .version("1.0.0")
//                .contact(contact)
//                .description("WEB FLUX SMU BANK MOVEMENT MICROSERVICE RESTFUL API")
//                .termsOfService("https://www.biwep.com")
//                .license(license);
//        return new OpenAPI().info(info)
//                .servers(List.of(devServer, prodServer))
//                .addSecurityItem(new SecurityRequirement().addList("Token"))
//                .components(new Components()
//                        .addSecuritySchemes("Token", new SecurityScheme()
//                                .type(SecurityScheme.Type.HTTP).scheme("Bearer").bearerFormat("JWT")
//                                .description("JWT authentication with Token"))
//                );
//    }
//}
