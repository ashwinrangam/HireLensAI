package com.hirelens.integration.ats.credentials;

import static org.assertj.core.api.Assertions.assertThat;

import com.hirelens.integration.config.IntegrationProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CredentialEncryptionServiceTest {

    private CredentialEncryptionService encryptionService;

    @BeforeEach
    void setUp() {
        IntegrationProperties properties = new IntegrationProperties();
        properties.setEncryptionKey("test-integration-encryption-key-32bytes!!");
        properties.setCredentialKeyId("test");
        encryptionService = new CredentialEncryptionService(properties);
    }

    @Test
    void encryptDecryptRoundTripPreservesPlaintext() {
        String plaintext = "{\"apiKey\":\"secret-value\"}";

        String encrypted = encryptionService.encrypt(plaintext);
        String decrypted = encryptionService.decrypt(encrypted);

        assertThat(encrypted).isNotEqualTo(plaintext);
        assertThat(decrypted).isEqualTo(plaintext);
    }

    @Test
    void credentialKeyIdComesFromConfiguration() {
        assertThat(encryptionService.credentialKeyId()).isEqualTo("test");
    }
}
