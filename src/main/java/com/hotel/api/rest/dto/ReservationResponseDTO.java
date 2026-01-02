package com.hotel.api.rest.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponseDTO {
    private Long id;
    private ClientDTO client;
    private ChambreDTO chambre;
    private Date dateDebut;
    private Date dateFin;
    private String preferences;
}
