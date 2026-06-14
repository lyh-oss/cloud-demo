package com.atwang.user.repository;

import com.atwang.product.bean.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {

    List<Address> findByUserIdOrderByIsDefaultDescCreatedAtDesc(Long userId);

    Optional<Address> findByUserIdAndId(Long userId, Long id);

    Optional<Address> findByUserIdAndIsDefault(Long userId, Integer isDefault);

    void deleteByUserIdAndId(Long userId, Long id);

    long countByUserId(Long userId);
}