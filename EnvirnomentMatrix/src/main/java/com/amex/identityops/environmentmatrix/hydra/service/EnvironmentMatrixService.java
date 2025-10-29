package com.amex.identityops.environmentmatrix.hydra.service;

import com.amex.identityops.environmentmatrix.hydra.model.EnvironmentMatrix;
import com.amex.identityops.environmentmatrix.hydra.repository.EnvironmentMatrixRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class EnvironmentMatrixService {
    private static final Logger logger = LoggerFactory.getLogger(EnvironmentMatrixService.class);
    @Autowired
    private EnvironmentMatrixRepository environmentMatrixRepository;

    public List<EnvironmentMatrix> getAllInventories() {
        logger.info("Fetching all inventories from repository");
        return environmentMatrixRepository.findAll();
    }

    public Object createInventory(EnvironmentMatrix inventory) {
        logger.info("Creating inventory: {}", inventory);
        Optional<EnvironmentMatrix> existingInventoryOpt = environmentMatrixRepository.findByAimId(inventory.getAimId());
        if (existingInventoryOpt.isPresent()) {
            String msg = "This AIMID already exists";
            logger.warn(msg);
            return msg;
        } else {
            // Validate hostingPlatform and environmentName enums
            if (inventory.getProjects() != null) {
                for (EnvironmentMatrix.Project project : inventory.getProjects()) {
                    if (project.getServices() != null) {
                        for (EnvironmentMatrix.Service service : project.getServices()) {
                            if (service.getHostingPlatform() == null) {
                                String msg = "HostingPlatform is required for service: " + service.getServiceName();
                                logger.warn(msg);
                                return msg;
                            }
                            if (!EnumSet.allOf(EnvironmentMatrix.Service.HostingPlatform.class).contains(service.getHostingPlatform())) {
                                String msg = "Invalid HostingPlatform value for service: " + service.getServiceName();
                                logger.warn(msg);
                                return msg;
                            }
                            if (service.getServiceStatus() == null) {
                                String msg = "ServiceStatus is required for service: " + service.getServiceName();
                                logger.warn(msg);
                                return msg;
                            }
                            if (!EnumSet.allOf(EnvironmentMatrix.Service.ServiceStatus.class).contains(service.getServiceStatus())) {
                                String msg = "Invalid ServiceStatus value for service: " + service.getServiceName();
                                logger.warn(msg);
                                return msg;
                            }
                            if (service.getApplicationDomain() == null) {
                                String msg = "ApplicationDomain is required for service: " + service.getServiceName();
                                logger.warn(msg);
                                return msg;
                            }
                            if (!EnumSet.allOf(EnvironmentMatrix.Service.ApplicationDomain.class).contains(service.getApplicationDomain())) {
                                String msg = "Invalid ApplicationDomain value for service: " + service.getServiceName();
                                logger.warn(msg);
                                return msg;
                            }
                            if (service.getEnvironments() != null) {
                                for (EnvironmentMatrix.Environment environment : service.getEnvironments()) {
                                    if (environment.getEnvironmentName() == null) {
                                        String msg = "EnvironmentName is required for environment in service: " + service.getServiceName();
                                        logger.warn(msg);
                                        return msg;
                                    }
                                    if (!EnumSet.allOf(EnvironmentMatrix.Environment.EnvironmentName.class).contains(environment.getEnvironmentName())) {
                                        String msg = "Invalid EnvironmentName value for environment in service: " + service.getServiceName();
                                        logger.warn(msg);
                                        return msg;
                                    }
                                }
                            }
                        }
                    }
                }
            }
            environmentMatrixRepository.save(inventory);
            String successMsg = String.format(
                "Resource created with aimid =%s", inventory.getAimId()
            );
            logger.info(successMsg);
            return successMsg;
        }
    }

    public EnvironmentMatrix updateInventoryByAimId(String aimId, EnvironmentMatrix updatedInventory) {
        logger.info("Updating inventory by aimId: {} | Data: {}", aimId, updatedInventory);
        Optional<EnvironmentMatrix> existingOpt = environmentMatrixRepository.findByAimId(aimId);
        if (existingOpt.isPresent()) {
            EnvironmentMatrix existing = existingOpt.get();
            // Do NOT update aimId
            // Only update non-important fields at the top level
            existing.setCustomFields(updatedInventory.getCustomFields());
            if (updatedInventory.getProjects() != null && existing.getProjects() != null) {
                for (int i = 0; i < existing.getProjects().size(); i++) {
                    EnvironmentMatrix.Project existingProject = existing.getProjects().get(i);
                    EnvironmentMatrix.Project updatedProject = updatedInventory.getProjects().size() > i ? updatedInventory.getProjects().get(i) : null;
                    if (updatedProject != null) {
                        // Do NOT update project name
                        existingProject.setCustomFields(updatedProject.getCustomFields());
                        if (updatedProject.getServices() != null && existingProject.getServices() != null) {
                            for (int j = 0; j < existingProject.getServices().size(); j++) {
                                EnvironmentMatrix.Service existingService = existingProject.getServices().get(j);
                                EnvironmentMatrix.Service updatedService = updatedProject.getServices().size() > j ? updatedProject.getServices().get(j) : null;
                                if (updatedService != null) {
                                    // Do NOT update serviceName
                                    existingService.setCustomFields(updatedService.getCustomFields());
                                    existingService.setApplicationDomain(updatedService.getApplicationDomain());
                                    existingService.setHostingPlatform(updatedService.getHostingPlatform());
                                    existingService.setServiceStatus(updatedService.getServiceStatus());
                                    if (updatedService.getEnvironments() != null && existingService.getEnvironments() != null) {
                                        for (int k = 0; k < existingService.getEnvironments().size(); k++) {
                                            EnvironmentMatrix.Environment existingEnv = existingService.getEnvironments().get(k);
                                            EnvironmentMatrix.Environment updatedEnv = updatedService.getEnvironments().size() > k ? updatedService.getEnvironments().get(k) : null;
                                            if (updatedEnv != null) {
                                                // Do NOT update environmentName
                                                existingEnv.setHydraGtm(updatedEnv.getHydraGtm());
                                                existingEnv.setCanonicalNameHydra(updatedEnv.getCanonicalNameHydra());
                                                existingEnv.setEcpGtm(updatedEnv.getEcpGtm());
                                                existingEnv.setFirewallProfile(updatedEnv.getFirewallProfile());
                                                existingEnv.setCustomFields(updatedEnv.getCustomFields());
                                                if (updatedEnv.getZones() != null && existingEnv.getZones() != null) {
                                                    for (int l = 0; l < existingEnv.getZones().size(); l++) {
                                                        EnvironmentMatrix.Zone existingZone = existingEnv.getZones().get(l);
                                                        EnvironmentMatrix.Zone updatedZone = updatedEnv.getZones().size() > l ? updatedEnv.getZones().get(l) : null;
                                                        if (updatedZone != null) {
                                                            // Do NOT update zoneName
                                                            existingZone.setVipName(updatedZone.getVipName());
                                                            existingZone.setVipIp(updatedZone.getVipIp());
                                                            existingZone.setF5Device(updatedZone.getF5Device());
                                                            existingZone.setFirewall(updatedZone.getFirewall());
                                                            existingZone.setPodCount(updatedZone.getPodCount());
                                                            existingZone.setCpu(updatedZone.getCpu());
                                                            existingZone.setMemory(updatedZone.getMemory());
                                                            existingZone.setCustomFields(updatedZone.getCustomFields());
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
            logger.info("Inventory updated for aimId: {} (important keys preserved)", aimId);
            return environmentMatrixRepository.save(existing);
        } else {
            logger.warn("Inventory not found for aimId: {}", aimId);
            return null;
        }
    }

    public EnvironmentMatrix updateInventoryByAimIdProjectService(String aimId, String projectName, String serviceName, EnvironmentMatrix updatedInventory) {
        logger.info("Updating inventory by aimId={}, project={}, serviceName={} | Data: {}", aimId, projectName, serviceName, updatedInventory);
        List<EnvironmentMatrix> inventories = environmentMatrixRepository.findAllByAimId(aimId);
        for (EnvironmentMatrix inventory : inventories) {
            if (inventory.getProjects() != null) {
                for (EnvironmentMatrix.Project project : inventory.getProjects()) {
                    if (project.getProject().equals(projectName) && project.getServices() != null) {
                        for (EnvironmentMatrix.Service service : project.getServices()) {
                            if (service.getServiceName().equals(serviceName)) {
                                EnvironmentMatrix.Service updatedService = updatedInventory.getProjects().get(0).getServices().get(0);
                                if (updatedService.getEnvironments() != null && service.getEnvironments() != null) {
                                    for (EnvironmentMatrix.Environment existingEnv : service.getEnvironments()) {
                                        for (EnvironmentMatrix.Environment newEnv : updatedService.getEnvironments()) {
                                            if (existingEnv.getEnvironmentName().equals(newEnv.getEnvironmentName())) {
                                                // Update all environment fields except environmentName
                                                existingEnv.setHydraGtm(newEnv.getHydraGtm());
                                                existingEnv.setCanonicalNameHydra(newEnv.getCanonicalNameHydra());
                                                existingEnv.setEcpGtm(newEnv.getEcpGtm());
                                                existingEnv.setFirewallProfile(newEnv.getFirewallProfile());
                                                existingEnv.setCustomFields(newEnv.getCustomFields());
                                                // removed setOtherField and getOtherFields
                                                if (newEnv.getZones() != null && existingEnv.getZones() != null) {
                                                    for (EnvironmentMatrix.Zone existingZone : existingEnv.getZones()) {
                                                        for (EnvironmentMatrix.Zone newZone : newEnv.getZones()) {
                                                            if (existingZone.getZoneName().equals(newZone.getZoneName())) {
                                                                // Update all zone fields except zoneName
                                                                existingZone.setVipName(newZone.getVipName());
                                                                existingZone.setVipIp(newZone.getVipIp());
                                                                existingZone.setF5Device(newZone.getF5Device());
                                                                existingZone.setFirewall(newZone.getFirewall());
                                                                existingZone.setPodCount(newZone.getPodCount());
                                                                existingZone.setCpu(newZone.getCpu());
                                                                existingZone.setMemory(newZone.getMemory());
                                                                existingZone.setCustomFields(newZone.getCustomFields());
                                                                // removed setOtherField and getOtherFields
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                // Update service-level fields except serviceName
                                service.setApplicationDomain(updatedService.getApplicationDomain());
                                service.setHostingPlatform(updatedService.getHostingPlatform());
                                service.setCustomFields(updatedService.getCustomFields());
                                // removed setOtherField and getOtherFields
                            }
                        }
                    }
                }
            }
        }
        // Save the updated inventory
        if (!inventories.isEmpty()) {
            return environmentMatrixRepository.save(inventories.get(0));
        }
        return null;
    }

    public Object deleteInventoryByAimId(String aimId) {
        logger.info("Deleting inventory by aimId: {}", aimId);
        Optional<EnvironmentMatrix> inventoryOpt = environmentMatrixRepository.findByAimId(aimId);
        if (inventoryOpt.isPresent()) {
            environmentMatrixRepository.deleteByAimId(aimId);
            String successMsg = String.format("Inventory deleted for aimId: %s", aimId);
            logger.info(successMsg);
            return successMsg;
        } else {
            String errorMsg = "This AIMID doesnot exist";
            logger.warn(errorMsg);
            return errorMsg;
        }
    }

    public EnvironmentMatrix getInventoryByAimId(String aimId) {
        logger.info("Fetching inventory by aimId: {}", aimId);
        Optional<EnvironmentMatrix> inventory = environmentMatrixRepository.findByAimId(aimId);
        return inventory.orElse(null);
    }

    public Object addEnvironmentToService(String aimId, String projectName, String serviceName, List<EnvironmentMatrix.Environment> newEnvironments) {
        logger.info("Adding environments to service: aimId={}, projectName={}, serviceName={}, environments={}", aimId, projectName, serviceName, newEnvironments);
        if (newEnvironments == null || newEnvironments.isEmpty()) {
            logger.warn("No environments provided for service addition");
            return "ERROR:INVALID_BODY";
        }
        EnvironmentMatrix inventory = getInventoryByAimId(aimId);
        if (inventory == null) {
            logger.warn("Inventory not found for aimId: {}", aimId);
            return "ERROR:INVENTORY_NOT_FOUND";
        }
        if (inventory.getProjects() == null) {
            logger.warn("Project not found in inventory for aimId: {}", aimId);
            return "ERROR:PROJECT_NOT_FOUND";
        }
        EnvironmentMatrix.Project foundProject = null;
        for (EnvironmentMatrix.Project project : inventory.getProjects()) {
            if (project.getProject().equals(projectName)) {
                foundProject = project;
                break;
            }
        }
        if (foundProject == null) {
            logger.warn("Project '{}' not found in inventory for aimId: {}", projectName, aimId);
            return "ERROR:PROJECT_NOT_FOUND";
        }
        if (foundProject.getServices() == null) {
            logger.warn("Service not found in project '{}' for aimId: {}", projectName, aimId);
            return "ERROR:SERVICE_NOT_FOUND";
        }
        EnvironmentMatrix.Service foundService = null;
        for (EnvironmentMatrix.Service service : foundProject.getServices()) {
            if (service.getServiceName().equals(serviceName)) {
                foundService = service;
                break;
            }
        }
        if (foundService == null) {
            logger.warn("Service '{}' not found in project '{}' for aimId: {}", serviceName, projectName, aimId);
            return "ERROR:SERVICE_NOT_FOUND";
        }
        if (foundService.getEnvironments() == null) {
            foundService.setEnvironments(new java.util.ArrayList<>());
        }
        boolean duplicateUpdated = false;
        for (EnvironmentMatrix.Environment newEnv : newEnvironments) {
            boolean found = false;
            for (EnvironmentMatrix.Environment existingEnv : foundService.getEnvironments()) {
                if (existingEnv.getEnvironmentName().equals(newEnv.getEnvironmentName())) {
                    existingEnv.setCustomFields(newEnv.getCustomFields());
                    existingEnv.setZones(newEnv.getZones());
                    duplicateUpdated = true;
                    found = true;
                    logger.info("Updated duplicate environment: {} in service: {}", newEnv.getEnvironmentName(), serviceName);
                    break;
                }
            }
            if (!found) {
                foundService.getEnvironments().add(newEnv);
                logger.info("Added new environment: {} to service: {}", newEnv.getEnvironmentName(), serviceName);
            }
        }
        updateInventoryByAimId(aimId, inventory);
        if (duplicateUpdated) {
            logger.info("Duplicate environment updated for service: {}", serviceName);
            return "SUCCESS:DUPLICATE_UPDATED";
        } else {
            logger.info("Environments added to service: {}", serviceName);
            return inventory;
        }
    }

    public Object addZoneToEnvironment(String aimId, String projectName, String serviceName, String environmentName, List<EnvironmentMatrix.Zone> newZones) {
        logger.info("Adding zones to environment: aimId={}, projectName={}, serviceName={}, environmentName={}, zones={}", aimId, projectName, serviceName, environmentName, newZones);
        if (newZones == null || newZones.isEmpty()) {
            logger.warn("No zones provided for environment addition");
            return "ERROR:INVALID_BODY";
        }
        EnvironmentMatrix inventory = getInventoryByAimId(aimId);
        if (inventory == null) {
            logger.warn("Inventory not found for aimId: {}", aimId);
            return "ERROR:INVENTORY_NOT_FOUND";
        }
        if (inventory.getProjects() == null) {
            logger.warn("Project not found in inventory for aimId: {}", aimId);
            return "ERROR:PROJECT_NOT_FOUND";
        }
        EnvironmentMatrix.Project foundProject = null;
        for (EnvironmentMatrix.Project project : inventory.getProjects()) {
            if (project.getProject().equals(projectName)) {
                foundProject = project;
                break;
            }
        }
        if (foundProject == null) {
            logger.warn("Project '{}' not found in inventory for aimId: {}", projectName, aimId);
            return "ERROR:PROJECT_NOT_FOUND";
        }
        if (foundProject.getServices() == null) {
            logger.warn("Service not found in project '{}' for aimId: {}", projectName, aimId);
            return "ERROR:SERVICE_NOT_FOUND";
        }
        EnvironmentMatrix.Service foundService = null;
        for (EnvironmentMatrix.Service service : foundProject.getServices()) {
            if (service.getServiceName().equals(serviceName)) {
                foundService = service;
                break;
            }
        }
        if (foundService == null) {
            logger.warn("Service '{}' not found in project '{}' for aimId: {}", serviceName, projectName, aimId);
            return "ERROR:SERVICE_NOT_FOUND";
        }
        if (foundService.getEnvironments() == null) {
            logger.warn("Environment not found in service '{}' for aimId: {}", serviceName, aimId);
            return "ERROR:ENVIRONMENT_NOT_FOUND";
        }
        EnvironmentMatrix.Environment foundEnv = null;
        for (EnvironmentMatrix.Environment env : foundService.getEnvironments()) {
            if (env.getEnvironmentName().equals(environmentName)) {
                foundEnv = env;
                break;
            }
        }
        if (foundEnv == null) {
            logger.warn("Environment '{}' not found in service '{}' for aimId: {}", environmentName, serviceName, aimId);
            return "ERROR:ENVIRONMENT_NOT_FOUND";
        }
        if (foundEnv.getZones() == null) {
            foundEnv.setZones(new java.util.ArrayList<>());
        }
        boolean duplicateUpdated = false;
        for (EnvironmentMatrix.Zone newZone : newZones) {
            boolean found = false;
            for (EnvironmentMatrix.Zone existingZone : foundEnv.getZones()) {
                if (existingZone.getZoneName().equals(newZone.getZoneName())) {
                    existingZone.setCustomFields(newZone.getCustomFields());
                    duplicateUpdated = true;
                    found = true;
                    logger.info("Updated duplicate zone: {} in environment: {}", newZone.getZoneName(), environmentName);
                    break;
                }
            }
            if (!found) {
                foundEnv.getZones().add(newZone);
                logger.info("Added new zone: {} to environment: {}", newZone.getZoneName(), environmentName);
            }
        }
        updateInventoryByAimId(aimId, inventory);
        if (duplicateUpdated) {
            logger.info("Duplicate zone updated in environment: {}", environmentName);
            return "SUCCESS:DUPLICATE_UPDATED";
        } else {
            logger.info("Zones added to environment: {}", environmentName);
            return inventory;
        }
    }

//    public List<Inventory.Service> getServicesByProject(String aimId, String projectName) {
//        logger.info("Fetching services by project: aimId={}, projectName={}", aimId, projectName);
//        Inventory inventory = getInventoryByAimId(aimId);
//        if (inventory != null && inventory.getProjects() != null) {
//            for (Inventory.Project project : inventory.getProjects()) {
//                if (project.getProject().equals(projectName) && project.getServices() != null) {
//                    logger.info("Services found for project: {}", projectName);
//                    return project.getServices();
//                }
//            }
//        }
//        logger.warn("No services found for project: {}", projectName);
//        return new java.util.ArrayList<>();
//    }


    public List<EnvironmentMatrix.Service> getServicesByProject(String aimId, String projectName) {
        logger.info("Fetching services by project: aimId={}, projectName={}", aimId, projectName);
        try {
            EnvironmentMatrix inventory = getInventoryByAimId(aimId);
            if (inventory != null && inventory.getProjects() != null) {
                for (EnvironmentMatrix.Project project : inventory.getProjects()) {
                    if (project.getProject().equals(projectName) && project.getServices() != null) {
                        logger.info("Services found for project: {}", projectName);
                        return project.getServices();
                    }
                }
            }
            logger.warn("No services found for project: {}", projectName);
            return new java.util.ArrayList<>();
        } catch (Exception e) {
            logger.error("Exception occurred while fetching services by project: {}", e.getMessage(), e);
            return new java.util.ArrayList<>();
        }
    }



//    public List<Inventory.Environment> getEnvironmentsByService(String aimId, String projectName, String serviceName) {
//        logger.info("Fetching environments by service: aimId={}, projectName={}, serviceName={}", aimId, projectName, serviceName);
//        Inventory inventory = getInventoryByAimId(aimId);
//        if (inventory != null && inventory.getProjects() != null) {
//            for (Inventory.Project project : inventory.getProjects()) {
//                if (project.getProject().equals(projectName) && project.getServices() != null) {
//                    for (Inventory.Service service : project.getServices()) {
//                        if (service.getServiceName().equals(serviceName) && service.getEnvironments() != null) {
//                            logger.info("Environments found for service: {}", serviceName);
//                            return service.getEnvironments();
//                        }
//                    }
//                }
//            }
//        }
//        logger.warn("No environments found for service: {}", serviceName);
//        return new java.util.ArrayList<>();
//    }

    public List<EnvironmentMatrix.Environment> getEnvironmentsByService(String aimId, String projectName, String serviceName) {
        logger.info("Fetching environments by service: aimId={}, projectName={}, serviceName={}", aimId, projectName, serviceName);
        try {
            EnvironmentMatrix inventory = getInventoryByAimId(aimId);
            if (inventory != null && inventory.getProjects() != null) {
                for (EnvironmentMatrix.Project project : inventory.getProjects()) {
                    if (project.getProject().equals(projectName) && project.getServices() != null) {
                        for (EnvironmentMatrix.Service service : project.getServices()) {
                            if (service.getServiceName().equals(serviceName) && service.getEnvironments() != null) {
                                logger.info("Environments found for service: {}", serviceName);
                                return service.getEnvironments();
                            }
                        }
                    }
                }
            }
            logger.warn("No environments found for service: {}", serviceName);
            return new java.util.ArrayList<>();
        } catch (Exception e) {
            logger.error("Exception occurred while fetching environments by service: {}", e.getMessage(), e);
            return new java.util.ArrayList<>();
        }
    }

    public EnvironmentMatrix updateEnvironment(String aimId, String projectName, String serviceName, String environmentName, EnvironmentMatrix.Environment updatedEnvironment) {
        logger.info("Updating environment: aimId={}, projectName={}, serviceName={}, environmentName={}", aimId, projectName, serviceName, environmentName);
        EnvironmentMatrix inventory = getInventoryByAimId(aimId);
        if (inventory == null) {
            logger.warn("Inventory not found for aimId: {}", aimId);
            return null;
        }
        if (inventory.getProjects() != null) {
            for (EnvironmentMatrix.Project project : inventory.getProjects()) {
                if (project.getProject().equals(projectName) && project.getServices() != null) {
                    for (EnvironmentMatrix.Service service : project.getServices()) {
                        if (service.getServiceName().equals(serviceName) && service.getEnvironments() != null) {
                            for (int i = 0; i < service.getEnvironments().size(); i++) {
                                EnvironmentMatrix.Environment env = service.getEnvironments().get(i);
                                if (env.getEnvironmentName().equals(environmentName)) {
                                    service.getEnvironments().set(i, updatedEnvironment);
                                    logger.info("Environment updated: {}", updatedEnvironment);
                                    return updateInventoryByAimId(aimId, inventory);
                                }
                            }
                        }
                    }
                }
            }
        }
        logger.warn("Environment not found for update: aimId={}, projectName={}, serviceName={}, environmentName={}", aimId, projectName, serviceName, environmentName);
        return null;
    }

//    public Inventory updateZone(String aimId, String projectName, String serviceName, String environmentName, String zoneName, Inventory.Zone updatedZone) {
//        logger.info("Updating zone: aimId={}, projectName={}, serviceName={}, environmentName={}, zoneName={}", aimId, projectName, serviceName, environmentName, zoneName);
//        try {
//            Inventory inventory = getInventoryByAimId(aimId);
//            if (inventory == null) {
//                logger.warn("Inventory not found for aimId: {}", aimId);
//                return null;
//            }
//            if (inventory.getProjects() != null) {
//                for (Inventory.Project project : inventory.getProjects()) {
//                    if (project.getProject().equals(projectName) && project.getServices() != null) {
//                        for (Inventory.Service service : project.getServices()) {
//                            if (service.getServiceName().equals(serviceName) && service.getEnvironments() != null) {
//                                for (Inventory.Environment env : service.getEnvironments()) {
//                                    if (env.getEnvironmentName().equals(environmentName) && env.getZones() != null) {
//                                        for (int i = 0; i < env.getZones().size(); i++) {
//                                            Inventory.Zone zone = env.getZones().get(i);
//                                            if (zone.getZoneName().equals(zoneName)) {
//                                                env.getZones().set(i, updatedZone);
//                                                logger.info("Zone updated: {}", updatedZone);
//                                                return updateInventoryByAimId(aimId, inventory);
//                                            }
//                                        }
//                                    }
//                                }
//                            }
//                        }
//                    }
//                }
//            }
//            logger.warn("Zone not found for update: aimId={}, projectName={}, serviceName={}, environmentName={}, zoneName={}", aimId, projectName, serviceName, environmentName, zoneName);
//            return null;
//        } catch (Exception e) {
//            logger.error("Exception occurred while updating zone: {}", e.getMessage(), e);
//            return null;
//        }
//    }

    public EnvironmentMatrix updateZone(String aimId, String projectName, String serviceName, String environmentName, String zoneName, EnvironmentMatrix.Zone updatedZone) {
        logger.info("Updating zone: aimId={}, projectName={}, serviceName={}, environmentName={}, zoneName={}", aimId, projectName, serviceName, environmentName, zoneName);
        try {
            EnvironmentMatrix inventory = getInventoryByAimId(aimId);
            if (inventory == null) {
                logger.warn("Inventory not found for aimId: {}", aimId);
                return null;
            }
            if (inventory.getProjects() == null) {
                logger.warn("Projects not found in inventory for aimId: {}", aimId);
                return null;
            }
            EnvironmentMatrix.Project foundProject = null;
            for (EnvironmentMatrix.Project project : inventory.getProjects()) {
                if (project.getProject().equals(projectName)) {
                    foundProject = project;
                    break;
                }
            }
            if (foundProject == null) {
                logger.warn("Project '{}' not found for aimId: {}", projectName, aimId);
                return null;
            }
            if (foundProject.getServices() == null) {
                logger.warn("Services not found in project '{}' for aimId: {}", projectName, aimId);
                return null;
            }
            EnvironmentMatrix.Service foundService = null;
            for (EnvironmentMatrix.Service service : foundProject.getServices()) {
                if (service.getServiceName().equals(serviceName)) {
                    foundService = service;
                    break;
                }
            }
            if (foundService == null) {
                logger.warn("Service '{}' not found in project '{}' for aimId: {}", serviceName, projectName, aimId);
                return null;
            }
            if (foundService.getEnvironments() == null) {
                logger.warn("Environments not found in service '{}' for aimId: {}", serviceName, aimId);
                return null;
            }
            EnvironmentMatrix.Environment foundEnv = null;
            for (EnvironmentMatrix.Environment env : foundService.getEnvironments()) {
                if (env.getEnvironmentName().equals(environmentName)) {
                    foundEnv = env;
                    break;
                }
            }
            if (foundEnv == null) {
                logger.warn("Environment '{}' not found in service '{}' for aimId: {}", environmentName, serviceName, aimId);
                return null;
            }
            if (foundEnv.getZones() == null) {
                logger.warn("Zones not found in environment '{}' for aimId: {}", environmentName, aimId);
                return null;
            }
            for (int i = 0; i < foundEnv.getZones().size(); i++) {
                EnvironmentMatrix.Zone zone = foundEnv.getZones().get(i);
                if (zone.getZoneName().equals(zoneName)) {
                    foundEnv.getZones().set(i, updatedZone);
                    logger.info("Zone updated: {}", updatedZone);
                    return updateInventoryByAimId(aimId, inventory);
                }
            }
            logger.warn("Zone '{}' not found in environment '{}' for aimId: {}", zoneName, environmentName, aimId);
            return null;
        } catch (Exception e) {
            logger.error("Exception occurred while updating zone: {}", e.getMessage(), e);
            return null;
        }
    }


    public List<EnvironmentMatrix> addCustomKeyValueAtAnyLevel(String aimId, String projectName, String serviceName, String environmentName, String zoneName, Map<String, String> customFields) {
        logger.info("Bulk updating custom key-value pairs at any level: aimId={}, projectName={}, serviceName={}, environmentName={}, zoneName={}, customFields={}", aimId, projectName, serviceName, environmentName, zoneName, customFields);
        List<EnvironmentMatrix> inventories = environmentMatrixRepository.findAllByAimId(aimId);
        List<EnvironmentMatrix> updatedInventories = new java.util.ArrayList<>();
        for (EnvironmentMatrix inventory : inventories) {
            boolean updated = false;
            // Inventory level
            if (projectName == null) {
                if (inventory.getCustomFields() == null) inventory.setCustomFields(new java.util.HashMap<>());
                inventory.getCustomFields().putAll(customFields);
                updated = true;
            } else if (inventory.getProjects() != null) {
                for (EnvironmentMatrix.Project project : inventory.getProjects()) {
                    if (project.getProject().equals(projectName)) {
                        if (serviceName == null) {
                            if (project.getCustomFields() == null) project.setCustomFields(new java.util.HashMap<>());
                            project.getCustomFields().putAll(customFields);
                            updated = true;
                        } else if (project.getServices() != null) {
                            for (EnvironmentMatrix.Service service : project.getServices()) {
                                if (service.getServiceName().equals(serviceName)) {
                                    if (environmentName == null) {
                                        if (service.getCustomFields() == null) service.setCustomFields(new java.util.HashMap<>());
                                        service.getCustomFields().putAll(customFields);
                                        updated = true;
                                    } else if (service.getEnvironments() != null) {
                                        for (EnvironmentMatrix.Environment env : service.getEnvironments()) {
                                            if (env.getEnvironmentName().equals(environmentName)) {
                                                if (zoneName == null) {
                                                    if (env.getCustomFields() == null) env.setCustomFields(new java.util.HashMap<>());
                                                    env.getCustomFields().putAll(customFields);
                                                    updated = true;
                                                } else if (env.getZones() != null) {
                                                    for (EnvironmentMatrix.Zone zone : env.getZones()) {
                                                        if (zone.getZoneName().equals(zoneName)) {
                                                            if (zone.getCustomFields() == null) zone.setCustomFields(new java.util.HashMap<>());
                                                            zone.getCustomFields().putAll(customFields);
                                                            updated = true;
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
            if (updated) {
                environmentMatrixRepository.save(inventory);
                updatedInventories.add(inventory);
            }
        }
        logger.info("Bulk update completed. Updated {} inventories.", updatedInventories.size());
        return updatedInventories;
    }


    public long getInventoryCount() {
        return environmentMatrixRepository.count();
    }

    public long getProjectCount() {
        List<EnvironmentMatrix> inventories = environmentMatrixRepository.findAll();
        return inventories.stream()
                .filter(inv -> inv.getProjects() != null)
                .mapToLong(inv -> inv.getProjects().size())
                .sum();
    }

    public long getServiceCount() {
        List<EnvironmentMatrix> inventories = environmentMatrixRepository.findAll();
        return inventories.stream()
                .filter(inv -> inv.getProjects() != null)
                .flatMap(inv -> inv.getProjects().stream())
                .filter(project -> project.getServices() != null)
                .mapToLong(project -> project.getServices().size())
                .sum();
    }



}
