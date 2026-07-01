package com.hirelens.integration.ats.adapter;

import com.hirelens.integration.ats.AtsProvider;
import com.hirelens.integration.ats.model.AtsConnectionContext;
import com.hirelens.integration.ats.model.AtsCredentials;
import com.hirelens.integration.ats.model.AtsSyncResult;

public interface AtsAdapter {

    AtsProvider provider();

    void validateCredentials(AtsCredentials credentials);

    AtsSyncResult syncJobs(AtsConnectionContext connection);

    AtsSyncResult syncCandidates(AtsConnectionContext connection);
}
