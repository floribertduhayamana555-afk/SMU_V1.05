package com.smu.league.feign.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;

@Component
@Slf4j
public class SwaggerBanner implements ApplicationRunner {

    @Value("${server.port:8080}")
    private int serverPort;

    @Value("${server.address:localhost}")
    private String serverAddress;

    @Override
    public void run(ApplicationArguments args) {
        try {
            String host = getLocalIpAddress();
            String swaggerUrl = String.format("http://%s:%d/webjars/swagger-ui/index.html#/", host, serverPort);
            
            log.info("=".repeat(80));
            log.info("Application démarrée avec succès!");
            log.info("Swagger UI disponible à: {}", swaggerUrl);
            log.info("=".repeat(80));
        } catch (Exception e) {
            log.error("Erreur lors de la détection de l'adresse IP", e);
        }
    }

    private String getLocalIpAddress() throws Exception {
        if (!"0.0.0.0".equals(serverAddress) && !"localhost".equals(serverAddress)) {
            return serverAddress;
        }
        
        Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
        while (interfaces.hasMoreElements()) {
            NetworkInterface networkInterface = interfaces.nextElement();
            if (networkInterface.isLoopback() || !networkInterface.isUp()) {
                continue;
            }
            Enumeration<InetAddress> addresses = networkInterface.getInetAddresses();
            while (addresses.hasMoreElements()) {
                InetAddress addr = addresses.nextElement();
                if (!addr.isLoopbackAddress() && addr.getHostAddress().indexOf(':') == -1) {
                    return addr.getHostAddress();
                }
            }
        }
        return "localhost";
    }
}
