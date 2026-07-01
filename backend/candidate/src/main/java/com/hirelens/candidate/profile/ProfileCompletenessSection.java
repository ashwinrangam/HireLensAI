package com.hirelens.candidate.profile;

public enum ProfileCompletenessSection {
    PROFILE_BASICS("Profile basics", 15),
    RESUME_UPLOADED("Resume uploaded", 20),
    SKILLS("Skills added", 15),
    EXPERIENCE("Experience added", 15),
    EDUCATION("Education added", 10),
    PROJECTS("Projects added", 10),
    AI_ENRICHMENT_REVIEWED("AI enrichment reviewed", 15);

    private final String label;
    private final int weight;

    ProfileCompletenessSection(String label, int weight) {
        this.label = label;
        this.weight = weight;
    }

    public String label() {
        return label;
    }

    public int weight() {
        return weight;
    }
}
