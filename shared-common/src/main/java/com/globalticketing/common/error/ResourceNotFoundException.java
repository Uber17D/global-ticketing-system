package com.globalticketing.common.error;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends GlobalTicketingException {

    public ResourceNotFoundException(String message) {
        super(ErrorCode.RESOURCE_NOT_FOUND, HttpStatus.NOT_FOUND, message);
    }

    public static ResourceNotFoundException forId(String resourceName, Object id) {
        return new ResourceNotFoundException(resourceName + " not found for id " + id);
    }
}
