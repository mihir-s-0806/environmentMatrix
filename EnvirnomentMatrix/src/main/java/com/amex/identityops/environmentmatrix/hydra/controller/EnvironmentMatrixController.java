package com.amex.identityops.environmentmatrix.hydra.controller;

import com.amex.identityops.environmentmatrix.hydra.model.EnvironmentMatrix;
import com.amex.identityops.environmentmatrix.hydra.service.EnvironmentMatrixService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "${ENV_MATRIX_UI}")
@RestController
@RequestMapping("/api/environmentmatrix")
@Tag(name= "Environment Matrix API")
public class EnvironmentMatrixController {
    private static final Logger logger = LoggerFactory.getLogger(EnvironmentMatrixController.class);
    @Autowired
    private EnvironmentMatrixService environmentMatrixService;

    //Get all Inventories

    @GetMapping
    @Operation(summary = "Get all EnvironmentMatrix data in database", description = "Retrieve a list of all inventories in the system")
    public List<EnvironmentMatrix> getEnvironmentMatrices() {
        logger.info("Fetching all inventories");
        return environmentMatrixService.getAllInventories();
    }

    //Get count of AIM Ids present
    @GetMapping("/count")
    @Operation(
            summary = "Get AIM ID count",
            description = "Get the total number of AIM IDs present in the inventory."
    )
    public ResponseEntity<Long> getInventoryCount() {
        long count = environmentMatrixService.getInventoryCount();
        return ResponseEntity.ok(count);
    }

    //Get count of Projects present
    @GetMapping("/projectCount")
    @Operation(
            summary = "Get Project count",
            description = "Get the total number of projects present in the inventory."
    )
    public ResponseEntity<Long> getProjectCount() {
        long count = environmentMatrixService.getProjectCount();
        return ResponseEntity.ok(count);
    }

    //Get count of Services  present
    @GetMapping("/serviceCount")
    @Operation(
            summary = "Get Service count",
            description = "Get the total number of services present in the inventory."
    )
    public ResponseEntity<Long> getServiceCount() {
        long count = environmentMatrixService.getServiceCount();
        return ResponseEntity.ok(count);
    }

    //Create Inventory
    @PostMapping
    @Operation(
            summary = "Create Inventory",
            description = "Create a new EnvironmentMatrix inventory record."
    )
    public ResponseEntity<Object> createInventory(@RequestBody EnvironmentMatrix inventory) {
        logger.info("Creating inventory: {}", inventory);
        Object result = environmentMatrixService.createInventory(inventory);
        if (result instanceof String) {
            String msg = (String) result;
            if (msg.startsWith("Resource created with aimid")) {
                return ResponseEntity.status(201).body(msg);
            } else {
                return ResponseEntity.status(409).body(msg);
            }
        }
        // Fallback: should not happen
        return ResponseEntity.status(500).body("Unexpected response");
    }

    //Update Inventory based on AIM Id, Project, and Service Name
    //updateInventoryByAimIdProjectService method should update everything other than aimId, project, serviceName, environmentname, zonename
    @PutMapping("/aimId/{aimId}/project/{projectName}/service/{serviceName}")
    @Operation(
            summary = "Update Inventory by AIM ID, Project, and Service Name",
            description = "Update an existing EnvironmentMatrix record except for aimId, project, serviceName, environmentName, and zoneName."
    )
    public EnvironmentMatrix updateInventorEnvironmentMatrix(
            @PathVariable String aimId,
            @PathVariable String projectName,
            @PathVariable String serviceName,
            @RequestBody EnvironmentMatrix inventory) {
        logger.info("Updating inventory with aimId: {}, project: {}, serviceName: {} | Data: {}", aimId, projectName, serviceName, inventory);
        return environmentMatrixService.updateInventoryByAimIdProjectService(aimId, projectName, serviceName, inventory);
    }

    //Delete Inventory by AIM ID
    @DeleteMapping("/aimId/{aimId}")
    @Operation(
            summary = "Delete Inventory by AIM ID",
            description = "Delete an EnvironmentMatrix record by its AIM ID."
    )
    public ResponseEntity<Object> deleteInventoryByAimId(@PathVariable String aimId) {
        logger.info("Deleting inventory with aimId: {}", aimId);
        Object result = environmentMatrixService.deleteInventoryByAimId(aimId);
        if (result instanceof String) {
            String msg = (String) result;
            if (msg.startsWith("Inventory deleted for aimId")) {
                return ResponseEntity.ok(msg);
            } else if (msg.equals("This AIMID doesnot exist")) {
                return ResponseEntity.status(404).body(msg);
            }
        }
        // Fallback: should not happen
        return ResponseEntity.status(500).body("Unexpected response");
    }

