package com.hotel.api.graphql.input;

import lombok.Data;

@Data
public class ReservationInput {
    private String clientId;
    private String chambreId;
    private String dateDebut;
    private String dateFin;
    private String preferences;
}
