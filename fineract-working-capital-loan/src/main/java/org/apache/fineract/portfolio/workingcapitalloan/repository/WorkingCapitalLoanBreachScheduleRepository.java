/**
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements. See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership. The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.fineract.portfolio.workingcapitalloan.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.apache.fineract.portfolio.workingcapitalloan.domain.WorkingCapitalLoanBreachSchedule;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WorkingCapitalLoanBreachScheduleRepository extends JpaRepository<WorkingCapitalLoanBreachSchedule, Long> {

    @Query("""
            select s from WorkingCapitalLoanBreachSchedule s
            where s.loan.id = :loanId
            order by s.periodNumber asc
            """)
    List<WorkingCapitalLoanBreachSchedule> findByLoanIdOrderByPeriodNumberAsc(@Param("loanId") Long loanId);

    @Query("""
            select s from WorkingCapitalLoanBreachSchedule s
            where s.loan.id = :loanId and s.breach is null and s.toDate <= :businessDate
            order by s.periodNumber asc
            """)
    List<WorkingCapitalLoanBreachSchedule> findByLoanIdAndBreachIsNullAndToDateLessThanEqualOrderByPeriodNumberAsc(
            @Param("loanId") Long loanId, @Param("businessDate") LocalDate businessDate);

    @Query("select case when count(s) > 0 then true else false end from WorkingCapitalLoanBreachSchedule s where s.loan.id = :loanId")
    boolean existsByLoanId(@Param("loanId") Long loanId);

    @Query("""
            select s from WorkingCapitalLoanBreachSchedule s
            where s.loan.id = :loanId
            order by s.periodNumber desc
            """)
    List<WorkingCapitalLoanBreachSchedule> findTopByLoanIdOrderByPeriodNumberDesc_query(@Param("loanId") Long loanId, Pageable pageable);

    default Optional<WorkingCapitalLoanBreachSchedule> findTopByLoanIdOrderByPeriodNumberDesc(Long loanId) {
        return findTopByLoanIdOrderByPeriodNumberDesc_query(loanId, PageRequest.of(0, 1)).stream().findFirst();
    }

    @Query("""
            select s from WorkingCapitalLoanBreachSchedule s
            where s.loan.id = :loanId
            order by s.periodNumber asc
            """)
    List<WorkingCapitalLoanBreachSchedule> findTopByLoanIdOrderByPeriodNumberAsc_query(@Param("loanId") Long loanId, Pageable pageable);

    default Optional<WorkingCapitalLoanBreachSchedule> findTopByLoanIdOrderByPeriodNumberAsc(Long loanId) {
        return findTopByLoanIdOrderByPeriodNumberAsc_query(loanId, PageRequest.of(0, 1)).stream().findFirst();
    }

    @Query("""
            select s from WorkingCapitalLoanBreachSchedule s
            where s.loan.id = :loanId and s.fromDate <= :transactionDate and s.toDate >= :transactionDate1
            """)
    Optional<WorkingCapitalLoanBreachSchedule> findByLoanIdAndFromDateLessThanEqualAndToDateGreaterThanEqual(
            @Param("loanId") Long loanId, @Param("transactionDate") LocalDate transactionDate,
            @Param("transactionDate1") LocalDate transactionDate1);

    @Query("""
            select s from WorkingCapitalLoanBreachSchedule s
            where s.loan.id = :loanId and s.breach = true
            order by s.fromDate asc
            """)
    List<WorkingCapitalLoanBreachSchedule> findTopByLoanIdAndBreachTrueOrderByFromDateAsc_query(@Param("loanId") Long loanId,
            Pageable pageable);

    default Optional<WorkingCapitalLoanBreachSchedule> findTopByLoanIdAndBreachTrueOrderByFromDateAsc(Long loanId) {
        return findTopByLoanIdAndBreachTrueOrderByFromDateAsc_query(loanId, PageRequest.of(0, 1)).stream().findFirst();
    }

    /**
     * The not yet breached period covering the business date. Periods are built contiguously, so at most one of them
     * can cover a given date.
     */
    @Query("""
            SELECT s FROM WorkingCapitalLoanBreachSchedule s
            WHERE s.loan.id = :loanId
              AND s.breach IS NULL
              AND s.fromDate <= :businessDate
              AND s.toDate >= :businessDate""")
    Optional<WorkingCapitalLoanBreachSchedule> findCurrentOpenPeriod(@Param("loanId") Long loanId,
            @Param("businessDate") LocalDate businessDate);

    @Query("""
            SELECT s FROM WorkingCapitalLoanBreachSchedule s
            WHERE s.loan.id = :loanId
              AND s.fromDate > :businessDate
            ORDER BY s.periodNumber ASC""")
    List<WorkingCapitalLoanBreachSchedule> findFuturePeriodsOrderByPeriodNumberAsc(@Param("loanId") Long loanId,
            @Param("businessDate") LocalDate businessDate);
}
