package com.hirelens.jobs.repository;

import com.hirelens.jobs.entity.ApplicationNote;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationNoteRepository extends JpaRepository<ApplicationNote, Long> {

    List<ApplicationNote> findByApplication_IdAndEmployerIdOrderByCreatedAtDesc(
            Long applicationId, Long employerId);
}
