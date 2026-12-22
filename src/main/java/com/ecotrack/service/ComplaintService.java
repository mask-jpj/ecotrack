package com.ecotrack.service;

import com.ecotrack.exception.ResourceNotFoundException;
import com.ecotrack.model.entity.Complaint;
import com.ecotrack.model.entity.User;
import com.ecotrack.model.enums.ComplaintStatus;
import com.ecotrack.repository.ComplaintRepository;
import com.ecotrack.repository.ZoneRepository;
import com.ecotrack.util.Check;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ComplaintService {
    private final ComplaintRepository complaints;
    private final ZoneRepository zones;

    public ComplaintService(ComplaintRepository complaints, ZoneRepository zones) {
        this.complaints = complaints;
        this.zones = zones;
    }

    @Transactional
    public Complaint submit(User citizen, Long zoneId, String subject, String description) {
        Complaint c = new Complaint();
        c.citizen = citizen;
        c.subject = Check.text(subject, "Subject", 150);
        c.description = Check.text(description, "Description", 2000);
        if (zoneId != null) c.zone = zones.findById(zoneId).orElseThrow(() -> new ResourceNotFoundException("Zone", zoneId));
        return complaints.save(c);
    }

    @Transactional
    public void updateStatus(Long id, ComplaintStatus status, String note, User handler) {
        Complaint c = complaints.findById(id).orElseThrow(() -> new ResourceNotFoundException("Complaint", id));
        Check.that(status != null, "Status is required");
        Check.that(c.status != ComplaintStatus.RESOLVED, "Complaint is already resolved");
        c.status = status;
        c.handledBy = handler;
        c.resolutionNote = note == null || note.isBlank() ? c.resolutionNote : Check.text(note, "Note", 1000);
        if (status == ComplaintStatus.RESOLVED) {
            Check.that(c.resolutionNote != null, "A resolution note is required to resolve a complaint");
            c.resolvedAt = LocalDateTime.now();
        }
        complaints.save(c);
    }

    public List<Complaint> forCitizen(Long id) { return complaints.findByCitizenIdOrderByCreatedAtDesc(id); }
    public List<Complaint> all() { return complaints.findAllByOrderByCreatedAtDesc(); }
    public List<Complaint> unresolved() { return complaints.findByStatusNotOrderByCreatedAtAsc(ComplaintStatus.RESOLVED); }
}
