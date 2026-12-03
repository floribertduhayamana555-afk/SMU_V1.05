package com.smu.league.feign.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;
import java.util.Locale;

@Component
@Slf4j
@RequiredArgsConstructor
public class SwaggerBanner implements ApplicationRunner {

    @Value("${server.port:8080}")
    private int serverPort;

    @Value("${server.address:localhost}")
    private String serverAddress;

    private final MessageSource messageSource;

    @Override
    public void run(ApplicationArguments args) {
        try {
            String host = getLocalIpAddress();
            String swaggerUrl = String.format("http://%s:%d/webjars/swagger-ui/index.html#/", host, serverPort);

            // Utiliser les messages localisés
            Locale locale = Locale.FRENCH;
            String separator = "=".repeat(80);
            String startupMessage = messageSource.getMessage("application.started", null, locale);
            String swaggerMessage = messageSource.getMessage("swagger.available", new Object[]{swaggerUrl}, locale);

            log.info(separator);
            log.info(startupMessage);
            log.info(swaggerMessage);
            log.info(separator);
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
