package com.hirelens.search.embedding;

import com.hirelens.jobs.entity.Job;
import com.hirelens.search.embedding.model.JobProfileText;
import com.hirelens.search.util.SourceHashUtil;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class JobProfileTextBuilder {

    public JobProfileText build(Job job) {
        StringBuilder builder = new StringBuilder();
        appendSection(builder, "Title", job.getTitle());
        appendSection(builder, "Company", job.getCompanyName());
        appendSection(builder, "Location", job.getLocation());
        appendSection(builder, "Description", job.getDescription());
        appendSection(
                builder,
                "Skills",
                job.getSkills() == null ? null : String.join(", ", job.getSkills()));
        appendSection(
                builder,
                "Employment Type",
                job.getEmploymentType() != null ? job.getEmploymentType().name() : null);
        appendSection(
                builder,
                "Remote Status",
                job.getRemoteStatus() != null ? job.getRemoteStatus().name() : null);

        String fullText = builder.toString().trim();
        return new JobProfileText(
                job.getId(),
                fullText,
                SourceHashUtil.sha256(fullText),
                job.getTitle(),
                job.getSkills() == null ? List.of() : List.copyOf(job.getSkills()));
    }

    private void appendSection(StringBuilder builder, String label, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        builder.append(label).append(":\n").append(value.trim()).append("\n\n");
    }
}
