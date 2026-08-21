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
import org.apache.fineract.portfolio.workingcapitalloan.domain.WorkingCapitalLoanDelinquencyRangeSchedule;
import org.apache.fineract.portfolio.workingcapitalloan.domain.WorkingCapitalLoanDelinquencyRangeScheduleTagHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface WorkingCapitalLoanDelinquencyRangeScheduleTagHistoryRepository
        extends JpaRepository<WorkingCapitalLoanDelinquencyRangeScheduleTagHistory, Long>,
        CrudRepository<WorkingCapitalLoanDelinquencyRangeScheduleTagHistory, Long> {

    @Query("select e from WorkingCapitalLoanDelinquencyRangeScheduleTagHistory e where e.rangeSchedule = :rangeSchedule and e.liftedOnDate = :liftedOnDate order by e.addedOnDate asc")
    List<WorkingCapitalLoanDelinquencyRangeScheduleTagHistory> findByRangeScheduleAndLiftedOnDateOrderByAddedOnDateAsc(
            @Param("rangeSchedule") WorkingCapitalLoanDelinquencyRangeSchedule rangeSchedule,
            @Param("liftedOnDate") LocalDate liftedOnDate);

    @Query("select e from WorkingCapitalLoanDelinquencyRangeScheduleTagHistory e where e.loan.id = :loanId order by e.addedOnDate desc")
    List<WorkingCapitalLoanDelinquencyRangeScheduleTagHistory> findByLoanIdOrderByAddedOnDateDesc(@Param("loanId") Long loanId);

    @Query("select e from WorkingCapitalLoanDelinquencyRangeScheduleTagHistory e where e.loan.id = :loanId and e.liftedOnDate IS NULL")
    List<WorkingCapitalLoanDelinquencyRangeScheduleTagHistory> findByLoanIdAndLiftedOnDateIsNull(@Param("loanId") Long loanId);
}
