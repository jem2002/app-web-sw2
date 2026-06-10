package com.observer.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriBuilder;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Service that makes read-only GET requests to each P2P server
 * through the API Gateway.
 */
@Service
public class GatewayService {

    private static final Logger log = LoggerFactory.getLogger(GatewayService.class);
    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    private final WebClient webClient;
    private final String gatewayBaseUrl;

    // Inyectamos la URL del gateway desde el application.yml
    public GatewayService(WebClient.Builder webClientBuilder, @Value("${gateway.base-url}") String gatewayBaseUrl) {
        this.gatewayBaseUrl = gatewayBaseUrl;
        // Construimos el WebClient con la URL base preconfigurada
        this.webClient = webClientBuilder.baseUrl(gatewayBaseUrl).build();
    }


    public Map<String, Object> getNodeInfo(int serverId, Map<String, String> queryParams) {
        String path = "/server/" + serverId + "/api/info";
        return safeGet(path, queryParams, Map.class, Collections.emptyMap());
    }

    public List<Map<String, Object>> getUsers(int serverId, Map<String, String> queryParams) {
        String path = "/server/" + serverId + "/api/users";
        return safeGet(path, queryParams, List.class, Collections.emptyList());
    }

    public List<Map<String, Object>> getConnections(int serverId, Map<String, String> queryParams) {
        String path = "/server/" + serverId + "/api/users/connections";
        return safeGet(path, queryParams, List.class, Collections.emptyList());
    }


    public List<Map<String, Object>> getMessages(int serverId, Map<String, String> queryParams) {
        String path = "/server/" + serverId + "/api/messages";
        return safeGet(path, queryParams, List.class, Collections.emptyList());
    }

    public List<Map<String, Object>> getDocuments(int serverId, Map<String, String> queryParams) {
        String path = "/server/" + serverId + "/api/documents";
        return safeGet(path, queryParams, List.class, Collections.emptyList());
    }

    public List<Map<String, Object>> getComments(int serverId, Map<String, String> queryParams) {
        String path = "/server/" + serverId + "/api/comments";
        return safeGet(path, queryParams, List.class, Collections.emptyList());
    }



    @SuppressWarnings("unchecked")
    private <T> T safeGet(String path, Map<String, String> queryParams, Class<T> type, T fallback) {
        try {
            // Si el mapa es nulo, usamos uno vacío para evitar NullPointerException
            Map<String, String> params = queryParams != null ? queryParams : Collections.emptyMap();

            T result = (T) webClient.get()
                    .uri(uriBuilder -> {
                        // Construye el path base
                        UriBuilder builder = uriBuilder.path(path);
                        // Añade dinámicamente cada parámetro de la lista/mapa
                        params.forEach(builder::queryParam);
                        return builder.build();
                    })
                    .retrieve()
                    .bodyToMono(type)
                    .timeout(TIMEOUT)
                    .onErrorReturn(fallback)
                    .block();

            return result != null ? result : fallback;
        } catch (Exception e) {
            log.warn("Failed to fetch from gateway path {}: {}", path, e.getMessage());
            return fallback;
        }
    }
}
