package com.hotel.core.service;

import com.hotel.core.entity.Chambre;
import com.hotel.core.entity.Client;
import com.hotel.core.entity.Reservation;
import com.hotel.core.exception.ResourceNotFoundException;
import com.hotel.core.repository.ChambreRepository;
import com.hotel.core.repository.ClientRepository;
import com.hotel.core.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class HotelService {
    private final ClientRepository clientRepository;
    private final ChambreRepository chambreRepository;
    private final ReservationRepository reservationRepository;

    // --- Client Operations ---
    public Client createClient(Client client) {
        return clientRepository.save(client);
    }

    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }

    // --- Chambre Operations ---
    public Chambre createChambre(Chambre chambre) {
        return chambreRepository.save(chambre);
    }

    public List<Chambre> getAllChambres() {
        return chambreRepository.findAll();
    }

    // --- Reservation Operations ---
    public Reservation createReservation(Reservation reservation) {
        // Simple logic: check availability could be added here
        return reservationRepository.save(reservation);
    }

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    public Optional<Reservation> getReservationById(Long id) {
        return reservationRepository.findById(id);
    }

    @Transactional
    public Reservation updateReservation(Long id, Reservation reservationDetails) {
        return reservationRepository.findById(id).map(reservation -> {
            reservation.setDateDebut(reservationDetails.getDateDebut());
            reservation.setDateFin(reservationDetails.getDateFin());
            reservation.setPreferences(reservationDetails.getPreferences());
            // Update relationships if necessary (assuming they are passed)
            if(reservationDetails.getChambre() != null) reservation.setChambre(reservationDetails.getChambre());
            if(reservationDetails.getClient() != null) reservation.setClient(reservationDetails.getClient());
            return reservationRepository.save(reservation);
        }).orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id " + id));
    }

    public void deleteReservation(Long id) {
        reservationRepository.deleteById(id);
    }
}
