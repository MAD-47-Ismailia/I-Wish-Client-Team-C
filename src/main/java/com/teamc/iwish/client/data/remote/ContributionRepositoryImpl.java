/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.data.remote;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.teamc.iwish.client.data.remote.clients.ApiClient;
import com.teamc.iwish.client.data.remote.clients.ApiResponse;
import com.teamc.iwish.client.data.remote.request.ContributionRequest;
import com.teamc.iwish.client.domain.entity.ContributionResult;
import com.teamc.iwish.client.domain.repository.ContributionRepository;
import java.math.BigDecimal;

/**
 *
 * @author youssefmohamed
 */
public class ContributionRepositoryImpl implements ContributionRepository {
private final ApiClient apiClient;
    private final Gson gson;

    public ContributionRepositoryImpl(ApiClient apiClient) {
        this.apiClient = apiClient;
        this.gson = new Gson();
    }

    @Override
    public ContributionResult contribute(
            int userId,
            int wishOwnerId,
            int productId,
            BigDecimal amount
    ) {

        validateRequest(userId, wishOwnerId, productId, amount);
        ContributionRequest request = new ContributionRequest(
                userId,
                wishOwnerId,
                productId,
                amount
        );

        String json = gson.toJson(request);
        ApiResponse response = apiClient.post("/contributions", json);

        if (!response.isSuccess()) {
            throw new RuntimeException(extractErrorMessage(response));
        }

        try {
            ContributionResult result = gson.fromJson(response.getBody(), ContributionResult.class);

            if (result == null) {
                throw new RuntimeException(
                        "The server returned an empty contribution response."
                );
            }

            return result;

        } catch (JsonSyntaxException ex) {
            throw new RuntimeException(
                    "Could not process the server's contribution response.",
                    ex
            );
        }
    }

    private void validateRequest(
            int userId,
            int wishOwnerId,
            int productId,
            BigDecimal amount
    ) {
        if (userId <= 0 || wishOwnerId <= 0 || productId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid contribution information."
            );
        }
        if (userId == wishOwnerId) {
            throw new IllegalArgumentException(
                    "You cannot contribute to your own wishlist."
            );
        }
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Contribution amount must be greater than zero."
            );
        }
        if (amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                    "Contribution amount cannot have more than two decimal places."
            );
        }
    }

    private String extractErrorMessage(ApiResponse response) {

        String body = response.getBody();

        if (body != null && !body.isBlank()) {
            try {
                JsonElement element = JsonParser.parseString(body);
                if (element.isJsonObject()) {
                    JsonObject object = element.getAsJsonObject();
                    if (object.has("message")
                            && !object.get("message").isJsonNull()) {
                        return object.get("message").getAsString();
                    }
                    if (object.has("error")
                            && !object.get("error").isJsonNull()) {
                        return object.get("error").getAsString();
                    }
                }
            } catch (JsonSyntaxException ignored) {}
        }

        if (response.getError() != null
                && !response.getError().isBlank()) {
            return response.getError();
        }

        return "Contribution failed. HTTP status: "
                + response.getStatusCode();
    }
}