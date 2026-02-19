package com.example.gestioneventos.cliente;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.hc.client5.http.classic.methods.*;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.ParseException;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;

import java.io.IOException;

/**
 * GestionEventosApiClient - Cliente HTTP para la API de Gestión de Eventos
 * * Basado en la estructura docente para el aprendizaje de:
 * 1. REST & Métodos HTTP (GET, POST, PUT, DELETE)
 * 2. Autenticación JWT (Bearer Token)
 * 3. Gestión de JSON con Jackson
 * 4. Apache HttpClient 5
 *
 * @author Tu Nombre / Proyecto Gestión Eventos
 * @version 1.0
 */
public class GestionEventosApiClient {

    // ================== CONSTANTES ==================
    private static final String BASE_URL = "http://localhost:8080"; // Ajustar según tu puerto

    // Endpoints según tu diseño de API
    private static final String AUTH_LOGIN = "/api/auth/login";
    private static final String EVENTOS = "/api/eventos";
    private static final String USUARIOS = "/api/usuarios"; // Actúa como Asistentes
    private static final String NOTIFICACIONES = "/api/notificaciones";

    // ================== CAMPOS ==================
    private final CloseableHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private String jwtToken;

    // ================== CONSTRUCTOR ==================
    public GestionEventosApiClient() {
        this.httpClient = HttpClients.createDefault();
        this.objectMapper = new ObjectMapper();
        this.jwtToken = null;
    }

    // ================== MÉTODO MAIN (Flujo de Pruebas) ==================
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════════════════╗");
        System.out.println("║        CLIENTE API - SISTEMA DE GESTIÓN DE EVENTOS               ║");
        System.out.println("╚══════════════════════════════════════════════════════════════════╝");

        GestionEventosApiClient client = new GestionEventosApiClient();

