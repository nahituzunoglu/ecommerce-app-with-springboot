package com.E_Ticaret.App.exception;

import lombok.Getter;

@Getter

public class BaseException extends  RuntimeException{
private final MessageType messageType;

    public BaseException(MessageType messageType){
        super(messageType.getMessage());
        this.messageType= messageType;
}
public BaseException(MessageType messageType,String detail){
    super(messageType.getMessage()+" : "+detail);
    this.messageType=messageType;
}
}
