package com.cowboy.bloom.bloomfilter.controller;

import com.cowboy.bloom.bloomfilter.entity.Voucher;
import com.cowboy.bloom.bloomfilter.service.VoucherService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vouchers")
public class VoucherController {

    private final VoucherService voucherService;

    public VoucherController(VoucherService voucherService) {
        this.voucherService = voucherService;
    }

    @GetMapping("/{code}")
    public ResponseEntity<Voucher> getVoucher(@PathVariable String code) {
        System.out.println("Code " + code + " requested.");
        return voucherService.validate(code)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Voucher> create(@RequestBody Voucher voucher) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(voucherService.createVoucher(voucher));
    }
    // Put a voucher into the DB, without involving the bloom filter, just to have some way of adding "missing from the 
    // bloom filter" to tesk proper behaviour.
    @PostMapping("/no")
    public ResponseEntity<Voucher> createNoCache(@RequestBody Voucher voucher) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(voucherService.createVoucher(voucher));
    }

    @PostMapping("/batch")
    public ResponseEntity<List<Voucher>> createBatch(@RequestBody List<Voucher> vouchers) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(voucherService.createVouchers(vouchers));
    }
}
