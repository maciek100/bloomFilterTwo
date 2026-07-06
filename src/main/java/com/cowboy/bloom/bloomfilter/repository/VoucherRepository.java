package com.cowboy.bloom.bloomfilter.repository;

import com.cowboy.bloom.bloomfilter.entity.Voucher;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VoucherRepository extends JpaRepository<Voucher, String> {}