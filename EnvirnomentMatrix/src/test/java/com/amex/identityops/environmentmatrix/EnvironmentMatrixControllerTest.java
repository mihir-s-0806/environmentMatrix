package com.amex.identityops.environmentmatrix;

import com.amex.identityops.environmentmatrix.hydra.controller.EnvironmentMatrixController;
import com.amex.identityops.environmentmatrix.hydra.model.EnvironmentMatrix;
import com.amex.identityops.environmentmatrix.hydra.service.EnvironmentMatrixService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.*;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EnvironmentMatrixController.class)
class EnvironmentMatrixControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EnvironmentMatrixService environmentMatrixService;

    private EnvironmentMatrix inventory;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        inventory = new EnvironmentMatrix();
        inventory.setId("1");
        inventory.setAimId("AIM123");
        Map<String, String> customFields = new HashMap<>();
        customFields.put("field1", "value1");
        customFields.put("field2", "value2");
        inventory.setCustomFields(customFields);
        // Fully initialize nested objects
        EnvironmentMatrix.Zone zone = new EnvironmentMatrix.Zone();
        zone.setZoneName("Z1");
        zone.setCustomFields(new HashMap<>());
        List<EnvironmentMatrix.Zone> zones = new ArrayList<>();
        zones.add(zone);
        EnvironmentMatrix.Environment environment = new EnvironmentMatrix.Environment();
        environment.setEnvironmentName(EnvironmentMatrix.Environment.EnvironmentName.E1);
        environment.setZones(zones);
        environment.setCustomFields(new HashMap<>());
        List<EnvironmentMatrix.Environment> environments = new ArrayList<>();
        environments.add(environment);
        EnvironmentMatrix.Service service = new EnvironmentMatrix.Service();
        service.setServiceName("S1");
        service.setEnvironments(environments);
        service.setCustomFields(new HashMap<>());
        List<EnvironmentMatrix.Service> services = new ArrayList<>();
        services.add(service);
        EnvironmentMatrix.Project project = new EnvironmentMatrix.Project();
        project.setProject("P1");
        project.setServices(services);
        project.setCustomFields(new HashMap<>());
        List<EnvironmentMatrix.Project> projects = new ArrayList<>();
        projects.add(project);
        inventory.setProjects(projects);
    }

    @Test
    void testGetAllInventories() throws Exception {
        when(environmentMatrixService.getAllInventories()).thenReturn(List.of(inventory));
        mockMvc.perform(get("/api/inventories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].aimId").value("AIM123"))
                .andExpect(jsonPath("$[0].customFields.field1").value("value1"))
                .andExpect(jsonPath("$[0].customFields.field2").value("value2"));
    }

    @Test
    void testCreateInventory() throws Exception {
        when(environmentMatrixService.createInventory(any(EnvironmentMatrix.class))).thenReturn(inventory);
        when(environmentMatrixService.getAllInventories()).thenReturn(List.of(inventory));
        mockMvc.perform(post("/api/inventories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inventory)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aimId").value("AIM123"));
    }

    @Test
    void testAddCustomFieldsAtInventoryLevel() throws Exception {
        List<Map<String, String>> customFields = List.of(Map.of("foo", "bar"), Map.of("baz", "qux"));
        Map<String, String> merged = new HashMap<>();
        for (Map<String, String> map : customFields) {
            merged.putAll(map);
        }
        inventory.setCustomFields(merged);
        when(environmentMatrixService.addCustomKeyValueAtAnyLevel(eq("AIM123"), isNull(), isNull(), isNull(), isNull(), any())).thenReturn(List.of(inventory));
        when(environmentMatrixService.getInventoryByAimId("AIM123")).thenReturn(inventory);
        mockMvc.perform(patch("/api/inventories/aimId/AIM123/customFields/generic")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(customFields)))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String response = result.getResponse().getContentAsString();
                    if (response.startsWith("key already there")) {
                        assertTrue(response.contains("foo") || response.contains("baz"));
                    } else {
                        assertTrue(response.contains("foo") && response.contains("bar"));
                    }
                });
    }

    @Test
    void testAddCustomFieldsAtProjectLevel() throws Exception {
        List<Map<String, String>> customFields = List.of(Map.of("foo", "bar"), Map.of("baz", "qux"));
        Map<String, String> merged = new HashMap<>();
        for (Map<String, String> map : customFields) merged.putAll(map);
        EnvironmentMatrix.Project project = new EnvironmentMatrix.Project();
        project.setProject("P1");
        project.setCustomFields(merged);
        inventory.setProjects(List.of(project));
        when(environmentMatrixService.addCustomKeyValueAtAnyLevel(eq("AIM123"), eq("P1"), isNull(), isNull(), isNull(), any())).thenReturn(List.of(inventory));
        when(environmentMatrixService.getInventoryByAimId("AIM123")).thenReturn(inventory);
        mockMvc.perform(patch("/api/inventories/aimId/AIM123/customFields/generic?projectName=P1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(customFields)))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String response = result.getResponse().getContentAsString();
                    if (response.startsWith("key already there")) {
                        assertTrue(response.contains("foo") || response.contains("baz"));
                    } else {
                        assertTrue(response.contains("bar") && response.contains("baz"));
                    }
                });
    }

    @Test
    void testAddCustomFieldsAtServiceLevel() throws Exception {
        List<Map<String, String>> customFields = List.of(Map.of("foo", "bar"), Map.of("baz", "qux"));
        Map<String, String> merged = new HashMap<>();
        for (Map<String, String> map : customFields) merged.putAll(map);
        EnvironmentMatrix.Service service = new EnvironmentMatrix.Service();
        service.setServiceName("S1");
        service.setCustomFields(merged);
        EnvironmentMatrix.Project project = new EnvironmentMatrix.Project();
        project.setProject("P1");
        project.setServices(List.of(service));
        project.setCustomFields(new HashMap<>());
        inventory.setProjects(List.of(project));
        when(environmentMatrixService.addCustomKeyValueAtAnyLevel(eq("AIM123"), eq("P1"), eq("S1"), isNull(), isNull(), any())).thenReturn(List.of(inventory));
        when(environmentMatrixService.getInventoryByAimId("AIM123")).thenReturn(inventory);
        mockMvc.perform(patch("/api/inventories/aimId/AIM123/customFields/generic?projectName=P1&serviceName=S1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(customFields)))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String response = result.getResponse().getContentAsString();
                    if (response.startsWith("key already there")) {
                        assertTrue(response.contains("foo") || response.contains("baz"));
                    } else {
                        assertTrue(response.contains("bar") && response.contains("baz"));
                    }
                });
    }

    @Test
    void testAddCustomFieldsAtEnvironmentLevel() throws Exception {
        List<Map<String, String>> customFields = List.of(Map.of("foo", "bar"), Map.of("baz", "qux"));
        Map<String, String> merged = new HashMap<>();
        for (Map<String, String> map : customFields) merged.putAll(map);
        EnvironmentMatrix.Environment env = new EnvironmentMatrix.Environment();
        env.setEnvironmentName(EnvironmentMatrix.Environment.EnvironmentName.E1);
        env.setCustomFields(merged);
        EnvironmentMatrix.Service service = new EnvironmentMatrix.Service();
        service.setServiceName("S1");
        service.setEnvironments(List.of(env));
        service.setCustomFields(new HashMap<>());
        EnvironmentMatrix.Project project = new EnvironmentMatrix.Project();
        project.setProject("P1");
        project.setServices(List.of(service));
        project.setCustomFields(new HashMap<>());
        inventory.setProjects(List.of(project));
        when(environmentMatrixService.addCustomKeyValueAtAnyLevel(eq("AIM123"), eq("P1"), eq("S1"), eq("E1"), isNull(), any())).thenReturn(List.of(inventory));
        when(environmentMatrixService.getInventoryByAimId("AIM123")).thenReturn(inventory);
        mockMvc.perform(patch("/api/inventories/aimId/AIM123/customFields/generic?projectName=P1&serviceName=S1&environmentName=E1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(customFields)))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String response = result.getResponse().getContentAsString();
                    if (response.startsWith("key already there")) {
                        assertTrue(response.contains("foo") || response.contains("baz"));
                    } else {
                        assertTrue(response.contains("bar") && response.contains("baz"));
                    }
                });
    }

    @Test
    void testAddCustomFieldsAtZoneLevel() throws Exception {
        List<Map<String, String>> customFields = List.of(Map.of("foo", "bar"), Map.of("baz", "qux"));
        Map<String, String> merged = new HashMap<>();
        for (Map<String, String> map : customFields) merged.putAll(map);
        EnvironmentMatrix.Zone zone = new EnvironmentMatrix.Zone();
        zone.setZoneName("Z1");
        zone.setCustomFields(merged);
        EnvironmentMatrix.Environment env = new EnvironmentMatrix.Environment();
        env.setEnvironmentName(EnvironmentMatrix.Environment.EnvironmentName.E1);
        env.setZones(List.of(zone));
        env.setCustomFields(new HashMap<>());
        EnvironmentMatrix.Service service = new EnvironmentMatrix.Service();
        service.setServiceName("S1");
        service.setEnvironments(List.of(env));
        service.setCustomFields(new HashMap<>());
        EnvironmentMatrix.Project project = new EnvironmentMatrix.Project();
        project.setProject("P1");
        project.setServices(List.of(service));
        project.setCustomFields(new HashMap<>());
        inventory.setProjects(List.of(project));
        when(environmentMatrixService.addCustomKeyValueAtAnyLevel(eq("AIM123"), eq("P1"), eq("S1"), eq("E1"), eq("Z1"), any())).thenReturn(List.of(inventory));
        when(environmentMatrixService.getInventoryByAimId("AIM123")).thenReturn(inventory);
        mockMvc.perform(patch("/api/inventories/aimId/AIM123/customFields/generic?projectName=P1&serviceName=S1&environmentName=E1&zoneName=Z1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(customFields)))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String response = result.getResponse().getContentAsString();
                    if (response.startsWith("key already there")) {
                        assertTrue(response.contains("foo") || response.contains("baz"));
                    } else {
                        assertTrue(response.contains("bar") && response.contains("baz"));
                    }
                });
    }

    @Test
    void testAddCustomFieldsWithDuplicateKeysReturnsMessage() throws Exception {
        // Existing key in inventory
        Map<String, String> existingFields = new HashMap<>();
        existingFields.put("foo", "oldValue");
        inventory.setCustomFields(existingFields);
        // Payload with duplicate key 'foo' and new key 'bar'
        List<Map<String, String>> customFields = List.of(Map.of("foo", "newValue"), Map.of("bar", "barValue"));
        when(environmentMatrixService.addCustomKeyValueAtAnyLevel(eq("AIM123"), isNull(), isNull(), isNull(), isNull(), any())).thenReturn(List.of(inventory));
        mockMvc.perform(patch("/api/inventories/aimId/AIM123/customFields/generic")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(customFields)))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("key already there, its updated with new value: foo")));
    }

    @Test
    void testAddCustomFieldsWithAllNewKeysReturnsInventory() throws Exception {
        // No existing keys in inventory
        inventory.setCustomFields(new HashMap<>());
        List<Map<String, String>> customFields = List.of(Map.of("bar", "barValue"), Map.of("baz", "bazValue"));
        when(environmentMatrixService.addCustomKeyValueAtAnyLevel(eq("AIM123"), isNull(), isNull(), isNull(), isNull(), any())).thenReturn(List.of(inventory));
        mockMvc.perform(patch("/api/inventories/aimId/AIM123/customFields/generic")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(customFields)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customFields.bar").value("barValue"))
                .andExpect(jsonPath("$.customFields.baz").value("bazValue"));
    }
}
