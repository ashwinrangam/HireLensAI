package com.hirelens.integration.ats.sync;

import com.hirelens.integration.ats.AtsProvider;
import com.hirelens.integration.ats.AtsSyncType;
import com.hirelens.integration.ats.adapter.AtsAdapter;
import com.hirelens.integration.ats.adapter.AtsAdapterFactory;
import com.hirelens.integration.ats.entity.AtsSyncJobEntity;
import com.hirelens.integration.ats.model.AtsConnectionContext;
import com.hirelens.integration.ats.model.AtsSyncResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class AtsSyncRunner {

    private static final Logger log = LoggerFactory.getLogger(AtsSyncRunner.class);

    private final AtsAdapterFactory adapterFactory;

    public AtsSyncRunner(AtsAdapterFactory adapterFactory) {
        this.adapterFactory = adapterFactory;
    }

    public AtsSyncResult run(AtsSyncJobEntity job, AtsConnectionContext connection) {
        AtsProvider provider = connection.provider();
        if (!adapterFactory.isSupported(provider)) {
            String message = "Sync not implemented for provider " + provider;
            log.info("{} (connectionId={})", message, connection.id());
            return AtsSyncResult.skipped(message);
        }

        AtsAdapter adapter = adapterFactory.requireAdapter(provider);
        return switch (job.getSyncType()) {
            case JOBS -> adapter.syncJobs(connection);
            case CANDIDATES -> adapter.syncCandidates(connection);
            case FULL -> {
                AtsSyncResult jobs = adapter.syncJobs(connection);
                AtsSyncResult candidates = adapter.syncCandidates(connection);
                yield AtsSyncResult.success(jobs.recordsProcessed() + candidates.recordsProcessed());
            }
        };
    }
}
