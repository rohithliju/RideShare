package com.app.rideShare.repository;

import com.app.rideShare.modal.Passenger;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import org.springframework.data.domain.Sort;

public interface PassengerRepository extends JpaRepository<Passenger, Long> {

    boolean existsByEmail(String email);

    boolean existsByMobile(Long mobile);

    boolean existsByPassengerId(Integer passengerId);

    Passenger findByPassengerId(Integer passengerId);

    List<Passenger> findByRegistrationStatus(String registrationStatus);

    List<Passenger> findByRegistrationStatus(String registrationStatus, Sort sort);
}
