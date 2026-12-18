package uk.gov.hmcts.reform.roleassignment.health;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class CcdDataStoreHealthIndicator implements HealthIndicator, BaseHealthIndicator {

    private RestTemplate restTemplate;
    @Value("${feign.client.config.datastoreclient.url:}") String serviceUrl;

    @Autowired
    public CcdDataStoreHealthIndicator(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public Health health() {
        return checkServiceHealth(restTemplate, serviceUrl);
    }

}
