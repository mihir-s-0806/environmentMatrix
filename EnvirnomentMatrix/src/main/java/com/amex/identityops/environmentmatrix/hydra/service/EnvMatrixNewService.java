package com.amex.identityops.environmentmatrix.hydra.service;

import com.amex.identityops.exception.ConflictException;

import com.amex.identityops.exception.ValidationException;

import com.amex.identityops.environmentmatrix.hydra.model.EnvironmentMatrix;

import com.amex.identityops.environmentmatrix.hydra.repository.EnvironmentMatrixRepository;

import org.slf4j.Logger;

import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;


import java.util.EnumSet;

import java.util.Optional;


@Service

public class EnvMatrixNewService {


    private static final Logger logger = LoggerFactory.getLogger(EnvMatrixNewService.class);


    @Autowired

    private EnvironmentMatrixRepository environmentMatrixRepository;


    /**
     * Creates a new EnvironmentMatrix inventory after validation.
     * <p>
     * Throws exceptions for conflicts or validation errors.
     *
     * @param inventory The inventory to create.
     * @return The saved EnvironmentMatrix entity.
     * @throws ConflictException   If the AIM ID already exists.
     * @throws ValidationException If required fields or enums are invalid.
     */

    public EnvironmentMatrix createInventory(EnvironmentMatrix inventory) {

        logger.info("Creating inventory: {}", inventory);


        // Check for existing AIM ID

        Optional<EnvironmentMatrix> existingInventoryOpt = environmentMatrixRepository.findByAimId(inventory.getAimId());

        if (existingInventoryOpt.isPresent()) {

            String msg = "This AIMID already exists";

            logger.warn(msg);

            throw new ConflictException(msg);

        }


        // Validate the inventory

        validateInventory(inventory);


        // Save and return

        EnvironmentMatrix savedInventory = environmentMatrixRepository.save(inventory);

        String successMsg = String.format("Resource created with aimid = %s", savedInventory.getAimId());

        logger.info(successMsg);

        return savedInventory;

    }


    /**
     * Validates the inventory for required fields and valid enum values.
     *
     * @param inventory The inventory to validate.
     * @throws ValidationException If validation fails.
     */

    private void validateInventory(EnvironmentMatrix inventory) {

        if (inventory.getProjects() != null) {

            inventory.getProjects().forEach(project -> {

                if (project.getServices() != null) {

                    project.getServices().forEach(service -> {

                        validateService(service);

                        if (service.getEnvironments() != null) {

                            service.getEnvironments().forEach(environment -> validateEnvironment(environment, service.getServiceName()));

                        }

                    });

                }

            });

        }

    }


    /**
     * Validates a service for required fields and enum values.
     *
     * @param service The service to validate.
     * @throws ValidationException If validation fails.
     */

    private void validateService(EnvironmentMatrix.Service service) {

        // HostingPlatform

        if (service.getHostingPlatform() == null) {

            throwValidationException("HostingPlatform is required for service: " + service.getServiceName());

        }

        if (!isValidEnum(service.getHostingPlatform(), EnvironmentMatrix.Service.HostingPlatform.class)) {

            throwValidationException("Invalid HostingPlatform value for service: " + service.getServiceName());

        }


        // ServiceStatus

        if (service.getServiceStatus() == null) {

            throwValidationException("ServiceStatus is required for service: " + service.getServiceName());

        }

        if (!isValidEnum(service.getServiceStatus(), EnvironmentMatrix.Service.ServiceStatus.class)) {

            throwValidationException("Invalid ServiceStatus value for service: " + service.getServiceName());

        }


        // ApplicationDomain

        if (service.getApplicationDomain() == null) {

            throwValidationException("ApplicationDomain is required for service: " + service.getServiceName());

        }

        if (!isValidEnum(service.getApplicationDomain(), EnvironmentMatrix.Service.ApplicationDomain.class)) {

            throwValidationException("Invalid ApplicationDomain value for service: " + service.getServiceName());

        }

    }


    /**
     * Validates an environment for required fields and enum values.
     *
     * @param environment The environment to validate.
     * @param serviceName The name of the parent service (for error context).
     * @throws ValidationException If validation fails.
     */

    private void validateEnvironment(EnvironmentMatrix.Environment environment, String serviceName) {

        if (environment.getEnvironmentName() == null) {

            throwValidationException("EnvironmentName is required for environment in service: " + serviceName);

        }

        if (!isValidEnum(environment.getEnvironmentName(), EnvironmentMatrix.Environment.EnvironmentName.class)) {

            throwValidationException("Invalid EnvironmentName value for environment in service: " + serviceName);

        }

    }


    /**
     * Checks if an enum value is valid within its enum class.
     *
     * @param value     The enum value to check.
     * @param enumClass The enum class.
     * @return True if valid, false otherwise.
     */

    private <T extends Enum<T>> boolean isValidEnum(T value, Class<T> enumClass) {

        return EnumSet.allOf(enumClass).contains(value);

    }


    /**
     * Helper to throw a ValidationException with logging.
     *
     * @param message The error message.
     */

    private void throwValidationException(String message) {

        logger.warn(message);

        throw new ValidationException(message);

    }

}
