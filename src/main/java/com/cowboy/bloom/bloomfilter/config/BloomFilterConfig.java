package com.cowboy.bloom.bloomfilter.config;

import com.cowboy.bloom.bloomfilter.entity.Voucher;
import com.cowboy.bloom.bloomfilter.repository.VoucherRepository;
import com.google.common.hash.BloomFilter;
import com.google.common.hash.Funnels;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Configuration
public class BloomFilterConfig {

    @Bean
    public BloomFilter<String> voucherBloomFilter(VoucherRepository repo) {
        // We expect up to 500,000 active vouchers.
        long expectedInsertions = 500_000;
        // 0.01 = 1% false positive rate. Fine for a pre-check.
        double fpp = 0.01;

        BloomFilter<String> filter = BloomFilter.create(
                Funnels.stringFunnel(StandardCharsets.UTF_8),
                expectedInsertions,
                fpp);

        // Load all existing voucher codes from DB into the filter.
        // For huge tables, stream results instead of findAll().
        List<Voucher> vouchers = repo.findAll();
        for (Voucher v : vouchers) {
            filter.put(v.getCode());
        }
        return filter;
    }
}
