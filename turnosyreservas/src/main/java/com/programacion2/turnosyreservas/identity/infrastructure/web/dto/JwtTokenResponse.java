package com.programacion2.turnosyreservas.identity.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record JwtTokenResponse(@JsonProperty("id_token") String idToken) {
}
