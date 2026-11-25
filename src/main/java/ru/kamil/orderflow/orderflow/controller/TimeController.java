package ru.kamil.orderflow.orderflow.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.kamil.orderflow.orderflow.dto.TimeResponse;
import ru.kamil.orderflow.orderflow.service.TimeService;

@RestController
@RequestMapping("/api/v1")
public class TimeController {
    private final TimeService timeService;

    public TimeController(TimeService timeService) {
        this.timeService = timeService;
    }

    @GetMapping("/time")
    public TimeResponse getCurrentTime(){
        return new TimeResponse(timeService.getCurrentTime());
    }
}