    //Get Inventories by AIM Id
//    @GetMapping("/aimId/{aimId}")
//    public Inventory getInventoryByAimId(@PathVariable String aimId) {
//        logger.info("Fetching inventory with aimId: {}", aimId);
//        return inventoryService.getInventoryByAimId(aimId);
//    }

    @GetMapping("/aimId/{aimId}")
    @Operation(
            summary = "Get Inventory by AIM ID",
            description = "Retrieve an EnvironmentMatrix record by its AIM ID."
    )
    public  ResponseEntity<Object> getInventoryByAimId(@PathVariable String aimId) {
        logger.info("Fetching inventory with aimId: {}", aimId);
        Object inventory = environmentMatrixService.getInventoryByAimId(aimId);
        if (inventory != null) {
            return ResponseEntity.ok(inventory);
        } else {
            return ResponseEntity.status(404).body("Record is not present in database");
        }
    }


    //Add list of Environments to a Service within a Project in an Inventory identified by AIM ID
    @PatchMapping("/aimId/{aimId}/project/{projectName}/service/{serviceName}/environment")
    @Operation(
            summary = "Add Environments to Service",
            description = "Add a list of environments to a service within a project in an inventory identified by AIM ID."
    )
    public ResponseEntity<?> addEnvironmentToService(
            @PathVariable String aimId,
            @PathVariable String projectName,
            @PathVariable String serviceName,
            @RequestBody List<EnvironmentMatrix.Environment> newEnvironments
    ) {
        logger.info("Adding environments to service: aimId={}, projectName={}, serviceName={}, environments={}", aimId, projectName, serviceName, newEnvironments);
        try {
            Object result = environmentMatrixService.addEnvironmentToService(aimId, projectName, serviceName, newEnvironments);
            if (result instanceof String) {
                return switch ((String) result) {
                    case "ERROR:INVALID_BODY" ->
                            ResponseEntity.badRequest().body("Request body must contain a non-empty list of environments.");
                    case "ERROR:INVENTORY_NOT_FOUND" ->
                            ResponseEntity.status(404).body("Inventory with aimId '" + aimId + "' not found.");
                    case "ERROR:PROJECT_NOT_FOUND" ->
                            ResponseEntity.status(404).body("Project '" + projectName + "' not found in inventory.");
                    case "ERROR:SERVICE_NOT_FOUND" ->
                            ResponseEntity.status(404).body("Service '" + serviceName + "' not found in project.");
                    case "SUCCESS:DUPLICATE_UPDATED" ->
                            ResponseEntity.ok("Duplicate environmentName, values are updated");
                    default -> ResponseEntity.status(500).body("Unknown error occurred.");
                };
            }
            return ResponseEntity.ok(result);
        } catch (Exception ex) {
            logger.error("Error adding environments to service: {}", ex.getMessage(), ex);
            return ResponseEntity.status(500).body("Internal server error: " + ex.getMessage());
        }
    }

    //Add list of Zones to an Environment within a Service within a Project in an Inventory identified by AIM ID
    @PatchMapping("/aimId/{aimId}/project/{projectName}/service/{serviceName}/environment/{environmentName}/zone")
    @Operation(
            summary = "Add Zones to Environment",
            description = "Add a list of zones to an environment within a service and project in an inventory identified by AIM ID."
    )
    public ResponseEntity<?> addZoneToEnvironment(
            @PathVariable String aimId,
            @PathVariable String projectName,
            @PathVariable String serviceName,
            @PathVariable String environmentName,
            @RequestBody List<EnvironmentMatrix.Zone> newZones
    ) {
        logger.info("Adding zones to environment: aimId={}, projectName={}, serviceName={}, environmentName={}, zones={}", aimId, projectName, serviceName, environmentName, newZones);
        try {
            Object result = environmentMatrixService.addZoneToEnvironment(aimId, projectName, serviceName, environmentName, newZones);
            if (result instanceof String) {
                return switch ((String) result) {
                    case "ERROR:INVALID_BODY" ->
                            ResponseEntity.badRequest().body("Request body must contain a non-empty list of zones.");
                    case "ERROR:INVENTORY_NOT_FOUND" ->
                            ResponseEntity.status(404).body("Inventory with aimId '" + aimId + "' not found.");
                    case "ERROR:PROJECT_NOT_FOUND" ->
                            ResponseEntity.status(404).body("Project '" + projectName + "' not found in inventory.");
                    case "ERROR:SERVICE_NOT_FOUND" ->
                            ResponseEntity.status(404).body("Service '" + serviceName + "' not found in project.");
                    case "ERROR:ENVIRONMENT_NOT_FOUND" ->
                            ResponseEntity.status(404).body("Environment '" + environmentName + "' not found in service.");
                    case "SUCCESS:DUPLICATE_UPDATED" -> ResponseEntity.ok("Duplicate zoneName, values are updated");
                    default -> ResponseEntity.status(500).body("Unknown error occurred.");
                };
            }
            return ResponseEntity.ok(result);
        } catch (Exception ex) {
            logger.error("Error adding zones to environment: {}", ex.getMessage(), ex);
            return ResponseEntity.status(500).body("Internal server error: " + ex.getMessage());
        }
    }


