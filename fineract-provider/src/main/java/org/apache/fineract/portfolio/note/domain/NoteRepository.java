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
package org.apache.fineract.portfolio.note.domain;

import java.util.List;
import org.apache.fineract.portfolio.client.domain.Client;
import org.apache.fineract.portfolio.group.domain.Group;
import org.apache.fineract.portfolio.loanaccount.domain.Loan;
import org.apache.fineract.portfolio.loanaccount.domain.LoanTransaction;
import org.apache.fineract.portfolio.savings.domain.SavingsAccount;
import org.apache.fineract.portfolio.savings.domain.SavingsAccountTransaction;
import org.apache.fineract.portfolio.shareaccounts.domain.ShareAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NoteRepository extends JpaRepository<Note, Long>, JpaSpecificationExecutor<Note> {

    @Query("select n from Note n where n.loan.id = :id")
    List<Note> findByLoanId(@Param("id") Long id);

    @Query("select n from Note n where n.client = :id")
    List<Note> findByClient(@Param("id") Client id);

    @Query("select n from Note n where n.group = :group")
    List<Note> findByGroup(@Param("group") Group group);

    @Query("select n from Note n where n.loan = :loanId and n.id = :id")
    Note findByLoanAndId(@Param("loanId") Loan loanId, @Param("id") Long id);

    @Query("select n from Note n where n.client = :client and n.id = :id")
    Note findByClientAndId(@Param("client") Client client, @Param("id") Long id);

    @Query("select n from Note n where n.group = :group and n.id = :id")
    Note findByGroupAndId(@Param("group") Group group, @Param("id") Long id);

    @Query("select n from Note n where n.loanTransaction = :loanTransaction and n.id = :id")
    Note findByLoanTransactionAndId(@Param("loanTransaction") LoanTransaction loanTransaction, @Param("id") Long id);

    @Query("select n from Note n where n.savingsAccount = :savingAccount")
    List<Note> findBySavingsAccount(@Param("savingAccount") SavingsAccount savingAccount);

    @Query("select n from Note n where n.savingsAccount = :savingAccount and n.id = :id")
    Note findBySavingsAccountAndId(@Param("savingAccount") SavingsAccount savingAccount, @Param("id") Long id);

    @Query("select note from Note note where note.savingsTransaction.id = :savingsTransactionId")
    List<Note> findBySavingsTransactionId(@Param("savingsTransactionId") Long savingsTransactionId);

    @Query("select n from Note n where n.savingsTransaction = :savingsTransaction and n.id = :id")
    Note findBySavingsTransactionAndId(@Param("savingsTransaction") SavingsAccountTransaction savingsTransaction, @Param("id") Long id);

    @Query("select n from Note n where n.shareAccount = :shareAccount and n.id = :id")
    Note findByShareAccountAndId(@Param("shareAccount") ShareAccount shareAccount, @Param("id") Long id);

    @Modifying(clearAutomatically = true)
    @Query("delete from Note n where n.savingsAccount = :savingsAccount")
    void deleteAllBySavingsAccount(@Param("savingsAccount") SavingsAccount savingsAccount);
}
