package com.app.rideShare.repository;

import com.app.rideShare.modal.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import org.springframework.data.domain.Sort;

public interface DriverRepository extends JpaRepository<Driver, Long> {

    boolean existsByEmail(String email);

    boolean existsByMobile(Long mobile);

    boolean existsByLicenseNumber(String licenseNumber);

    Driver findByDriverId(Integer driverId);

    boolean existsByDriverId(Integer driverId);

    List<Driver> findByRegistrationStatus(String registrationStatus);

    List<Driver> findByRegistrationStatus(String registrationStatus, Sort sort);
}
