package ru.kamil.orderflow.orderflow.service;

import org.springframework.stereotype.Service;
import ru.kamil.orderflow.orderflow.config.OrderFlowProperties;
import ru.kamil.orderflow.orderflow.dto.AboutResponse;

@Service
public class AboutService {

    private final OrderFlowProperties orderFlowProperties;

    public AboutService(OrderFlowProperties orderFlowProperties) {
        this.orderFlowProperties = orderFlowProperties;
    }


    public AboutResponse getAbout() {
        return new AboutResponse(orderFlowProperties.name(), orderFlowProperties.description(),
                orderFlowProperties.version());
    }
}
