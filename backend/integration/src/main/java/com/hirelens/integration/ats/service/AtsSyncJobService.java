package com.hirelens.integration.ats.service;

import com.hirelens.integration.ats.AtsSyncJobStatus;
import com.hirelens.integration.ats.AtsSyncType;
import com.hirelens.integration.ats.entity.AtsConnectionEntity;
import com.hirelens.integration.ats.entity.AtsSyncJobEntity;
import com.hirelens.integration.ats.metrics.AtsIntegrationMetrics;
import com.hirelens.integration.ats.model.AtsConnectionContext;
import com.hirelens.integration.ats.model.AtsSyncResult;
import com.hirelens.integration.ats.repository.AtsSyncJobRepository;
import com.hirelens.integration.ats.sync.AtsSyncRunner;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AtsSyncJobService {

    private static final Logger log = LoggerFactory.getLogger(AtsSyncJobService.class);

    private final AtsSyncJobRepository syncJobRepository;
    private final AtsConnectionService connectionService;
    private final AtsSyncRunner syncRunner;
    private final AtsIntegrationMetrics metrics;

    public AtsSyncJobService(
            AtsSyncJobRepository syncJobRepository,
            @Lazy AtsConnectionService connectionService,
            AtsSyncRunner syncRunner,
            AtsIntegrationMetrics metrics) {
        this.syncJobRepository = syncJobRepository;
        this.connectionService = connectionService;
        this.syncRunner = syncRunner;
        this.metrics = metrics;
    }

    @Transactional
    public void queueInitialSync(AtsConnectionEntity connection) {
        queueSync(connection, AtsSyncType.FULL);
    }

    @Transactional
    public AtsSyncJobEntity queueSync(AtsConnectionEntity connection, AtsSyncType syncType) {
        AtsSyncJobEntity job = new AtsSyncJobEntity();
        job.setConnection(connection);
        job.setSyncType(syncType);
        job.setStatus(AtsSyncJobStatus.QUEUED);
        job.setRecordsProcessed(0);
        AtsSyncJobEntity saved = syncJobRepository.save(job);

        return executeSync(saved, connection);
    }

    private AtsSyncJobEntity executeSync(AtsSyncJobEntity job, AtsConnectionEntity connection) {
        job.setStatus(AtsSyncJobStatus.RUNNING);
        job.setStartedAt(Instant.now());
        syncJobRepository.save(job);

        AtsConnectionContext context =
                new AtsConnectionContext(
                        connection.getId(),
                        connection.getProvider(),
                        connection.getEmployerId(),
                        connection.getCompanyId(),
                        connectionService.decryptCredentials(connection));

        try {
            AtsSyncResult result = syncRunner.run(job, context);
            if (result.message() != null) {
                job.setStatus(AtsSyncJobStatus.FAILED);
                job.setErrorReason(result.message());
                metrics.recordSync("skipped", connection.getProvider());
            } else {
                job.setStatus(AtsSyncJobStatus.COMPLETED);
                job.setRecordsProcessed(result.recordsProcessed());
                connection.setLastSyncAt(Instant.now());
                connection.setErrorReason(null);
                metrics.recordSync("success", connection.getProvider());
            }
        } catch (RuntimeException ex) {
            log.warn(
                    "ATS sync failed connectionId={} provider={}: {}",
                    connection.getId(),
                    connection.getProvider(),
                    ex.getMessage());
            job.setStatus(AtsSyncJobStatus.FAILED);
            job.setErrorReason(ex.getMessage());
            connection.setErrorReason(ex.getMessage());
            metrics.recordSync("failure", connection.getProvider());
        }

        job.setCompletedAt(Instant.now());
        syncJobRepository.save(job);
        return job;
    }
}
