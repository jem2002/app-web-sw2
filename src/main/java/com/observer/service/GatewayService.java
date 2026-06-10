package com.observer.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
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

    public GatewayService(WebClient webClient) {
        this.webClient = webClient;
    }

    /**
     * GET /server/{serverId}/api/info — Node info (host, port, nodeId, etc.)
     */
    public Map<String, Object> getNodeInfo(int serverId) {
        return safeGet("/server/" + serverId + "/api/info", Map.class, Collections.emptyMap());
    }

    /**
     * GET /server/{serverId}/api/users/listar-registrados — Registered users
     */
    public List<?> getRegisteredUsers(int serverId) {
        return safeGet("/server/" + serverId + "/api/users/listar-registrados", List.class, Collections.emptyList());
    }

    /**
     * GET /server/{serverId}/api/users/listar-activos — Active clients
     */
    public List<?> getActiveUsers(int serverId) {
        return safeGet("/server/" + serverId + "/api/users/listar-activos", List.class, Collections.emptyList());
    }

    /**
     * GET /server/{serverId}/api/messages/listar — Messages
     */
    public List<?> getMessages(int serverId) {
        return safeGet("/server/" + serverId + "/api/messages/listar", List.class, Collections.emptyList());
    }

    /**
     * GET /server/{serverId}/api/documents/listar — Documents
     */
    public List<?> getDocuments(int serverId) {
        return safeGet("/server/" + serverId + "/api/documents/listar", List.class, Collections.emptyList());
    }

    @SuppressWarnings("unchecked")
    private <T> T safeGet(String uri, Class<T> type, T fallback) {
        try {
            T result = (T) webClient.get()
                    .uri(uri)
                    .retrieve()
                    .bodyToMono(type)
                    .timeout(TIMEOUT)
                    .onErrorReturn(fallback)
                    .block();
            return result != null ? result : fallback;
        } catch (Exception e) {
            log.warn("Failed to fetch {}: {}", uri, e.getMessage());
            return fallback;
        }
    }
}
