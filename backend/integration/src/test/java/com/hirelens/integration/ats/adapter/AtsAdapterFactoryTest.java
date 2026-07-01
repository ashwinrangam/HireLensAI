package com.hirelens.integration.ats.adapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.hirelens.integration.ats.AtsProvider;
import com.hirelens.integration.ats.exception.AtsIntegrationException;
import com.hirelens.integration.ats.exception.InvalidAtsCredentialsException;
import com.hirelens.integration.ats.model.AtsCredentials;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AtsAdapterFactoryTest {

    @Test
    void resolvesMockAdapter() {
        AtsAdapterFactory factory = new AtsAdapterFactory(List.of(new MockAtsAdapter()));

        AtsAdapter adapter = factory.requireAdapter(AtsProvider.MOCK);

        assertThat(adapter.provider()).isEqualTo(AtsProvider.MOCK);
        adapter.validateCredentials(new AtsCredentials(Map.of("apiKey", "mock-key")));
    }

    @Test
    void rejectsUnsupportedProvider() {
        AtsAdapterFactory factory = new AtsAdapterFactory(List.of(new MockAtsAdapter()));

        assertThatThrownBy(() -> factory.requireAdapter(AtsProvider.GREENHOUSE))
                .isInstanceOf(AtsIntegrationException.class);
    }

    @Test
    void mockAdapterRequiresApiKey() {
        MockAtsAdapter adapter = new MockAtsAdapter();

        assertThatThrownBy(() -> adapter.validateCredentials(new AtsCredentials(Map.of())))
                .isInstanceOf(InvalidAtsCredentialsException.class);
    }
}
