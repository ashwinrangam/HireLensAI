package com.hirelens.integration.ats.adapter;

import com.hirelens.integration.ats.AtsProvider;
import com.hirelens.integration.ats.exception.AtsIntegrationException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class AtsAdapterFactory {

    private final Map<AtsProvider, AtsAdapter> adapters;

    public AtsAdapterFactory(List<AtsAdapter> adapterList) {
        this.adapters =
                adapterList.stream()
                        .collect(Collectors.toUnmodifiableMap(AtsAdapter::provider, Function.identity()));
    }

    public AtsAdapter requireAdapter(AtsProvider provider) {
        AtsAdapter adapter = adapters.get(provider);
        if (adapter == null) {
            throw new AtsIntegrationException("ATS provider not supported: " + provider);
        }
        return adapter;
    }

    public boolean isSupported(AtsProvider provider) {
        return adapters.containsKey(provider);
    }
}
