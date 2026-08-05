package org.example.iam_charity_backend.accounting.repository;

import org.example.iam_charity_backend.accounting.entity.JournalEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface JournalEntryRepository extends JpaRepository<JournalEntry, Long> {
    @EntityGraph(attributePaths = {"createdBy", "lines", "lines.account"})
    Optional<JournalEntry> findWithLinesById(Long id);

    @Query("""
            select j from JournalEntry j
            where (:fromDate is null or j.journalDate >= :fromDate)
              and (:toDate is null or j.journalDate <= :toDate)
              and (:reference is null or lower(j.reference) like lower(concat('%', :reference, '%')))
            order by j.journalDate desc, j.id desc
            """)
    Page<JournalEntry> findFiltered(
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            @Param("reference") String reference,
            Pageable pageable
    );
}
