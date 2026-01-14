package xyz.sanfordtech.branch.common_errors;

public class ResourceNotFoundException extends RuntimeException {
    private final String resourceType;
    
    public ResourceNotFoundException(String resourceType, String message) {
        super(message);
        this.resourceType = resourceType;
    }
      
    public String getResourceType() {
        return resourceType;
    }
}
