package xyz.sanfordtech.branch.github_adapter;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.web.client.RestClient;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import com.github.benmanes.caffeine.cache.Caffeine;

@Configuration
@EnableCaching
public class GithubAdapterConfig {

    private final GithubAdapterProperties props;
    
    public GithubAdapterConfig(GithubAdapterProperties props) {
        this.props = props;
    }

    @Bean("githubRestClient")
    public RestClient githubRestClient() {
        var connectionManager = new PoolingHttpClientConnectionManager();
        connectionManager.setMaxTotal(props.getPoolSize());
        
        var httpClient = HttpClients.custom()
            .setConnectionManager(connectionManager)
            .disableAutomaticRetries()
            .build();
        
        var factory = new HttpComponentsClientHttpRequestFactory(httpClient);
        factory.setConnectionRequestTimeout(Duration.ofSeconds(props.getConnectionTimeoutSeconds()));
        factory.setReadTimeout(Duration.ofSeconds(props.getConnectionTimeoutSeconds()));

        var mapper = JsonMapper.builder()
            .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        var converter = new JacksonJsonHttpMessageConverter(mapper);

        return RestClient.builder()
            .baseUrl(props.getBaseUrl())
            .configureMessageConverters(converters -> {
                converters.addCustomConverter(converter);
            })
            .defaultHeaders(headers -> {
                headers.set("Accept", "application/vnd.github.v3+json");
                headers.set("X-GitHub-Api-Version", "2022-11-28");
                headers.set("User-Agent", "Branch-Takehome-san4d");
            })
            .requestFactory(factory)
            .build();
    }
    
    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager("gh-profiles");
        cacheManager.setCaffeine(Caffeine.newBuilder()
            .expireAfterWrite(props.getCacheTtlHrs(), TimeUnit.HOURS)
            .maximumSize(props.getPoolSize())
            .recordStats());
        return cacheManager;
    }
}