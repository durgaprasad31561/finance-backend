package com.finance.backend.service;

import com.finance.backend.dto.request.FinancialRecordRequest;
import com.finance.backend.dto.response.FinancialRecordResponse;
import com.finance.backend.entity.FinancialRecord;
import com.finance.backend.enums.TransactionType;
import com.finance.backend.exception.ResourceNotFoundException;
import com.finance.backend.repository.FinancialRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Slf4j
public class FinancialRecordService {

    private final FinancialRecordRepository recordRepository;

    // ── Get all with filters + pagination ─────────────────────────────────────
    public Page<FinancialRecordResponse> getRecords(TransactionType type,
                                                     String category,
                                                     LocalDate from,
                                                     LocalDate to,
                                                     Pageable pageable) {
        return recordRepository.findWithFilters(type, category, from, to, pageable)
                .map(this::toResponse);
    }

    // ── Get by id ─────────────────────────────────────────────────────────────
    public FinancialRecordResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    // ── Create ────────────────────────────────────────────────────────────────
    @Transactional
    public FinancialRecordResponse create(FinancialRecordRequest request) {
        FinancialRecord record = FinancialRecord.builder()
                .amount(request.getAmount())
                .type(request.getType())
                .category(request.getCategory().trim())
                .date(request.getDate())
                .description(request.getDescription())
                .build();

        FinancialRecord saved = recordRepository.save(record);
        log.info("Created financial record id={} type={} amount={}", saved.getId(), saved.getType(), saved.getAmount());
        return toResponse(saved);
    }

    // ── Update ────────────────────────────────────────────────────────────────
    @Transactional
    public FinancialRecordResponse update(Long id, FinancialRecordRequest request) {
        FinancialRecord record = findOrThrow(id);

        record.setAmount(request.getAmount());
        record.setType(request.getType());
        record.setCategory(request.getCategory().trim());
        record.setDate(request.getDate());
        record.setDescription(request.getDescription());

        return toResponse(recordRepository.save(record));
    }

    // ── Delete ────────────────────────────────────────────────────────────────
    @Transactional
    public void delete(Long id) {
        FinancialRecord record = findOrThrow(id);
        recordRepository.delete(record);
        log.info("Deleted financial record id={}", id);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private FinancialRecord findOrThrow(Long id) {
        return recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Financial record not found with id: " + id));
    }

    public FinancialRecordResponse toResponse(FinancialRecord r) {
        return FinancialRecordResponse.builder()
                .id(r.getId())
                .amount(r.getAmount())
                .type(r.getType())
                .category(r.getCategory())
                .date(r.getDate())
                .description(r.getDescription())
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }
}
