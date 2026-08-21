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
package org.apache.fineract.cob.domain;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface WorkingCapitalAccountLockRepository extends AccountLockRepository<WorkingCapitalLoanAccountLock>,
        JpaRepository<WorkingCapitalLoanAccountLock, Long>, JpaSpecificationExecutor<WorkingCapitalLoanAccountLock> {

    @Override
    @Query("select lck from WorkingCapitalLoanAccountLock lck where lck.loanId = :loanId and lck.lockOwner = :lockOwner")
    Optional<WorkingCapitalLoanAccountLock> findByLoanIdAndLockOwner(@Param("loanId") Long loanId, @Param("lockOwner") LockOwner lockOwner);

    @Override
    @Modifying(clearAutomatically = true)
    @Query("delete from WorkingCapitalLoanAccountLock lck where lck.loanId in :loanIds and lck.lockOwner = :lockOwner")
    void deleteByLoanIdInAndLockOwner(@Param("loanIds") List<Long> loanIds, @Param("lockOwner") LockOwner lockOwner);

    @Override
    @Query("select lck from WorkingCapitalLoanAccountLock lck where lck.loanId in :loanIds")
    List<WorkingCapitalLoanAccountLock> findAllByLoanIdIn(@Param("loanIds") List<Long> loanIds);

    @Override
    @Query("select case when count(lck) > 0 then true else false end from WorkingCapitalLoanAccountLock lck where lck.loanId = :loanId and lck.lockOwner = :lockOwner")
    boolean existsByLoanIdAndLockOwner(@Param("loanId") Long loanId, @Param("lockOwner") LockOwner lockOwner);

    @Override
    @Query("select case when count(lck) > 0 then true else false end from WorkingCapitalLoanAccountLock lck where lck.loanId = :loanId and lck.lockOwner = :lockOwner and lck.error is not null")
    boolean existsByLoanIdAndLockOwnerAndErrorIsNotNull(@Param("loanId") Long loanId, @Param("lockOwner") LockOwner lockOwner);

    @Override
    @Query("select lck from WorkingCapitalLoanAccountLock lck where lck.loanId in :loanIds and lck.lockOwner = :lockOwner")
    List<WorkingCapitalLoanAccountLock> findAllByLoanIdInAndLockOwner(@Param("loanIds") List<Long> loanIds,
            @Param("lockOwner") LockOwner lockOwner);

    @Override
    @Modifying(clearAutomatically = true)
    @Query("delete from WorkingCapitalLoanAccountLock lck where lck.lockOwner in :lockOwners and lck.error is not null and lck.lockPlacedOnCobBusinessDate is not null")
    void removeByLockOwnerInAndErrorIsNotNullAndLockPlacedOnCobBusinessDateIsNotNull(@Param("lockOwners") List<LockOwner> lockOwners);

    @Override
    @Modifying(clearAutomatically = true)
    @Query("""
            DELETE FROM WorkingCapitalLoanAccountLock lck
            WHERE lck.error IS NULL
              AND lck.lockPlacedOnCobBusinessDate IS NOT NULL
              AND lck.lockOwner IN :lockOwners
              AND EXISTS (
                SELECT l FROM WorkingCapitalLoan l
                WHERE l.id = lck.loanId
                  AND l.lastClosedBusinessDate = lck.lockPlacedOnCobBusinessDate
              )
            """)
    int deleteOrphanedLocksForProcessedAccounts(@Param("lockOwners") List<LockOwner> lockOwners);

    @Override
    @Query("select case when count(lck) > 0 then true else false end from WorkingCapitalLoanAccountLock lck where lck.loanId in :loanIds and lck.lockOwner in :lockOwners")
    boolean existsByLoanIdInAndLockOwnerIn(@Param("loanIds") List<Long> loanIds, @Param("lockOwners") List<LockOwner> lockOwners);

    @Override
    @Query("select case when count(lck) > 0 then true else false end from WorkingCapitalLoanAccountLock lck where lck.loanId in :loanIds and lck.lockOwner in :lockOwners and lck.error is not null")
    boolean existsByLoanIdInAndLockOwnerInAndErrorIsNotNull(@Param("loanIds") List<Long> loanIds, @Param("lockOwners") List<LockOwner> lockOwners);

}
