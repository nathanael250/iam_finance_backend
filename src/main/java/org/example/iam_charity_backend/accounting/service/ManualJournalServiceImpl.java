package org.example.iam_charity_backend.accounting.service;

import org.example.iam_charity_backend.accounting.dto.request.CreateManualJournalRequest;
import org.example.iam_charity_backend.accounting.dto.request.ManualJournalLineRequest;
import org.example.iam_charity_backend.accounting.dto.response.ManualJournalResponse;
import org.example.iam_charity_backend.accounting.entity.JournalEntry;
import org.example.iam_charity_backend.accounting.entity.JournalEntryLine;
import org.example.iam_charity_backend.accounting.mapper.ManualJournalMapper;
import org.example.iam_charity_backend.accounting.repository.JournalEntryRepository;
import org.example.iam_charity_backend.chart_of_accounts.entity.ChartOfAccount;
import org.example.iam_charity_backend.chart_of_accounts.repository.ChartOfAccountRepository;
import org.example.iam_charity_backend.common.exception.BadRequestException;
import org.example.iam_charity_backend.common.exception.ResourceNotFoundException;
import org.example.iam_charity_backend.common.response.PageResponse;
import org.example.iam_charity_backend.users.entity.User;
import org.example.iam_charity_backend.users.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class ManualJournalServiceImpl implements ManualJournalService {
    private final JournalEntryRepository journalEntryRepository;
    private final ChartOfAccountRepository chartOfAccountRepository;
    private final UserRepository userRepository;
    private final ManualJournalMapper manualJournalMapper;

    public ManualJournalServiceImpl(
            JournalEntryRepository journalEntryRepository,
            ChartOfAccountRepository chartOfAccountRepository,
            UserRepository userRepository,
            ManualJournalMapper manualJournalMapper
    ) {
        this.journalEntryRepository = journalEntryRepository;
        this.chartOfAccountRepository = chartOfAccountRepository;
        this.userRepository = userRepository;
        this.manualJournalMapper = manualJournalMapper;
    }

    @Override
    public ManualJournalResponse createManualJournal(CreateManualJournalRequest request) {
        validateCreateRequest(request);

        JournalEntry entry = new JournalEntry();
        entry.setJournalDate(request.getJournalDate());
        entry.setReference(trimToNull(request.getReference()));
        entry.setDescription(trimToNull(request.getDescription()));
        if (request.getCreatedById() != null) {
            entry.setCreatedBy(findUser(request.getCreatedById()));
        }

        for (ManualJournalLineRequest lineRequest : request.getLines()) {
            JournalEntryLine line = new JournalEntryLine();
            line.setAccount(findAccount(lineRequest.getAccountId()));
            line.setDebitAmount(defaultZero(lineRequest.getDebitAmount()));
            line.setCreditAmount(defaultZero(lineRequest.getCreditAmount()));
            line.setDescription(trimToNull(lineRequest.getDescription()));
            entry.addLine(line);
        }

        return manualJournalMapper.toResponse(journalEntryRepository.save(entry));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ManualJournalResponse> getManualJournals(LocalDate fromDate, LocalDate toDate, String reference, int page, int size) {
        if (fromDate != null && toDate != null && toDate.isBefore(fromDate)) {
            throw new BadRequestException("To date cannot be before from date");
        }
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1));
        Page<JournalEntry> entries = journalEntryRepository.findFiltered(fromDate, toDate, trimToNull(reference), pageable);
        List<ManualJournalResponse> content = entries.stream()
                .map(entry -> manualJournalMapper.toResponse(journalEntryRepository.findWithLinesById(entry.getId()).orElse(entry)))
                .toList();
        return PageResponse.from(entries, content);
    }

    @Override
    @Transactional(readOnly = true)
    public ManualJournalResponse getManualJournal(Long id) {
        return manualJournalMapper.toResponse(journalEntryRepository.findWithLinesById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Manual journal not found")));
    }

    private void validateCreateRequest(CreateManualJournalRequest request) {
        if (request == null) throw new BadRequestException("Manual journal request is required");
        if (request.getJournalDate() == null) throw new BadRequestException("Journal date is required");
        if (request.getLines() == null || request.getLines().size() < 2) {
            throw new BadRequestException("Manual journal must have at least two lines");
        }

        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;
        for (ManualJournalLineRequest line : request.getLines()) {
            validateLine(line);
            totalDebit = totalDebit.add(defaultZero(line.getDebitAmount()));
            totalCredit = totalCredit.add(defaultZero(line.getCreditAmount()));
        }
        if (totalDebit.compareTo(totalCredit) != 0) {
            throw new BadRequestException("Total debit must equal total credit");
        }
        if (totalDebit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Journal total must be greater than zero");
        }
    }

    private void validateLine(ManualJournalLineRequest line) {
        if (line == null) throw new BadRequestException("Journal line is required");
        if (line.getAccountId() == null) throw new BadRequestException("Journal line account is required");
        BigDecimal debit = defaultZero(line.getDebitAmount());
        BigDecimal credit = defaultZero(line.getCreditAmount());
        if (debit.compareTo(BigDecimal.ZERO) < 0 || credit.compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException("Debit and credit amounts cannot be negative");
        }
        if (debit.compareTo(BigDecimal.ZERO) == 0 && credit.compareTo(BigDecimal.ZERO) == 0) {
            throw new BadRequestException("Journal line must have a debit or credit amount");
        }
        if (debit.compareTo(BigDecimal.ZERO) > 0 && credit.compareTo(BigDecimal.ZERO) > 0) {
            throw new BadRequestException("Journal line cannot have both debit and credit amounts");
        }
    }

    private ChartOfAccount findAccount(Long id) {
        return chartOfAccountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Chart of account not found"));
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) return null;
        return value.trim();
    }
}
