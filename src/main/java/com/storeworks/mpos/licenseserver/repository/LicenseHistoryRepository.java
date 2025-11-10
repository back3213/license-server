package com.storeworks.mpos.licenseserver.repository;

import com.storeworks.mpos.licenseserver.entity.LicenseHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LicenseHistoryRepository extends JpaRepository<LicenseHistory, Long> {
    List<LicenseHistory> findByCustomerId(String customerId);
    List<LicenseHistory> findByStatus(String status);
    List<LicenseHistory> findByCustomerIdOrderByGeneratedAtDesc(String customerId);
}
