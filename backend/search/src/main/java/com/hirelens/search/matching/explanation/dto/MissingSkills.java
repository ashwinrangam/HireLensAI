package com.hirelens.search.matching.explanation.dto;

import java.util.List;

public record MissingSkills(
        List<MissingSkillItem> required,
        List<MissingSkillItem> preferred,
        List<MissingSkillItem> optional) {}
