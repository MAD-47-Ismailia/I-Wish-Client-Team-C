/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.domain.repository;

import com.teamc.iwish.client.domain.entity.ContributionResult;
import java.math.BigDecimal;

/**
 *
 * @author youssefmohamed
 */
public interface ContributionRepository {

    ContributionResult contribute(
            int userId,
            int wishOwnerId,
            int productId,
            BigDecimal amount
    );
}