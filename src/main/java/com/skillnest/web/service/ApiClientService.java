package com.skillnest.web.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity; // <-- (Línea 10) Confirma que esta importación esté presente.
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.skillnest.web.Model.LoginRequest;
import com.skillnest.web.Model.LoginResponse;

@Service
public class ApiClientService {

    private final RestTemplate restTemplate = new RestTemplate();

    // URLs inyectadas desde application.properties
    @Value("${api.base-url}") // <-- (Línea 27) Si tienes problemas, verifica el application.properties y el pom.xml
    private String apiBaseUrl;

    @Value("${api.endpoint.login}")
    private String loginEndpoint;
    
    @Value("${api.endpoint.protected}")
    private String protectedEndpoint;
    
    private String getLoginUrl() {
        return apiBaseUrl + loginEndpoint;
    }
    
    private String getProtectedUrl() {
        return apiBaseUrl + protectedEndpoint;
    }


    /**
     * 1. Autenticación y Obtención del JWT
     */
    public String authenticateAndGetToken(String username, String password) {
        System.out.println("\n--- PASO 1: Autenticación ---");
        System.out.println("-> Intentando conectar a: " + getLoginUrl());
        
        LoginRequest loginRequest = new LoginRequest(username, password);

        // 2. Definir las cabeceras (Content-Type: application/json)
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 3. Empaquetar la petición (cuerpo + cabeceras)
        HttpEntity<LoginRequest> request = new HttpEntity<>(loginRequest, headers);

        try {
            // 4. Hacer la petición POST de login
            ResponseEntity<LoginResponse> response = restTemplate.exchange(
                getLoginUrl(),
                HttpMethod.POST,
                request,
                LoginResponse.class
            );

            // 5. Capturar el token
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                String token = response.getBody().getJwtToken();
                
                // CORRECCIÓN PARA LA LÍNEA 73: Verificar nulidad antes de usar substring
                if (token != null) {
                    System.out.println("✅ Autenticación exitosa. Token JWT Obtenido (recortado): " + token.substring(0, Math.min(token.length(), 30)) + "...");
                } else {
                    // Si el cuerpo fue OK pero el token es nulo (ej. API envió un JSON vacío)
                    System.err.println("❌ Autenticación OK, pero el token está vacío.");
                }
                return token;
            }

        } catch (HttpClientErrorException e) {
            System.err.println("❌ Error en la autenticación (Cliente): " + e.getStatusCode() + " - " + e.getResponseBodyAsString());
        } catch (Exception e) {
            System.err.println("❌ Error inesperado durante la autenticación: " + e.getMessage());
        }

        return null;
    }

    /**
     * 2. Consumo del Endpoint Protegido
     */
    public String getProtectedData(String jwtToken) {
        if (jwtToken == null) {
            return "\n--- PASO 2: Fallido --- \n❌ No se pudo obtener el token, abortando petición protegida.";
        }
        
        System.out.println("\n--- PASO 2: Consumo Protegido ---");
        System.out.println("-> Intentando conectar a: " + getProtectedUrl());

        // 1. Crear las cabeceras
        HttpHeaders headers = new HttpHeaders();
        // **Clave:** Añadir el token JWT en el formato Bearer
        headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + jwtToken);
        
        // 2. Empaquetar la petición (sin cuerpo, solo cabeceras)
        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            // 3. Hacer la petición GET al recurso protegido
            ResponseEntity<String> response = restTemplate.exchange(
                getProtectedUrl(),
                HttpMethod.GET,
                entity,
                String.class
            );

            // 4. Mostrar los datos
            if (response.getStatusCode() == HttpStatus.OK) {
                System.out.println("✅ Petición exitosa. Recurso protegido accedido.");
                return response.getBody();
            }

        } catch (HttpClientErrorException e) {
            System.err.println("❌ Error al acceder al recurso protegido (Cliente): " + e.getStatusCode() + " - " + e.getResponseBodyAsString());
        } catch (Exception e) {
            System.err.println("❌ Error inesperado durante el consumo protegido: " + e.getMessage());
        }

        return "Error al obtener los datos protegidos.";
    }
}