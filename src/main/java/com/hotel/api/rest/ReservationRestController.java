package com.hotel.api.rest;

import com.hotel.api.rest.dto.ReservationRequestDTO;
import com.hotel.api.rest.dto.ReservationResponseDTO;
import com.hotel.api.rest.mapper.ReservationMapper;
import com.hotel.core.entity.Chambre;
import com.hotel.core.entity.Client;
import com.hotel.core.entity.Reservation;
import com.hotel.core.exception.ResourceNotFoundException;
import com.hotel.core.repository.ChambreRepository;
import com.hotel.core.repository.ClientRepository;
import com.hotel.core.service.HotelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/rest/reservations")
@RequiredArgsConstructor
public class ReservationRestController {

    private final HotelService hotelService;
    private final ReservationMapper reservationMapper;
    private final ClientRepository clientRepository;
    private final ChambreRepository chambreRepository;

    @PostMapping
    public ResponseEntity<ReservationResponseDTO> createReservation(@Valid @RequestBody ReservationRequestDTO request) {
        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with ID: " + request.getClientId()));
        Chambre chambre = chambreRepository.findById(request.getChambreId())
                .orElseThrow(() -> new ResourceNotFoundException("Chambre not found with ID: " + request.getChambreId()));

        Reservation reservation = reservationMapper.toEntity(request, client, chambre);
        Reservation savedReservation = hotelService.createReservation(reservation);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(reservationMapper.toDTO(savedReservation));
    }

    @GetMapping
    public ResponseEntity<List<ReservationResponseDTO>> getAllReservations() {
        List<ReservationResponseDTO> reservations = hotelService.getAllReservations().stream()
                .map(reservationMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponseDTO> getReservationById(@PathVariable Long id) {
        return hotelService.getReservationById(id)
                .map(reservationMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReservationResponseDTO> updateReservation(@PathVariable Long id, @Valid @RequestBody ReservationRequestDTO request) {
        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found"));
        Chambre chambre = chambreRepository.findById(request.getChambreId())
                .orElseThrow(() -> new ResourceNotFoundException("Chambre not found"));
        
        Reservation details = new Reservation();
        details.setDateDebut(request.getDateDebut());
        details.setDateFin(request.getDateFin());
        details.setPreferences(request.getPreferences());
        details.setClient(client);
        details.setChambre(chambre);
        
        Reservation updated = hotelService.updateReservation(id, details);
        return ResponseEntity.ok(reservationMapper.toDTO(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReservation(@PathVariable Long id) {
        hotelService.deleteReservation(id);
        return ResponseEntity.noContent().build();
    }
}