    //Retrive list of Services by Project Name within an Inventory identified by AIM ID
//    @GetMapping("/aimId/{aimId}/project/{projectName}/services")
//    public List<Inventory.Service> getServicesByProject(
//            @PathVariable String aimId,
//            @PathVariable String projectName
//    ) {
//        logger.info("Fetching services for project: aimId={}, projectName={}", aimId, projectName);
//        return inventoryService.getServicesByProject(aimId, projectName);
//    }

    @GetMapping("/aimId/{aimId}/project/{projectName}/service")
    @Operation(
            summary = "Get Services by Project",
            description = "Retrieve a list of services by project name within an inventory identified by AIM ID."
    )
    public ResponseEntity<?> getServicesByProject(
            @PathVariable String aimId,
            @PathVariable String projectName
    ) {
        logger.info("Fetching services for project: aimId={}, projectName={}", aimId, projectName);
        List<EnvironmentMatrix.Service> services = environmentMatrixService.getServicesByProject(aimId, projectName);
        if (services == null || services.isEmpty()) {
            return ResponseEntity.status(404).body("No services found for the given project ="+projectName+" and AIM ID ="+aimId);
        }
        return ResponseEntity.ok(services);
    }


    //Retrive list of Environments by Service Name within a Project in an Inventory identified by AIM ID
//    @GetMapping("/aimId/{aimId}/project/{projectName}/service/{serviceName}/environments")
//    public List<Inventory.Environment> getEnvironmentsByService(
//            @PathVariable String aimId,
//            @PathVariable String projectName,
//            @PathVariable String serviceName
//    ) {
//        logger.info("Fetching environments for service: aimId={}, projectName={}, serviceName={}", aimId, projectName, serviceName);
//        return inventoryService.getEnvironmentsByService(aimId, projectName, serviceName);
//    }

    @GetMapping("/aimId/{aimId}/project/{projectName}/service/{serviceName}/environment")
    @Operation(
            summary = "Get Environments by Service",
            description = "Retrieve a list of environments by service name within a project in an inventory identified by AIM ID."
    )
    public ResponseEntity<?> getEnvironmentsByService(
            @PathVariable String aimId,
            @PathVariable String projectName,
            @PathVariable String serviceName
    ) {
        logger.info("Fetching environments for service: aimId={}, projectName={}, serviceName={}", aimId, projectName, serviceName);
        List<EnvironmentMatrix.Environment> environments = environmentMatrixService.getEnvironmentsByService(aimId, projectName, serviceName);
        if (environments == null || environments.isEmpty()) {
            return ResponseEntity.status(404).body("No environments found for the given service ="+serviceName+" in project ="+projectName+" and AIM ID ="+aimId);
        }
        return ResponseEntity.ok(environments);
    }

    //Update Environment by Environment Name within a Service within a Project in an Inventory identified by AIM ID
    @PutMapping("/aimId/{aimId}/project/{projectName}/service/{serviceName}/environment/{environmentName}")
    @Operation(
            summary = "Update Environment",
            description = "Update an environment by environment name within a service and project in an inventory identified by AIM ID."
    )
    public EnvironmentMatrix updateEnvironment(
            @PathVariable String aimId,
            @PathVariable String projectName,
            @PathVariable String serviceName,
            @PathVariable String environmentName,
            @RequestBody EnvironmentMatrix.Environment updatedEnvironment
    ) {
        logger.info("Updating environment: aimId={}, projectName={}, serviceName={}, environmentName={}, data={}", aimId, projectName, serviceName, environmentName, updatedEnvironment);
        return environmentMatrixService.updateEnvironment(aimId, projectName, serviceName, environmentName, updatedEnvironment);
    }

