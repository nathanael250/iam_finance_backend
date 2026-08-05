package org.example.iam_charity_backend.number_sequences.service;

import org.example.iam_charity_backend.number_sequences.entity.NumberSequence;
import org.example.iam_charity_backend.number_sequences.repository.NumberSequenceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class NumberSequenceSeeder implements CommandLineRunner {

    private final NumberSequenceRepository numberSequenceRepository;

    public NumberSequenceSeeder(NumberSequenceRepository numberSequenceRepository) {
        this.numberSequenceRepository = numberSequenceRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!numberSequenceRepository.existsBySequenceNameAndBranchIsNull(NumberSequenceService.LOAN_SEQUENCE)) {
            NumberSequence sequence = new NumberSequence();
            sequence.setSequenceName(NumberSequenceService.LOAN_SEQUENCE);
            sequence.setPattern("{U1000000}");
            sequence.setCurrentValue(1_000_000L);
            sequence.setIncrementBy(1);
            numberSequenceRepository.save(sequence);
        }
        if (!numberSequenceRepository.existsBySequenceNameAndBranchIsNull(NumberSequenceService.RECEIPT_SEQUENCE)) {
            NumberSequence sequence = new NumberSequence();
            sequence.setSequenceName(NumberSequenceService.RECEIPT_SEQUENCE);
            sequence.setPattern("RCT-{U100000}");
            sequence.setCurrentValue(100_000L);
            sequence.setIncrementBy(1);
            numberSequenceRepository.save(sequence);
        }
        if (!numberSequenceRepository.existsBySequenceNameAndBranchIsNull(NumberSequenceService.COLLATERAL_SEQUENCE)) {
            NumberSequence sequence = new NumberSequence();
            sequence.setSequenceName(NumberSequenceService.COLLATERAL_SEQUENCE);
            sequence.setPattern("COL-{U100000}");
            sequence.setCurrentValue(100_000L);
            sequence.setIncrementBy(1);
            numberSequenceRepository.save(sequence);
        }
        if (!numberSequenceRepository.existsBySequenceNameAndBranchIsNull(NumberSequenceService.BORROWER_SEQUENCE)) {
            NumberSequence sequence = new NumberSequence();
            sequence.setSequenceName(NumberSequenceService.BORROWER_SEQUENCE);
            sequence.setPattern("BRW-{U100000}");
            sequence.setCurrentValue(100_000L);
            sequence.setIncrementBy(1);
            numberSequenceRepository.save(sequence);
        }
    }
}
