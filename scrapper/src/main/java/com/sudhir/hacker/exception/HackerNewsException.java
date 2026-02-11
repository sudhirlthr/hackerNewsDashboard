package com.sudhir.hacker.exception;

public class HackerNewsException extends RuntimeException {

    private String msg;
    HackerNewsException(){
    }
    public HackerNewsException(String msg){
        this.msg = msg;
    }


    public HackerNewsException(String msg, Throwable throwable){
        this.msg = msg;
        super(msg, throwable);
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}
