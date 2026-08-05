package org.example.iam_charity_backend.accounting.mapper;

import org.example.iam_charity_backend.accounting.dto.response.ManualJournalLineResponse;
import org.example.iam_charity_backend.accounting.dto.response.ManualJournalResponse;
import org.example.iam_charity_backend.accounting.entity.JournalEntry;
import org.example.iam_charity_backend.accounting.entity.JournalEntryLine;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Component
public class ManualJournalMapper {
    public ManualJournalResponse toResponse(JournalEntry entry) {
        ManualJournalResponse response = new ManualJournalResponse();
        response.setId(entry.getId());
        response.setJournalDate(entry.getJournalDate());
        response.setReference(entry.getReference());
        response.setDescription(entry.getDescription());
        response.setCreatedAt(entry.getCreatedAt());
        if (entry.getCreatedBy() != null) {
            response.setCreatedById(entry.getCreatedBy().getId());
            response.setCreatedByName(entry.getCreatedBy().getName());
        }
        response.setTotalDebit(sumDebit(entry.getLines()));
        response.setTotalCredit(sumCredit(entry.getLines()));
        response.setLines(entry.getLines().stream()
                .sorted(Comparator.comparing(JournalEntryLine::getId, Comparator.nullsLast(Long::compareTo)))
                .map(this::toLineResponse)
                .toList());
        return response;
    }

    public ManualJournalLineResponse toLineResponse(JournalEntryLine line) {
        ManualJournalLineResponse response = new ManualJournalLineResponse();
        response.setId(line.getId());
        if (line.getAccount() != null) {
            response.setAccountId(line.getAccount().getId());
            response.setAccountCode(line.getAccount().getCode());
            response.setAccountName(line.getAccount().getName());
        }
        response.setDebitAmount(defaultZero(line.getDebitAmount()));
        response.setCreditAmount(defaultZero(line.getCreditAmount()));
        response.setDescription(line.getDescription());
        return response;
    }

    private BigDecimal sumDebit(List<JournalEntryLine> lines) {
        return lines.stream()
                .map(line -> defaultZero(line.getDebitAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumCredit(List<JournalEntryLine> lines) {
        return lines.stream()
                .map(line -> defaultZero(line.getCreditAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
