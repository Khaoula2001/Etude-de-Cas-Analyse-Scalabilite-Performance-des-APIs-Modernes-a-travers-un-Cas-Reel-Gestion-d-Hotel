package com.hotel.api.graphql;

import com.hotel.api.graphql.input.ReservationInput;
import com.hotel.core.entity.Chambre;
import com.hotel.core.entity.Client;
import com.hotel.core.entity.Reservation;
import com.hotel.core.repository.ChambreRepository;
import com.hotel.core.repository.ClientRepository;
import com.hotel.core.service.HotelService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class ReservationGraphQLController {

    private final HotelService hotelService;
    private final ClientRepository clientRepository;
    private final ChambreRepository chambreRepository;

    @QueryMapping
    public List<Reservation> getAllReservations() {
        return hotelService.getAllReservations();
    }

    @QueryMapping
    public Reservation getReservationById(@Argument Long id) {
        return hotelService.getReservationById(id).orElse(null);
    }

    @MutationMapping
    public Reservation createReservation(@Argument ReservationInput input) throws ParseException {
        Reservation reservation = new Reservation();
        mapInputToReservation(input, reservation);
        return hotelService.createReservation(reservation);
    }

    @MutationMapping
    public Reservation updateReservation(@Argument Long id, @Argument ReservationInput input) throws ParseException {
        Reservation reservationDetails = new Reservation();
        mapInputToReservation(input, reservationDetails);
        return hotelService.updateReservation(id, reservationDetails);
    }

    @MutationMapping
    public Boolean deleteReservation(@Argument Long id) {
        hotelService.deleteReservation(id);
        return true;
    }

    private void mapInputToReservation(ReservationInput input, Reservation reservation) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        if (input.getDateDebut() != null) reservation.setDateDebut(sdf.parse(input.getDateDebut()));
        if (input.getDateFin() != null) reservation.setDateFin(sdf.parse(input.getDateFin()));
        reservation.setPreferences(input.getPreferences());

        if (input.getClientId() != null) {
            Client client = clientRepository.findById(Long.parseLong(input.getClientId()))
                    .orElseThrow(() -> new RuntimeException("Client not found"));
            reservation.setClient(client);
        }
        if (input.getChambreId() != null) {
            Chambre chambre = chambreRepository.findById(Long.parseLong(input.getChambreId()))
                    .orElseThrow(() -> new RuntimeException("Chambre not found"));
            reservation.setChambre(chambre);
        }
    }
}
