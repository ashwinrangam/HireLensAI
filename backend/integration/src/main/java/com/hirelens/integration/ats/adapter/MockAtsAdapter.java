package com.hirelens.integration.ats.adapter;

import com.hirelens.integration.ats.AtsProvider;
import com.hirelens.integration.ats.exception.InvalidAtsCredentialsException;
import com.hirelens.integration.ats.model.AtsConnectionContext;
import com.hirelens.integration.ats.model.AtsCredentials;
import com.hirelens.integration.ats.model.AtsSyncResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class MockAtsAdapter implements AtsAdapter {

    private static final Logger log = LoggerFactory.getLogger(MockAtsAdapter.class);

    @Override
    public AtsProvider provider() {
        return AtsProvider.MOCK;
    }

    @Override
    public void validateCredentials(AtsCredentials credentials) {
        String apiKey = credentials.values().get("apiKey");
        if (apiKey == null || apiKey.isBlank()) {
            throw new InvalidAtsCredentialsException("Mock ATS requires credentials.apiKey");
        }
    }

    @Override
    public AtsSyncResult syncJobs(AtsConnectionContext connection) {
        log.info("Mock ATS job sync for connection {}", connection.id());
        return AtsSyncResult.success(2);
    }

    @Override
    public AtsSyncResult syncCandidates(AtsConnectionContext connection) {
        log.info("Mock ATS candidate sync for connection {}", connection.id());
        return AtsSyncResult.success(5);
    }
}
