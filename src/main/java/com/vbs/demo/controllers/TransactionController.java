package com.vbs.demo.controllers;

import com.vbs.demo.dto.TransactionDto;
import com.vbs.demo.dto.TransferDto;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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
        t1.setCurrBalance(rec.getBalance());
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
}