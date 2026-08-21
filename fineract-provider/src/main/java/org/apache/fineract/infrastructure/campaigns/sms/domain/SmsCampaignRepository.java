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
package org.apache.fineract.infrastructure.campaigns.sms.domain;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SmsCampaignRepository extends JpaRepository<SmsCampaign, Long>, JpaSpecificationExecutor<SmsCampaign> {

    @Query("select c from SmsCampaign c where c.campaignType = :campaignType")
    List<SmsCampaign> findByCampaignType(@Param("campaignType") Integer campaignType);

    @Query("select c from SmsCampaign c where c.campaignType = :campaignType and c.triggerType = :triggerType and c.status = :status")
    Collection<SmsCampaign> findByCampaignTypeAndTriggerTypeAndStatus(@Param("campaignType") Integer campaignType,
            @Param("triggerType") Integer triggerType, @Param("status") Integer status);

    @Query("select c from SmsCampaign c where c.triggerType = :triggerType and c.status = :status")
    Collection<SmsCampaign> findByTriggerTypeAndStatus(@Param("triggerType") Integer triggerType, @Param("status") Integer status);

    @Query("select c from SmsCampaign c where c.triggerType = :triggerType")
    Collection<SmsCampaign> findByTriggerType(@Param("triggerType") Integer triggerType);

    @Query("SELECT campaign FROM SmsCampaign campaign WHERE campaign.paramValue LIKE :reportPattern AND campaign.triggerType=:triggerType AND campaign.status=300")
    List<SmsCampaign> findActiveSmsCampaigns(@Param("reportPattern") String reportPattern, @Param("triggerType") Integer triggerType);

    @Query("select case when count(c) > 0 then true else false end from SmsCampaign c where c.campaignName = :campaignName")
    boolean existsByCampaignName(@Param("campaignName") String campaignName);

    @Query("select case when count(c) > 0 then true else false end from SmsCampaign c where c.campaignName = :campaignName and c.id <> :id")
    boolean existsByCampaignNameAndIdNot(@Param("campaignName") String campaignName, @Param("id") Long id);
}
