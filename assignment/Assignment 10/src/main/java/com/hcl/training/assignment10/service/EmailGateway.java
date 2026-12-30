package com.hcl.training.assignment10.service;

public interface EmailGateway {
    void send(String recipient, String subject, String body);
}
