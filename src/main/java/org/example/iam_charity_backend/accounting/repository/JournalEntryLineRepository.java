package org.example.iam_charity_backend.accounting.repository;

import org.example.iam_charity_backend.accounting.entity.JournalEntryLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface JournalEntryLineRepository extends JpaRepository<JournalEntryLine, Long> {
    @Query("""
            select
                a.id as accountId,
                a.code as accountCode,
                a.name as accountName,
                at.name as accountType,
                ag.name as accountGroup,
                sum(
                    case
                        when lower(ag.name) = 'revenue'
                            then coalesce(l.creditAmount, 0) - coalesce(l.debitAmount, 0)
                        else coalesce(l.debitAmount, 0) - coalesce(l.creditAmount, 0)
                    end
                ) as amount
            from JournalEntryLine l
            join l.journalEntry j
            join l.account a
            join a.accountType at
            join a.accountGroup ag
            where (:fromDate is null or j.journalDate >= :fromDate)
              and (:toDate is null or j.journalDate <= :toDate)
              and lower(ag.name) in ('revenue', 'expenses')
            group by a.id, a.code, a.name, at.name, ag.name
            order by ag.name desc, at.name asc, a.code asc
            """)
    List<ProfitLossAccountProjection> findProfitLossAccounts(
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );

    @Query("""
            select
                a.id as accountId,
                a.code as accountCode,
                a.name as accountName,
                at.name as accountType,
                ag.name as accountGroup,
                sum(coalesce(l.debitAmount, 0)) as debitTotal,
                sum(coalesce(l.creditAmount, 0)) as creditTotal
            from JournalEntryLine l
            join l.journalEntry j
            join l.account a
            join a.accountType at
            join a.accountGroup ag
            where (:fromDate is null or j.journalDate >= :fromDate)
              and (:toDate is null or j.journalDate <= :toDate)
            group by a.id, a.code, a.name, at.name, ag.name
            order by a.code asc
            """)
    List<TrialBalanceAccountProjection> findTrialBalanceAccounts(
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );

    @Query("""
            select
                j.id as journalEntryId,
                l.id as journalEntryLineId,
                j.journalDate as journalDate,
                j.reference as reference,
                coalesce(l.description, j.description) as description,
                a.id as accountId,
                a.code as accountCode,
                a.name as accountName,
                at.id as accountTypeId,
                at.name as accountType,
                ag.name as accountGroup,
                coalesce(l.debitAmount, 0) as debitAmount,
                coalesce(l.creditAmount, 0) as creditAmount
            from JournalEntryLine l
            join l.journalEntry j
            join l.account a
            join a.accountType at
            join a.accountGroup ag
            where j.journalDate >= :fromDate
              and j.journalDate <= :toDate
              and (:accountId is null or a.id = :accountId)
              and (:accountGroup is null or lower(ag.name) = lower(:accountGroup))
              and (:accountTypeId is null or at.id = :accountTypeId)
            order by a.code asc, j.journalDate asc, j.id asc, l.id asc
            """)
    List<GeneralLedgerLineProjection> findGeneralLedgerLines(
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            @Param("accountId") Long accountId,
            @Param("accountGroup") String accountGroup,
            @Param("accountTypeId") Long accountTypeId
    );

    @Query("""
            select
                j.id as journalEntryId,
                l.id as journalEntryLineId,
                j.journalDate as journalDate,
                j.reference as reference,
                coalesce(l.description, j.description) as description,
                a.id as accountId,
                a.code as accountCode,
                a.name as accountName,
                at.id as accountTypeId,
                at.name as accountType,
                ag.name as accountGroup,
                coalesce(l.debitAmount, 0) as debitAmount,
                coalesce(l.creditAmount, 0) as creditAmount
            from JournalEntryLine l
            join l.journalEntry j
            join l.account a
            join a.accountType at
            join a.accountGroup ag
            where (:fromDate is null or j.journalDate >= :fromDate)
              and (:toDate is null or j.journalDate <= :toDate)
              and (:accountId is null or a.id = :accountId)
              and (:reference is null or lower(j.reference) like lower(concat('%', :reference, '%')))
            """)
    List<GeneralLedgerLineProjection> findGeneralJournalLines(
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            @Param("accountId") Long accountId,
            @Param("reference") String reference
    );

    @Query("""
            select
                a.id as accountId,
                ag.name as accountGroup,
                sum(coalesce(l.debitAmount, 0)) as openingDebit,
                sum(coalesce(l.creditAmount, 0)) as openingCredit
            from JournalEntryLine l
            join l.journalEntry j
            join l.account a
            join a.accountType at
            join a.accountGroup ag
            where j.journalDate < :fromDate
              and (:accountId is null or a.id = :accountId)
              and (:accountGroup is null or lower(ag.name) = lower(:accountGroup))
              and (:accountTypeId is null or at.id = :accountTypeId)
            group by a.id, ag.name
            """)
    List<GeneralLedgerOpeningBalanceProjection> findGeneralLedgerOpeningBalances(
            @Param("fromDate") LocalDate fromDate,
            @Param("accountId") Long accountId,
            @Param("accountGroup") String accountGroup,
            @Param("accountTypeId") Long accountTypeId
    );

    @Query("""
            select
                a.id as accountId,
                a.code as accountCode,
                a.name as accountName,
                at.name as accountType,
                ag.name as accountGroup,
                sum(coalesce(l.debitAmount, 0)) as debitTotal,
                sum(coalesce(l.creditAmount, 0)) as creditTotal
            from JournalEntryLine l
            join l.journalEntry j
            join l.account a
            join a.accountType at
            join a.accountGroup ag
            where j.journalDate <= :asOfDate
              and lower(ag.name) in ('assets', 'liabilities', 'equity')
            group by a.id, a.code, a.name, at.name, ag.name
            order by ag.name asc, at.name asc, a.code asc
            """)
    List<BalanceSheetAccountProjection> findBalanceSheetAccounts(@Param("asOfDate") LocalDate asOfDate);

    @Query("""
            select
                a.id as accountId,
                a.code as accountCode,
                a.name as accountName,
                cft.name as cashFlowType,
                sum(coalesce(l.creditAmount, 0) - coalesce(l.debitAmount, 0)) as amount
            from JournalEntryLine l
            join l.journalEntry j
            join l.account a
            join a.accountType at
            join a.cashFlowType cft
            where j.journalDate >= :fromDate
              and j.journalDate <= :toDate
              and lower(cft.name) <> 'non applicable'
              and lower(at.name) <> 'cash and bank'
            group by a.id, a.code, a.name, cft.name
            order by cft.name asc, a.code asc
            """)
    List<CashFlowAccountProjection> findCashFlowAccounts(
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );

    @Query("""
            select
                year(j.journalDate) as cashFlowYear,
                month(j.journalDate) as cashFlowMonth,
                a.id as accountId,
                a.code as accountCode,
                a.name as accountName,
                cft.name as cashFlowType,
                sum(coalesce(l.creditAmount, 0) - coalesce(l.debitAmount, 0)) as amount
            from JournalEntryLine l
            join l.journalEntry j
            join l.account a
            join a.accountType at
            join a.cashFlowType cft
            where j.journalDate >= :fromDate
              and j.journalDate <= :toDate
              and lower(cft.name) <> 'non applicable'
              and lower(at.name) <> 'cash and bank'
            group by year(j.journalDate), month(j.journalDate), a.id, a.code, a.name, cft.name
            order by year(j.journalDate) asc, month(j.journalDate) asc, cft.name asc, a.code asc
            """)
    List<CashFlowMonthlyAccountProjection> findCashFlowMonthlyAccounts(
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );

    @Query("""
            select
                sum(coalesce(l.debitAmount, 0)) as debitTotal,
                sum(coalesce(l.creditAmount, 0)) as creditTotal
            from JournalEntryLine l
            join l.journalEntry j
            join l.account a
            join a.accountType at
            where j.journalDate < :beforeDate
              and lower(at.name) = 'cash and bank'
            """)
    CashBalanceProjection findCashBalanceBefore(@Param("beforeDate") LocalDate beforeDate);
}
