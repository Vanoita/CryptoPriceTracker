package com.example.cryptotracker.repository;


import com.example.cryptotracker.model.PriceAlert;
import com.example.cryptotracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;


public interface PriceAlertRepository extends JpaRepository<PriceAlert, Long> {
List<PriceAlert> findByUser(User user);
Optional<PriceAlert> findByIdAndUser(Long id, User user);  

}