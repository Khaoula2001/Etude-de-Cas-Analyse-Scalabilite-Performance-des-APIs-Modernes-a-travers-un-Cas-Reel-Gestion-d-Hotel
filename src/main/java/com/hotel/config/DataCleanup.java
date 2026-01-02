package com.hotel.config;

import com.hotel.core.entity.Chambre;
import com.hotel.core.entity.Client;
import com.hotel.core.repository.ChambreRepository;
import com.hotel.core.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataCleanup implements CommandLineRunner {

    private final ClientRepository clientRepository;
    private final ChambreRepository chambreRepository;

    @Override
    public void run(String... args) throws Exception {
        if (clientRepository.count() == 0) {
            Client c1 = new Client(null, "Doe", "John", "john@example.com", "123456789");
            Client c2 = new Client(null, "Smith", "Jane", "jane@example.com", "987654321");
            clientRepository.saveAll(List.of(c1, c2));
        }

        if (chambreRepository.count() == 0) {
            Chambre ch1 = new Chambre(null, "Simple", new BigDecimal("100.00"), true);
            Chambre ch2 = new Chambre(null, "Double", new BigDecimal("150.00"), true);
            Chambre ch3 = new Chambre(null, "Suite", new BigDecimal("300.00"), true);
            chambreRepository.saveAll(List.of(ch1, ch2, ch3));
        }
    }
}
