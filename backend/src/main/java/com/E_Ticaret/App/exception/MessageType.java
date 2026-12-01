package com.E_Ticaret.App.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum MessageType {

    NO_RECORD_EXIST("1001","Kayıt bulunamadı",HttpStatus.NOT_FOUND),
    INSUFFICIENT_STOCK("1002","Yetersiz Stok", HttpStatus.BAD_REQUEST),
    INVALID_CREDENTIALS("1003","E-posta veya şifre hatalı",HttpStatus.UNAUTHORIZED),
    FORBIDDEN_ACTION("1004","Bu işlem için yetkiniz yok",HttpStatus.FORBIDDEN),
    EMPTY_CART("1005","Sepet boş",HttpStatus.BAD_REQUEST),
    ALREADY_CANCELLED("1006","Sipariş zaten iptal edilmiş",HttpStatus.BAD_REQUEST),
    PAYMENT_FAILED("1007", "Ödeme reddedildi", HttpStatus.BAD_REQUEST),
    INVALID_ORDER_STATUS("1008", "Sipariş bu işlem için uygun durumda değil", HttpStatus.BAD_REQUEST),
    GENERAL_EXCEPTION("9999","Genel bir hata alındı",HttpStatus.INTERNAL_SERVER_ERROR);

    private final String code;
    private final String message;
    private final HttpStatus status;

    MessageType(String code,String message,HttpStatus status){
        this.code=code;
        this.message=message;
        this.status=status;
    }
}
