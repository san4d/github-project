package xyz.sanfordtech.branch.common_errors;

public class RateLimitReachedException extends RuntimeException {
    private final String resourceType;
    
    public RateLimitReachedException(String resourceType) {
        super(resourceType + " limit reached");
        this.resourceType = resourceType;
    }
      
    public String getResourceType() {
        return resourceType;
    }

}
