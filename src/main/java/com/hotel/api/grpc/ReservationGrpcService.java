package com.hotel.api.grpc;

import com.hotel.core.entity.Chambre;
import com.hotel.core.entity.Client;
import com.hotel.core.entity.Reservation;
import com.hotel.core.repository.ChambreRepository;
import com.hotel.core.repository.ClientRepository;
import com.hotel.core.service.HotelService;
import com.hotel.grpc.*;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Optional;

@GrpcService
@RequiredArgsConstructor
public class ReservationGrpcService extends HotelServiceGrpc.HotelServiceImplBase {

    private final HotelService hotelService;
    private final ClientRepository clientRepository;
    private final ChambreRepository chambreRepository;

    @Override
    public void createReservation(CreateReservationRequest request, StreamObserver<ReservationResponse> responseObserver) {
        Reservation reservation = new Reservation();
        Client client = clientRepository.findById(request.getClientId()).orElseThrow();
        Chambre chambre = chambreRepository.findById(request.getChambreId()).orElseThrow();
        
        reservation.setClient(client);
        reservation.setChambre(chambre);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        try {
            reservation.setDateDebut(sdf.parse(request.getDateDebut()));
            reservation.setDateFin(sdf.parse(request.getDateFin()));
        } catch (ParseException e) {
            responseObserver.onError(e);
            return;
        }
        reservation.setPreferences(request.getPreferences());

        Reservation saved = hotelService.createReservation(reservation);

        ReservationResponse response = ReservationResponse.newBuilder()
                .setId(saved.getId())
                .setClientId(saved.getClient().getId())
                .setChambreId(saved.getChambre().getId())
                .setDateDebut(saved.getDateDebut().toString())
                .setDateFin(saved.getDateFin().toString())
                .setPreferences(saved.getPreferences())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getReservation(GetReservationRequest request, StreamObserver<ReservationResponse> responseObserver) {
        Optional<Reservation> reservationOpt = hotelService.getReservationById(request.getId());

        if (reservationOpt.isPresent()) {
            Reservation saved = reservationOpt.get();
            ReservationResponse response = ReservationResponse.newBuilder()
                    .setId(saved.getId())
                    .setClientId(saved.getClient().getId())
                    .setChambreId(saved.getChambre().getId())
                    .setDateDebut(saved.getDateDebut().toString())
                    .setDateFin(saved.getDateFin().toString())
                    .setPreferences(saved.getPreferences())
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } else {
            responseObserver.onError(new RuntimeException("Reservation not found"));
        }
    }
    
    @Override
    public void deleteReservation(DeleteReservationRequest request, StreamObserver<DeleteReservationResponse> responseObserver) {
        hotelService.deleteReservation(request.getId());
        responseObserver.onNext(DeleteReservationResponse.newBuilder().setSuccess(true).build());
        responseObserver.onCompleted();
    }
}
