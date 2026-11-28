package com.health.external.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.health.model.entity.ClaimAttachment;

@Repository
public interface ClaimAttachmentRepository extends JpaRepository<ClaimAttachment, String> {

    Optional<ClaimAttachment> findByTraceId(String traceId);

    Optional<ClaimAttachment> findByClaimAttachmentId(String claimAttachmentId);

    List<ClaimAttachment> findByClaimId(String claimId);
}
