package com.polarbookshop.dispatcherservice;

import java.io.Serializable;

public record OrderDispatchedMessage(Long orderId) implements Serializable {
}
