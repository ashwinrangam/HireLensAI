package com.hirelens.integration.ats.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hirelens.common.exception.BusinessException;
import com.hirelens.common.exception.NotFoundException;
import com.hirelens.employer.entity.Employer;
import com.hirelens.employer.service.EmployerContextService;
import com.hirelens.integration.ats.AtsConnectionStatus;
import com.hirelens.integration.ats.adapter.AtsAdapter;
import com.hirelens.integration.ats.adapter.AtsAdapterFactory;
import com.hirelens.integration.ats.credentials.CredentialEncryptionService;
import com.hirelens.integration.ats.dto.AtsConnectionResponse;
import com.hirelens.integration.ats.dto.ConnectAtsRequest;
import com.hirelens.integration.ats.entity.AtsConnectionEntity;
import com.hirelens.integration.ats.exception.AtsIntegrationException;
import com.hirelens.integration.ats.metrics.AtsIntegrationMetrics;
import com.hirelens.integration.ats.model.AtsCredentials;
import com.hirelens.integration.ats.repository.AtsConnectionRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AtsConnectionService {

    private static final Logger log = LoggerFactory.getLogger(AtsConnectionService.class);

    private final EmployerContextService employerContextService;
    private final AtsConnectionRepository connectionRepository;
    private final AtsAdapterFactory adapterFactory;
    private final CredentialEncryptionService encryptionService;
    private final AtsSyncJobService syncJobService;
    private final AtsIntegrationMetrics metrics;
    private final ObjectMapper objectMapper;

    public AtsConnectionService(
            EmployerContextService employerContextService,
            AtsConnectionRepository connectionRepository,
            AtsAdapterFactory adapterFactory,
            CredentialEncryptionService encryptionService,
            AtsSyncJobService syncJobService,
            AtsIntegrationMetrics metrics,
            ObjectMapper objectMapper) {
        this.employerContextService = employerContextService;
        this.connectionRepository = connectionRepository;
        this.adapterFactory = adapterFactory;
        this.encryptionService = encryptionService;
        this.syncJobService = syncJobService;
        this.metrics = metrics;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public AtsConnectionResponse connect(ConnectAtsRequest request) {
        Employer employer = employerContextService.requireActiveEmployerProfile();
        connectionRepository
                .findByEmployerIdAndProviderAndStatus(
                        employer.getId(), request.provider(), AtsConnectionStatus.CONNECTED)
                .ifPresent(
                        existing -> {
                            throw new BusinessException(
                                    "ATS provider already connected: " + request.provider());
                        });

        AtsCredentials credentials = new AtsCredentials(request.credentials());
        AtsAdapter adapter = adapterFactory.requireAdapter(request.provider());
        adapter.validateCredentials(credentials);

        AtsConnectionEntity entity = new AtsConnectionEntity();
        entity.setEmployerId(employer.getId());
        entity.setCompanyId(employer.getCompany().getId());
        entity.setProvider(request.provider());
        entity.setDisplayName(
                request.displayName() != null ? request.displayName() : request.provider().name());
        entity.setStatus(AtsConnectionStatus.CONNECTED);
        entity.setEncryptedCredentials(encryptCredentials(credentials));
        entity.setCredentialKeyId(encryptionService.credentialKeyId());
        entity.setErrorReason(null);

        AtsConnectionEntity saved = connectionRepository.save(entity);
        metrics.recordConnection("connect", saved.getProvider());
        log.info(
                "ATS connection created id={} provider={} employerId={}",
                saved.getId(),
                saved.getProvider(),
                saved.getEmployerId());

        syncJobService.queueInitialSync(saved);

        return AtsConnectionResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<AtsConnectionResponse> listConnections() {
        Employer employer = employerContextService.requireActiveEmployerProfile();
        return connectionRepository.findByEmployerIdOrderByCreatedAtDesc(employer.getId()).stream()
                .map(AtsConnectionResponse::from)
                .toList();
    }

    @Transactional
    public void disconnect(Long connectionId) {
        AtsConnectionEntity connection = requireOwnedConnection(connectionId);
        connection.setStatus(AtsConnectionStatus.DISCONNECTED);
        connection.setErrorReason(null);
        connectionRepository.save(connection);
        metrics.recordConnection("disconnect", connection.getProvider());
        log.info(
                "ATS connection disconnected id={} provider={} employerId={}",
                connection.getId(),
                connection.getProvider(),
                connection.getEmployerId());
    }

    @Transactional(readOnly = true)
    public AtsConnectionEntity requireOwnedConnection(Long connectionId) {
        Employer employer = employerContextService.requireActiveEmployerProfile();
        return connectionRepository
                .findByIdAndEmployerId(connectionId, employer.getId())
                .orElseThrow(() -> new NotFoundException("ATS connection not found"));
    }

    AtsCredentials decryptCredentials(AtsConnectionEntity entity) {
        try {
            String json = encryptionService.decrypt(entity.getEncryptedCredentials());
            @SuppressWarnings("unchecked")
            java.util.Map<String, String> values = objectMapper.readValue(json, java.util.Map.class);
            return new AtsCredentials(values);
        } catch (JsonProcessingException ex) {
            throw new AtsIntegrationException("Stored ATS credentials are invalid", ex);
        }
    }

    private String encryptCredentials(AtsCredentials credentials) {
        try {
            return encryptionService.encrypt(objectMapper.writeValueAsString(credentials.values()));
        } catch (JsonProcessingException ex) {
            throw new AtsIntegrationException("Failed to serialize ATS credentials", ex);
        }
    }
}
