package com.cowboy.bloom.bloomfilter.service;

import com.cowboy.bloom.bloomfilter.entity.Voucher;
import com.cowboy.bloom.bloomfilter.repository.VoucherRepository;
import com.google.common.hash.BloomFilter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static java.util.Optional.empty;

@Slf4j
@Service
public class VoucherService {
    //private static final Logger log = LoggerFactory.getLogger(VoucherService.class);
    private final VoucherRepository voucherRepository;
    private final BloomFilter<String> bloomFilter;

    public VoucherService(VoucherRepository voucherRepository,
                          BloomFilter<String> bloomFilter) {
        this.voucherRepository = voucherRepository;
        this.bloomFilter = bloomFilter;
    }

    /**
     * Validates a voucher code. Returns empty if the code is definitely unknown
     * or not found in DB. The Bloom filter pre-filters out most invalid codes.
     */
    public Optional<Voucher> validate(String code) {
        // Fast rejection: if the filter says "definitely not", skip DB.
        if (!bloomFilter.mightContain(code)) {
            log.info("BLOOM FILTER REJECTED: '{}' — never hitting DB", code);
            return empty();
        }
        // Filter says "maybe present" – verify against the database.
        log.info("BLOOM FILTER PASSED: '{}' — querying DB", code);
        return Optional.ofNullable(voucherRepository.findById(code)
                .map(voucher -> {
                    log.info("DB HIT: '{}' found", code);
                    return voucher;
                })
                .orElseGet(() -> {
                    log.warn("DB MISS: '{}' passed filter but not in DB (false positive!)", code);
                    return null;
                }));
    }



    /**
     * When a new voucher is created, add it to the Bloom filter immediately.
     */
    public Voucher createVoucher(Voucher voucher) {
        Voucher saved = voucherRepository.save(voucher);
        bloomFilter.put(saved.getCode());
        return saved;
    }

    public Voucher createNoVoucher(Voucher voucher) {
        return voucherRepository.save(voucher);
    }

    public List<Voucher> createVouchers(List<Voucher> vouchers) {
        List<Voucher> savedOnes = new ArrayList<>();
        for (Voucher voucher : vouchers) {
            Voucher saved = voucherRepository.save(voucher);
            bloomFilter.put(saved.getCode());
            savedOnes.add(saved);
        }
        return savedOnes;

    }
}
