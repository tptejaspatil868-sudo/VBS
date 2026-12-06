package com.vbs.demo.controllers;

import com.vbs.demo.dto.MonthlySummaryDto;
import com.vbs.demo.dto.TransactionDto;
import com.vbs.demo.dto.TransferDto;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class TransactionController {
    @Autowired
    TransactionRepo transactionRepo;
    @Autowired
    UserRepo userRepo;

    @PostMapping("/deposit")
    public String deposit(@RequestBody TransactionDto obj) {
        if (obj.getAmount() <= 0) return "Invalid Amount";
        User user = userRepo.findById(obj.getId())
                .orElseThrow(() -> new RuntimeException("WrongId"));
        double newBalance = user.getBalance() + obj.getAmount();
        user.setBalance(newBalance);
        userRepo.save(user);
        Transactions t = new Transactions();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(newBalance);
        t.setDescription("Rs " + obj.getAmount() + " Deposit Successful");
        t.setUserId(obj.getId());
        transactionRepo.save(t);
        return "Deposit Successful";
    }

    @PostMapping("/withdraw")
    public String withdraw(@RequestBody TransactionDto obj) {
        if (obj.getAmount() <= 0) return "Invalid Amount";
        User user = userRepo.findById(obj.getId())
                .orElseThrow(() -> new RuntimeException("WrongId"));
        double newBalance = user.getBalance() - obj.getAmount();
        if (newBalance < 0)
        {
            return "Insufficient Balance";
        }
        user.setBalance(newBalance);
        userRepo.save(user);
        Transactions t = new Transactions();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(newBalance);
        t.setDescription("Rs " + obj.getAmount() + " Withdrawal Successful");
        t.setUserId(obj.getId());
        transactionRepo.save(t);
        return "Withdrawal Successful";
    }
    @PostMapping("/transfer")
    public String deposit(@RequestBody TransferDto obj)
    {
        User sender = userRepo.findById(obj.getId()).orElseThrow(() -> new RuntimeException("User Not Found"));
        User rec = userRepo.findByUsername(obj.getUsername());
        if (rec == null)
        {
            return "Receiver Not Found";
        }
        if (obj.getAmount() < 1)
        {
            return "Invalid Amount";
        }
        if (sender.getId() == rec.getId())
        {
            return "Self Transfer Not Allowed";
        }
        double sbalance = sender.getBalance() - obj.getAmount();
        if (sbalance < 0)
        {
            return "Insufficient Balance";
        }
        sender.setBalance(sbalance);
        rec.setBalance(rec.getBalance() + obj.getAmount());
        userRepo.save(sender);
        userRepo.save(rec);
        Transactions t1 = new Transactions();
        Transactions t2 = new Transactions();
        t1.setAmount(obj.getAmount());
        t1.setCurrBalance(sender.getBalance());
        t1.setDescription("Rs." + obj.getAmount() + "Sent to" + obj.getUsername());
        t1.setUserId(sender.getId());

        t2.setAmount(obj.getAmount());
        t2.setCurrBalance(rec.getBalance());
        t2.setDescription("Rs." + obj.getAmount() + "Received From" + sender.getUsername());
        t2.setUserId(rec.getId());

        transactionRepo.save(t1);
        transactionRepo.save(t2);
        return "Transfer completed successfully";
    }

    @GetMapping("/passbook/{id}")
    public List<Transactions> getPassbook(@PathVariable int id)
    {
        return transactionRepo.findAllByUserId(id);
    }

    @GetMapping("/mini-statement/{id}")
    public List<Transactions> getMiniStatement(@PathVariable int id)
    {
        return transactionRepo.findTop10ByUserIdOrderByDateDescIdDesc(id);
    }

    @GetMapping("/monthly-summary/{userId}")
    public ResponseEntity<?> getMonthlySummary(
            @PathVariable int userId,
            @RequestParam int month,
            @RequestParam int year) {

        if (month < 1 || month > 12 || year < 2000) {
            return ResponseEntity.badRequest().body("Invalid month or year");
        }

        User user = userRepo.findById(userId).orElse(null);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        List<Transactions> transactions =
                transactionRepo.findAllByUserId(userId);

        double deposits = 0;
        double withdrawals = 0;
        double sent = 0;
        double received = 0;
        int count = 0;

        for (Transactions t : transactions) {

            LocalDateTime date = t.getDate();

            if (date == null ||
                    date.getMonthValue() != month ||
                    date.getYear() != year) {
                continue;
            }

            count++;

            String description = t.getDescription().toLowerCase();

            if (description.contains("deposit")) {
                deposits = deposits + t.getAmount();
            }
            else if (description.contains("withdrawal")) {
                withdrawals = withdrawals + t.getAmount();
            }
            else if (description.contains("sent to")) {
                sent = sent + t.getAmount();
            }
            else if (description.contains("received from")) {
                received = received + t.getAmount();
            }
        }

        MonthlySummaryDto summary = new MonthlySummaryDto(
                deposits,
                withdrawals,
                sent,
                received,
                count
        );

        return ResponseEntity.ok(summary);
    }


    @GetMapping("/receipt/{userId}/{transactionId}")
    public ResponseEntity<?> getTransactionReceipt(
            @PathVariable int userId,
            @PathVariable int transactionId) {

        Transactions t = transactionRepo.findById(transactionId).orElse(null);

        if (t == null) {
            return ResponseEntity.notFound().build();
        }

        // Check whether this transaction belongs to this user
        if (t.getUserId() != userId) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You cannot access this transaction");
        }

        return ResponseEntity.ok(t);
    }

    @GetMapping("/account-statement/{userId}")
    public ResponseEntity<?> getAccountStatement(
            @PathVariable int userId,
            @RequestParam String fromDate,
            @RequestParam String toDate) {

        try {
            LocalDate from = LocalDate.parse(fromDate);
            LocalDate to = LocalDate.parse(toDate);

            if (to.isBefore(from)) {
                return ResponseEntity.badRequest()
                        .body("To Date cannot be before From Date");
            }

            LocalDateTime startDate = from.atStartOfDay();
            LocalDateTime endDate = to.atTime(LocalTime.MAX);

            List<Transactions> transactions =
                    transactionRepo
                            .findAllByUserIdAndDateBetweenOrderByDateDescIdDesc(
                                    userId, startDate, endDate
                            );

            return ResponseEntity.ok(transactions);

        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest()
                    .body("Invalid date format");
        }
    }
}