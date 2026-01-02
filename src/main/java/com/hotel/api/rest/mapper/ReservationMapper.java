package com.hotel.api.rest.mapper;

import com.hotel.api.rest.dto.ChambreDTO;
import com.hotel.api.rest.dto.ClientDTO;
import com.hotel.api.rest.dto.ReservationRequestDTO;
import com.hotel.api.rest.dto.ReservationResponseDTO;
import com.hotel.core.entity.Chambre;
import com.hotel.core.entity.Client;
import com.hotel.core.entity.Reservation;
import org.springframework.stereotype.Component;

@Component
public class ReservationMapper {

    public ReservationResponseDTO toDTO(Reservation reservation) {
        if (reservation == null) return null;
        
        ClientDTO clientDTO = new ClientDTO(
                reservation.getClient().getId(),
                reservation.getClient().getNom(),
                reservation.getClient().getPrenom(),
                reservation.getClient().getEmail(),
                reservation.getClient().getTelephone()
        );

        ChambreDTO chambreDTO = new ChambreDTO(
                reservation.getChambre().getId(),
                reservation.getChambre().getType(),
                reservation.getChambre().getPrix(),
                reservation.getChambre().isDisponible()
        );

        return new ReservationResponseDTO(
                reservation.getId(),
                clientDTO,
                chambreDTO,
                reservation.getDateDebut(),
                reservation.getDateFin(),
                reservation.getPreferences()
        );
    }
    
    public Reservation toEntity(ReservationRequestDTO dto, Client client, Chambre chambre) {
        if (dto == null) return null;
        
        Reservation reservation = new Reservation();
        reservation.setClient(client);
        reservation.setChambre(chambre);
        reservation.setDateDebut(dto.getDateDebut());
        reservation.setDateFin(dto.getDateFin());
        reservation.setPreferences(dto.getPreferences());
        
        return reservation;
    }
}
