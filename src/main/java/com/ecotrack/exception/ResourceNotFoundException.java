package com.ecotrack.exception;

public class ResourceNotFoundException extends BusinessException {
    public ResourceNotFoundException(String what, Object id) { super(what + " not found: " + id); }
}