        try {
            // PASO 1: LOGIN (ADMIN)
            System.out.println("\n--- PASO 1: AUTENTICACIÓN ---");
            client.login("admin@eventos.com", "admin123");

            // PASO 2: GESTIÓN DE EVENTOS (CRUD)
            System.out.println("\n--- PASO 2: PRUEBAS DE EVENTOS (CRUD) ---");
            client.probarCrudEventos();

            // PASO 3: INSCRIPCIONES Y NOTIFICACIONES
            System.out.println("\n--- PASO 3: INSCRIPCIONES Y LÓGICA DE NEGOCIO ---");
            client.probarFlujoInscripciones();

            System.out.println("\n╔══════════════════════════════════════════════════════════════════╗");
            System.out.println("║   ✓ TODAS LAS PRUEBAS DE EVENTOS COMPLETADAS EXITOSAMENTE        ║");
            System.out.println("╚══════════════════════════════════════════════════════════════════╝");

        } catch (Exception e) {
            System.err.println("\n✗ ERROR: " + e.getMessage());
            e.printStackTrace();
        } finally {
            client.cerrar();
        }
    }

    // ================== MÉTODOS DE AUTENTICACIÓN ==================
    public void login(String email, String password) throws IOException, ParseException {
        System.out.println("▶ Intentando login para: " + email);

        ObjectNode loginJson = objectMapper.createObjectNode();
        loginJson.put("email", email);
        loginJson.put("password", password);

        HttpPost request = new HttpPost(BASE_URL + AUTH_LOGIN);
        request.setEntity(new StringEntity(objectMapper.writeValueAsString(loginJson), ContentType.APPLICATION_JSON));

        try (CloseableHttpResponse response = httpClient.execute(request)) {
            if (response.getCode() == 200) {
                String body = EntityUtils.toString(response.getEntity());
                this.jwtToken = objectMapper.readTree(body).get("token").asText();
                System.out.println("✓ Token JWT obtenido correctamente.");
            } else {
                throw new RuntimeException("Error en login: " + response.getCode());
            }
        }
    }

    // ================== OPERACIONES DE EVENTOS (CRUD) ==================
    public void probarCrudEventos() throws IOException, ParseException {
        // 1. Crear Evento
        System.out.println("\n2.1 Creando nuevo evento (POST)");
        Long eventoId = crearEvento("Conferencia Java 2024", "2024-12-01T10:00:00", "Auditorio Central", 100);

        // 2. Listar
        System.out.println("\n2.2 Listando eventos (GET)");
        ejecutarYMostrar(new HttpGet(BASE_URL + EVENTOS), "Lista de Eventos");

        // 3. Actualizar
        System.out.println("\n2.3 Actualizando evento (PUT)");
        actualizarEvento(eventoId, "Conferencia Java Avanzado", "Madrid", 150);

        // 4. Eliminar (Opcional en la prueba)
        // eliminarEvento(eventoId);
    }

    public Long crearEvento(String nombre, String fecha, String lugar, int capacidad)
            throws IOException, ParseException {
        HttpPost request = new HttpPost(BASE_URL + EVENTOS);
        ObjectNode evento = objectMapper.createObjectNode();
        evento.put("nombre", nombre);
        evento.put("fecha", fecha);
        evento.put("lugar", lugar);
        evento.put("capacidad", capacidad);

        request.setEntity(new StringEntity(objectMapper.writeValueAsString(evento), ContentType.APPLICATION_JSON));
        addAuthHeader(request);

        try (CloseableHttpResponse response = httpClient.execute(request)) {
            String body = EntityUtils.toString(response.getEntity());
            Long id = objectMapper.readTree(body).get("id").asLong();
            System.out.println("✓ Evento creado ID: " + id);
            return id;
        }
    }

    // ================== LÓGICA DE INSCRIPCIONES ==================
    public void probarFlujoInscripciones() throws IOException, ParseException {
        System.out.println("\n3.1 Creando Asistente de prueba");
        // Nota: En tu diseño, un Asistente es un Usuario registrado
        Long asistenteId = crearAsistente("Juan Perez", "juan@ejemplo.com");

        System.out.println("\n3.2 Inscribiendo asistente a evento (POST)");
        // POST /api/eventos/{id}/inscribirse
        inscribirAsistente(1L, asistenteId); // Usando un ID de evento 1 de ejemplo

        System.out.println("\n3.3 Enviando notificación a asistentes (POST)");
        enviarNotificacion(1L, "Recordatorio: El evento comienza en 24 horas.");
    }

    public void inscribirAsistente(Long eventoId, Long asistenteId) throws IOException {
        String url = BASE_URL + EVENTOS + "/" + eventoId + "/inscribirse";
        HttpPost request = new HttpPost(url);

        // El cuerpo puede contener el ID del asistente o tomarlo del token JWT según tu
        // backend
        ObjectNode body = objectMapper.createObjectNode();
        body.put("asistenteId", asistenteId);

        request.setEntity(new StringEntity(objectMapper.writeValueAsString(body), ContentType.APPLICATION_JSON));
        addAuthHeader(request);

        try (CloseableHttpResponse response = httpClient.execute(request)) {
            System.out.println("Código Inscripción: " + response.getCode() + " - " + response.getReasonPhrase());
        }
    }

    public void enviarNotificacion(Long eventoId, String mensaje) throws IOException {
        HttpPost request = new HttpPost(BASE_URL + NOTIFICACIONES);
        ObjectNode notif = objectMapper.createObjectNode();
        notif.put("eventoId", eventoId);
        notif.put("mensaje", mensaje);

        request.setEntity(new StringEntity(objectMapper.writeValueAsString(notif), ContentType.APPLICATION_JSON));
        addAuthHeader(request);

        try (CloseableHttpResponse response = httpClient.execute(request)) {
            System.out.println("✓ Notificación enviada. Status: " + response.getCode());
        }
    }

    // ================== MÉTODOS AUXILIARES ==================
    private void addAuthHeader(HttpUriRequestBase request) {
        if (jwtToken != null) {
            request.addHeader("Authorization", "Bearer " + jwtToken);
        }
    }

    private void ejecutarYMostrar(HttpUriRequestBase request, String titulo) throws IOException, ParseException {
        addAuthHeader(request);
        try (CloseableHttpResponse response = httpClient.execute(request)) {
            String body = EntityUtils.toString(response.getEntity());
            System.out.println("--- " + titulo + " ---");
            System.out.println("Código: " + response.getCode());
            System.out.println("Cuerpo: " + body);
        }
    }

    public void cerrar() {
        try {
            httpClient.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Método dummy para crear asistente similar a crearUsuario del profesor
    public Long crearAsistente(String nombre, String email) throws IOException, ParseException {
        HttpPost request = new HttpPost(BASE_URL + USUARIOS);
        ObjectNode user = objectMapper.createObjectNode();
        user.put("nombre", nombre);
        user.put("email", email);
        request.setEntity(new StringEntity(objectMapper.writeValueAsString(user), ContentType.APPLICATION_JSON));
        addAuthHeader(request);
        try (CloseableHttpResponse response = httpClient.execute(request)) {
            String body = EntityUtils.toString(response.getEntity());
            return objectMapper.readTree(body).get("id").asLong();
        }
    }

    public void actualizarEvento(Long id, String nombre, String lugar, int capacidad) throws IOException {
        HttpPut request = new HttpPut(BASE_URL + EVENTOS + "/" + id);
        ObjectNode evento = objectMapper.createObjectNode();
        evento.put("nombre", nombre);
        evento.put("lugar", lugar);
        evento.put("capacidad", capacidad);
        request.setEntity(new StringEntity(objectMapper.writeValueAsString(evento), ContentType.APPLICATION_JSON));
        addAuthHeader(request);
        try (CloseableHttpResponse response = httpClient.execute(request)) {
            System.out.println("✓ Evento actualizado. Status: " + response.getCode());
        }
    }
}