package com.observer.controller;

import com.observer.service.GatewayService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class DashboardController {


    private final GatewayService gatewayService;

    public DashboardController(GatewayService gatewayService) {
        this.gatewayService = gatewayService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {

        List<Map<String, Object>> nodeList = new ArrayList<>();

        for (int i = 1; i < 5; i++) {
            Map<String, Object> nodeInfo = gatewayService.getNodeInfo(i, null);
            Map<String, Object> nodeWrapper = new HashMap<>();

            if (nodeInfo == null || nodeInfo.isEmpty()) {
                nodeWrapper.put("status", "OFFLINE");

                Map<String, Object> errorMap = new HashMap<>();
                errorMap.put("error", "Servicio interrumpido. El Nodo está fuera de línea.");

                nodeWrapper.put("info", errorMap);
            } else {
                nodeWrapper.put("status", "ONLINE");
                nodeWrapper.put("info", nodeInfo);
            }

            nodeList.add(nodeWrapper);
        }

        // <-- 2. Pasamos la lista a la vista con un nombre clave (ej. "nodos")
        model.addAttribute("nodos", nodeList);

        return "dashboard";
    }


    @GetMapping("/tabla-usuarios")
    public String tablaUsuarios(
            @RequestParam(name = "serverId", required = true) Integer serverId,
            @RequestParam(name = "username", required = false) String username,
            @RequestParam(name = "fromDate", required = false) String fromDate,
            @RequestParam(name = "toDate", required = false) String toDate,
            Model model) {


        Map<String, String> queryParams = new HashMap<>();
        if (username != null) queryParams.put("username", username);
        if (fromDate != null) queryParams.put("fromDate", fromDate);
        if (toDate != null) queryParams.put("toDate", toDate);

        List<Map<String, Object>> usersInfo = gatewayService.getUsers(serverId, queryParams);
        Map<String, Object> nodeWrapper = new HashMap<>();

        if (usersInfo == null || usersInfo.isEmpty()) {
            Map<String, Object> errorMap = new HashMap<>();
            errorMap.put("status", "OFFLINE");
            errorMap.put("error", "Servicio interrumpido. El Nodo está fuera de línea.");
            nodeWrapper.put("users", errorMap);
        } else {
            nodeWrapper.put("status", "ONLINE");
            nodeWrapper.put("info", usersInfo);
        }

        model.addAttribute("users", usersInfo);
        model.addAttribute("serverId", serverId);
        model.addAttribute("username", username);
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);

        return "tabla-usuarios";
    }


    @GetMapping("/tabla-comentarios")
    public String tablaUsuarios(
            @RequestParam(name = "serverId", required = true) Integer serverId,
            @RequestParam(name = "username",     required = false)            String username,
            @RequestParam(name = "documentName", required = false)            String documentName,
            @RequestParam(name = "sentiment",    required = false)            String sentiment,
            @RequestParam(name = "fromDate",     required = false)            String fromDate,
            @RequestParam(name = "toDate",       required = false)            String toDate,
            @RequestParam(name = "sortBy",       required = false)            String sortBy,
            @RequestParam(name = "sortDir",      required = false)            String sortDir,
            Model model) {


        Map<String, String> queryParams = new HashMap<>();
        if (username != null && !username.isEmpty())         queryParams.put("username", username);
        if (documentName != null && !documentName.isEmpty()) queryParams.put("documentName", documentName);
        if (sentiment != null && !sentiment.isEmpty())       queryParams.put("sentiment", sentiment);
        if (fromDate != null && !fromDate.isEmpty())         queryParams.put("fromDate", fromDate);
        if (toDate != null && !toDate.isEmpty())             queryParams.put("toDate", toDate);
        if (sortBy != null && !sortBy.isEmpty())             queryParams.put("sortBy", sortBy);
        if (sortDir != null && !sortDir.isEmpty())           queryParams.put("sortDir", sortDir);

        List<Map<String, Object>> commmentsInfo = gatewayService.getComments(serverId, queryParams);
        Map<String, Object> nodeWrapper = new HashMap<>();

        if (commmentsInfo == null || commmentsInfo.isEmpty()) {
            Map<String, Object> errorMap = new HashMap<>();
            errorMap.put("status", "OFFLINE");
            errorMap.put("error", "Servicio interrumpido. El Nodo está fuera de línea.");
            nodeWrapper.put("users", errorMap);
        } else {
            nodeWrapper.put("status", "ONLINE");
            nodeWrapper.put("info", commmentsInfo);
        }

        model.addAttribute("comments", commmentsInfo);
        model.addAttribute("serverId", serverId);
        model.addAttribute("username", username);
        model.addAttribute("documentName", documentName);
        model.addAttribute("sentiment", sentiment);
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);

        return "tabla-comentarios";
    }




    @GetMapping("/tabla-documentos")
    public String tablaUsuarios(
            @RequestParam(name = "serverId", required = true) Integer serverId,
            @RequestParam(name = "username",     required = false)            String username,
            @RequestParam(name = "documentName", required = false)            String documentName,
            @RequestParam(name = "sentiment",    required = false)            String sentiment,
            @RequestParam(name = "fromDate",     required = false)            String fromDate,
            @RequestParam(name = "toDate",       required = false)            String toDate,
            @RequestParam(name = "sortBy",       required = false)            String sortBy,
            @RequestParam(name = "sortDir",      required = false)            String sortDir,
            Model model) {


        Map<String, String> queryParams = new HashMap<>();
        if (username != null && !username.isEmpty())         queryParams.put("username", username);
        if (documentName != null && !documentName.isEmpty()) queryParams.put("documentName", documentName);
        if (sentiment != null && !sentiment.isEmpty())       queryParams.put("sentiment", sentiment);
        if (fromDate != null && !fromDate.isEmpty())         queryParams.put("fromDate", fromDate);
        if (toDate != null && !toDate.isEmpty())             queryParams.put("toDate", toDate);
        if (sortBy != null && !sortBy.isEmpty())             queryParams.put("sortBy", sortBy);
        if (sortDir != null && !sortDir.isEmpty())           queryParams.put("sortDir", sortDir);

        List<Map<String, Object>> commmentsInfo = gatewayService.getComments(serverId, queryParams);
        Map<String, Object> nodeWrapper = new HashMap<>();

        if (commmentsInfo == null || commmentsInfo.isEmpty()) {
            Map<String, Object> errorMap = new HashMap<>();
            errorMap.put("status", "OFFLINE");
            errorMap.put("error", "Servicio interrumpido. El Nodo está fuera de línea.");
            nodeWrapper.put("users", errorMap);
        } else {
            nodeWrapper.put("status", "ONLINE");
            nodeWrapper.put("info", commmentsInfo);
        }

        model.addAttribute("comments", commmentsInfo);
        model.addAttribute("serverId", serverId);
        model.addAttribute("username", username);
        model.addAttribute("documentName", documentName);
        model.addAttribute("sentiment", sentiment);
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);

        return "tabla-comentarios";
    }


}
