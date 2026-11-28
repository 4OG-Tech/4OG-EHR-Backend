package com.health.common.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.health.common.repository.AuditIdSequenceRepository;
import com.health.model.entity.AuditIdSequence;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuditSequenceService {

    
    private final AuditIdSequenceRepository auditIdSequenceRepository;

    // Separate transaction/session: callers swallow audit failures, and a failed IDENTITY insert
    // left in the caller's session breaks its next flush ("null id in AuditIdSequence entry").
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Long getNextAuditId() {
        AuditIdSequence newSeq = new AuditIdSequence();
        auditIdSequenceRepository.save(newSeq);
        return newSeq.getAuditId();  // Now using AUDIT_ID column
    }
}
