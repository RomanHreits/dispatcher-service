package com.polarbookshop.dispatcherservice;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

public class OrderAcceptedMessage implements Serializable {
    @JsonProperty("orderId")
    private Long orderId;

    public OrderAcceptedMessage() {
    }

    public OrderAcceptedMessage(Long orderId) {
        this.orderId = orderId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }
}
