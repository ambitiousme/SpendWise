package com.auth.Auth.Service.MQ.Interface;

public interface Producer {
    void send(Object topic, Object event);
}
