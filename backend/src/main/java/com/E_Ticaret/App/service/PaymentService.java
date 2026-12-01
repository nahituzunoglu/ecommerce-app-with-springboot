package com.E_Ticaret.App.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class PaymentService {
    public boolean charge(String cardNumber, BigDecimal amount){
        return !cardNumber.endsWith("0000"); //0000 ile biten kartları reddediyoz burda sahte ödeme denemesi icin
    }
}
