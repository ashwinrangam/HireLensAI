package com.hirelens.integration.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "hirelens.integrations")
public class IntegrationProperties {

    private String encryptionKey = "";
    private String credentialKeyId = "default";

    public String getEncryptionKey() {
        return encryptionKey;
    }

    public void setEncryptionKey(String encryptionKey) {
        this.encryptionKey = encryptionKey;
    }

    public String getCredentialKeyId() {
        return credentialKeyId;
    }

    public void setCredentialKeyId(String credentialKeyId) {
        this.credentialKeyId = credentialKeyId;
    }
}