    //Update Zone based on Zone Name within an Environment within a Service within a Project in an Inventory identified by AIM ID
//    @PutMapping("/aimId/{aimId}/project/{projectName}/service/{serviceName}/environment/{environmentName}/zone/{zoneName}")
//    public Inventory updateZone(
//            @PathVariable String aimId,
//            @PathVariable String projectName,
//            @PathVariable String serviceName,
//            @PathVariable String environmentName,
//            @PathVariable String zoneName,
//            @RequestBody Inventory.Zone updatedZone
//    ) {
//        logger.info("Updating zone: aimId={}, projectName={}, serviceName={}, environmentName={}, zoneName={}, data={}", aimId, projectName, serviceName, environmentName, zoneName, updatedZone);
//        return inventoryService.updateZone(aimId, projectName, serviceName, environmentName, zoneName, updatedZone);
//    }

    @PutMapping("/aimId/{aimId}/project/{projectName}/service/{serviceName}/environment/{environmentName}/zone/{zoneName}")
    @Operation(
            summary = "Update Zone",
            description = "Update a zone by zone name within an environment, service, and project in an inventory identified by AIM ID."
    )
    public ResponseEntity<?> updateZone(
            @PathVariable String aimId,
            @PathVariable String projectName,
            @PathVariable String serviceName,
            @PathVariable String environmentName,
            @PathVariable String zoneName,
            @RequestBody EnvironmentMatrix.Zone updatedZone
    ) {
        logger.info("Updating zone: aimId={}, projectName={}, serviceName={}, environmentName={}, zoneName={}, data={}", aimId, projectName, serviceName, environmentName, zoneName, updatedZone);
        EnvironmentMatrix result = environmentMatrixService.updateZone(aimId, projectName, serviceName, environmentName, zoneName, updatedZone);
        if (result != null) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.status(404).body("Zone not found for the given parameters.");
        }
    }

    // Add custom key-value pairs at any level (Inventory, Project, Service, Environment, Zone) identified by AIM ID
    // Example URL patterns:
    // /api/inventories/aimId/{aimId}/customFields/generic
    // /api/inventories/aimId/{aimId}/customFields/generic?projectName=ProjectA
    // /api/inventories/aimId/{aimId}/customFields/generic?projectName=ProjectA&serviceName=Service1
    // /api/inventories/aimId/{aimId}/customFields/generic?projectName=ProjectA&serviceName=Service1&environmentName=Env1
    // /api/inventories/aimId/{aimId}/customFields/generic?projectName=ProjectA&service
    @PatchMapping("/aimId/{aimId}/customFields/generic")
    @Operation(
            summary = "Add Custom Key-Value Pairs",
            description = "Add custom key-value pairs at any level (Inventory, Project, Service, Environment, Zone) identified by AIM ID. Use query parameters to specify the level."
    )
    public ResponseEntity<?> addCustomKeyValueAtAnyLevel(
            @PathVariable String aimId,
            @RequestParam(required = false) String projectName,
            @RequestParam(required = false) String serviceName,
            @RequestParam(required = false) String environmentName,
            @RequestParam(required = false) String zoneName,
            @RequestBody(required = false) List<Map<String, String>> keyValuePairs
    ) {
        logger.info("Adding custom key-value pairs: aimId={}, projectName={}, serviceName={}, environmentName={}, zoneName={}, keyValuePairs={}", aimId, projectName, serviceName, environmentName, zoneName, keyValuePairs);
        try {
            if (keyValuePairs == null || keyValuePairs.isEmpty()) {
                return ResponseEntity.badRequest().body("Request body must contain key-value pairs.");
            }
            // Merge all key-value pairs, last value wins
            Map<String, String> mergedMap = new java.util.HashMap<>();
            for (Map<String, String> map : keyValuePairs) {
                mergedMap.putAll(map);
            }
            // Find existing keys at the target level before update
            EnvironmentMatrix inventory = environmentMatrixService.getInventoryByAimId(aimId);
            if (inventory == null) {
                return ResponseEntity.status(404).body("Inventory with aimId '" + aimId + "' not found.");
            }
            java.util.Set<String> existingKeys = new java.util.HashSet<>();
            if (projectName == null) {
                if (inventory.getCustomFields() != null) {
                    existingKeys.addAll(inventory.getCustomFields().keySet());
                }
            } else if (inventory.getProjects() != null) {
                for (EnvironmentMatrix.Project project : inventory.getProjects()) {
                    if (project.getProject().equals(projectName)) {
                        if (serviceName == null) {
                            if (project.getCustomFields() != null) {
                                existingKeys.addAll(project.getCustomFields().keySet());
                            }
                        } else if (project.getServices() != null) {
                            for (EnvironmentMatrix.Service service : project.getServices()) {
                                if (service.getServiceName().equals(serviceName)) {
                                    if (environmentName == null) {
                                        if (service.getCustomFields() != null) {
                                            existingKeys.addAll(service.getCustomFields().keySet());
                                        }
                                    } else if (service.getEnvironments() != null) {
                                        for (EnvironmentMatrix.Environment env : service.getEnvironments()) {
                                            if (env.getEnvironmentName().equals(environmentName)) {
                                                if (zoneName == null) {
                                                    if (env.getCustomFields() != null) {
                                                        existingKeys.addAll(env.getCustomFields().keySet());
                                                    }
                                                } else if (env.getZones() != null) {
                                                    for (EnvironmentMatrix.Zone zone : env.getZones()) {
                                                        if (zone.getZoneName().equals(zoneName)) {
                                                            if (zone.getCustomFields() != null) {
                                                                existingKeys.addAll(zone.getCustomFields().keySet());
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            // Find which keys are being updated
            java.util.List<String> updatedKeys = new java.util.ArrayList<>();
            for (String key : mergedMap.keySet()) {
                if (existingKeys.contains(key)) {
                    updatedKeys.add(key);
                }
            }
            List<EnvironmentMatrix> result = environmentMatrixService.addCustomKeyValueAtAnyLevel(aimId, projectName, serviceName, environmentName, zoneName, mergedMap);
            if (result == null || result.isEmpty()) {
                // Determine which entity was not found
                EnvironmentMatrix invCheck = environmentMatrixService.getInventoryByAimId(aimId);
                if (invCheck == null) {
                    return ResponseEntity.status(404).body("Inventory with aimId '" + aimId + "' not found.");
                }
                if (projectName != null) {
                    boolean found = invCheck.getProjects() != null && invCheck.getProjects().stream().anyMatch(p -> p.getProject().equals(projectName));
                    if (!found)
                        return ResponseEntity.status(404).body("Project '" + projectName + "' not found in inventory.");
                }
                if (serviceName != null) {
                    boolean found = invCheck.getProjects() != null && invCheck.getProjects().stream()
                            .flatMap(p -> p.getServices() != null ? p.getServices().stream() : java.util.stream.Stream.empty())
                            .anyMatch(s -> s.getServiceName().equals(serviceName));
                    if (!found)
                        return ResponseEntity.status(404).body("Service '" + serviceName + "' not found in project.");
                }
                if (environmentName != null) {
                    boolean found = invCheck.getProjects() != null && invCheck.getProjects().stream()
                            .flatMap(p -> p.getServices() != null ? p.getServices().stream() : java.util.stream.Stream.empty())
                            .flatMap(s -> s.getEnvironments() != null ? s.getEnvironments().stream() : java.util.stream.Stream.empty())
                            .anyMatch(e -> e.getEnvironmentName().equals(environmentName));
                    if (!found)
                        return ResponseEntity.status(404).body("Environment '" + environmentName + "' not found in service.");
                }
                if (zoneName != null) {
                    boolean found = invCheck.getProjects() != null && invCheck.getProjects().stream()
                            .flatMap(p -> p.getServices() != null ? p.getServices().stream() : java.util.stream.Stream.empty())
                            .flatMap(s -> s.getEnvironments() != null ? s.getEnvironments().stream() : java.util.stream.Stream.empty())
                            .flatMap(e -> e.getZones() != null ? e.getZones().stream() : java.util.stream.Stream.empty())
                            .anyMatch(z -> z.getZoneName().equals(zoneName));
                    if (!found)
                        return ResponseEntity.status(404).body("Zone '" + zoneName + "' not found in environment.");
                }
                // Fallback
                return ResponseEntity.status(404).body("Entity not found for the given parameters.");
            }
            if (!updatedKeys.isEmpty()) {
                return ResponseEntity.ok("key already there, its updated with new value: " + String.join(", ", updatedKeys));
            }
            return ResponseEntity.ok(result);
        } catch (Exception ex) {
            logger.error("Error adding custom key-value pairs: {}", ex.getMessage(), ex);
            return ResponseEntity.status(500).body("Internal server error: " + ex.getMessage());
        }
    }

    @PutMapping("/aimId/{aimId}")
    @Operation(
            summary = "Update Inventory by AIM ID",
            description = "Update an EnvironmentMatrix inventory record by its AIM ID."
    )
    public ResponseEntity<?> updateInventoryByAimId(
            @PathVariable String aimId,
            @RequestBody EnvironmentMatrix updatedInventory) {
        logger.info("Updating inventory with aimId: {}, data: {}", aimId, updatedInventory);
        EnvironmentMatrix result = environmentMatrixService.updateInventoryByAimId(aimId, updatedInventory);
        if (result != null) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.status(404).body("Inventory with aimId '" + aimId + "' not found.");
        }
    }



}
