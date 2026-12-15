package com.professionalit.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.professionalit.service.ExchangeSimulatorService;

@RestController
@RequestMapping("/api/v1/exchange")
public class ExchangeController {

    private final ExchangeSimulatorService simulator;

    public ExchangeController(ExchangeSimulatorService simulator) {
        this.simulator = simulator;
    }

    @GetMapping("/quotes")
    public String getQuotes() {
        return simulator.generateQuotes();
    }
}