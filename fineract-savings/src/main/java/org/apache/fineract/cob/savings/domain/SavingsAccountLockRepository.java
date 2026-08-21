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
package org.apache.fineract.cob.savings.domain;

import java.util.List;
import java.util.Optional;
import org.apache.fineract.cob.savings.SavingsAccountLock;
import org.apache.fineract.cob.savings.SavingsLockOwner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SavingsAccountLockRepository
        extends JpaRepository<SavingsAccountLock, Long>, JpaSpecificationExecutor<SavingsAccountLock> {

    @Query("select lck from SavingsAccountLock lck where lck.savingsId = :savingsId and lck.lockOwner = :lockOwner")
    Optional<SavingsAccountLock> findBySavingsIdAndLockOwner(@Param("savingsId") Long savingsId, @Param("lockOwner") SavingsLockOwner lockOwner);

    @Modifying(clearAutomatically = true)
    @Query("delete from SavingsAccountLock lck where lck.savingsId IN :savingsIds and lck.lockOwner = :lockOwner")
    void deleteBySavingsIdInAndLockOwner(@Param("savingsIds") List<Long> savingsIds, @Param("lockOwner") SavingsLockOwner lockOwner);

    @Query("select lck from SavingsAccountLock lck where lck.savingsId IN :savingsIds")
    List<SavingsAccountLock> findAllBySavingsIdIn(@Param("savingsIds") List<Long> savingsIds);

    @Query("select case when count(lck) > 0 then true else false end from SavingsAccountLock lck where lck.savingsId = :savingsId and lck.lockOwner = :lockOwner")
    boolean existsBySavingsIdAndLockOwner(@Param("savingsId") Long savingsId, @Param("lockOwner") SavingsLockOwner lockOwner);

    @Query("select case when count(lck) > 0 then true else false end from SavingsAccountLock lck where lck.savingsId = :savingsId and lck.lockOwner = :lockOwner and lck.error is not null")
    boolean existsBySavingsIdAndLockOwnerAndErrorIsNotNull(@Param("savingsId") Long savingsId, @Param("lockOwner") SavingsLockOwner lockOwner);

    @Query("""
            delete from SavingsAccountLock lck where lck.lockPlacedOnCobBusinessDate is not null and lck.error is not null and
            lck.lockOwner in (org.apache.fineract.cob.savings.SavingsLockOwner.SAVINGS_COB_CHUNK_PROCESSING,
                              org.apache.fineract.cob.savings.SavingsLockOwner.SAVINGS_INLINE_COB_PROCESSING)
            """)
    @Modifying(flushAutomatically = true)
    void removeLockByOwner();

    @Query("select lck from SavingsAccountLock lck where lck.savingsId IN :savingsIds and lck.lockOwner = :lockOwner")
    List<SavingsAccountLock> findAllBySavingsIdInAndLockOwner(@Param("savingsIds") List<Long> savingsIds, @Param("lockOwner") SavingsLockOwner lockOwner);
}
