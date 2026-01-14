package xyz.sanfordtech.branch.github_adapter;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "gh.adapter")
public class GithubAdapterProperties {

    private String baseUrl = "https://api.github.com";
    private int poolSize;
    private int connectionTimeoutSeconds;
    private int cacheSize;
    private int cacheTtlHrs;

    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public int getPoolSize() { return poolSize; }
    public void setPoolSize(int poolSize) { this.poolSize = poolSize; }
    public int getConnectionTimeoutSeconds() { return connectionTimeoutSeconds; }
    public void setConnectionTimeoutSeconds(int seconds) { this.connectionTimeoutSeconds = seconds; }
    public int getCacheSize() { return cacheSize; }
    public void setCacheSize(int cacheSize) { this.cacheSize = cacheSize; }
    public int getCacheTtlHrs() { return cacheTtlHrs; }
    public void setCacheTtlHrs(int cacheTtlHrs) { this.cacheTtlHrs = cacheTtlHrs; }
}
