package com.hirelens.integration.ats.adapter;

import com.hirelens.integration.ats.AtsProvider;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class AtsProviderRegistry {

    private final List<AtsProviderInfo> providers;

    public AtsProviderRegistry(AtsAdapterFactory adapterFactory) {
        this.providers =
                List.of(
                        info(AtsProvider.MOCK, "Mock ATS", true, true, adapterFactory),
                        info(AtsProvider.GREENHOUSE, "Greenhouse", true, true, adapterFactory),
                        info(AtsProvider.LEVER, "Lever", true, true, adapterFactory),
                        info(AtsProvider.WORKDAY, "Workday", true, false, adapterFactory));
    }

    public List<AtsProviderInfo> listProviders() {
        return providers;
    }

    public boolean isSupported(AtsProvider provider) {
        return providers.stream().anyMatch(info -> info.provider() == provider && info.implemented());
    }

    private static AtsProviderInfo info(
            AtsProvider provider,
            String displayName,
            boolean supportsJobSync,
            boolean supportsCandidateSync,
            AtsAdapterFactory adapterFactory) {
        return new AtsProviderInfo(
                provider,
                displayName,
                supportsJobSync,
                supportsCandidateSync,
                adapterFactory.isSupported(provider));
    }

    public record AtsProviderInfo(
            AtsProvider provider,
            String displayName,
            boolean supportsJobSync,
            boolean supportsCandidateSync,
            boolean implemented) {}
}
