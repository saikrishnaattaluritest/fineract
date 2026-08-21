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

package org.apache.fineract.portfolio.workingcapitalloan.domain;

import java.util.List;
import java.util.Optional;
import org.apache.fineract.portfolio.loanaccount.domain.LoanTransactionType;
import org.apache.fineract.portfolio.workingcapitalloan.data.ChargeIdAndAmountHolder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface WorkingCapitalLoanTransactionRelationRepository
        extends JpaRepository<WorkingCapitalLoanTransactionRelation, Long>, CrudRepository<WorkingCapitalLoanTransactionRelation, Long> {

    @Query("""
            select r from WorkingCapitalLoanTransactionRelation r
            where r.toTransaction = :relatedDisbursementTransaction
              and r.fromTransaction.reversed = :reversed
              and r.fromTransaction.transactionType = :transactionType
            """)
    Optional<WorkingCapitalLoanTransactionRelation> findByToTransactionAndFromTransactionReversedAndFromTransactionTransactionType(
            @Param("relatedDisbursementTransaction") WorkingCapitalLoanTransaction relatedDisbursementTransaction,
            @Param("reversed") boolean reversed, @Param("transactionType") LoanTransactionType transactionType);

    @Query("""
            select r from WorkingCapitalLoanTransactionRelation r
            where r.toTransaction = :relatedDisbursementTransaction
              and r.fromTransaction.reversed = :reversed
              and r.fromTransaction.transactionType = :transactionType
            """)
    List<WorkingCapitalLoanTransactionRelation> findAllByToTransactionAndFromTransactionReversedAndFromTransactionTransactionType(
            @Param("relatedDisbursementTransaction") WorkingCapitalLoanTransaction relatedDisbursementTransaction,
            @Param("reversed") boolean reversed, @Param("transactionType") LoanTransactionType transactionType);

    @Query("""
            select r from WorkingCapitalLoanTransactionRelation r
            where r.toCharge = :toCharge
              and r.fromTransaction.reversed = :reversed
              and r.fromTransaction.transactionType = :transactionType
            """)
    List<WorkingCapitalLoanTransactionRelation> findAllByToChargeAndFromTransactionReversedAndFromTransactionTransactionType(
            @Param("toCharge") WorkingCapitalLoanCharge toCharge, @Param("reversed") boolean reversed,
            @Param("transactionType") LoanTransactionType transactionType);

    @Query("""
            SELECT r.toCharge.id, SUM(r.fromTransaction.transactionAmount)
            FROM WorkingCapitalLoanTransactionRelation r
            WHERE r.fromTransaction.wcLoan.id = :wcLoanId
            AND r.fromTransaction.reversed = FALSE
            AND r.fromTransaction.transactionType = :transactionType
            AND r.toCharge IS NOT NULL
            GROUP BY r.toCharge.id
            """)
    List<ChargeIdAndAmountHolder> fetchTransactionAmountPerCharge(@Param("wcLoanId") Long wcLoanId,
            @Param("transactionType") LoanTransactionType transactionType);
}
