package com.deliveryagent.enduser.config;

public final class KafkaTopics {

    private KafkaTopics() {}

    public static final String DELIVERY_LOCATION      = "delivery-location";
    public static final String DELIVERY_NOTIFICATIONS = "delivery-notifications";

    public static final String CONSUMER_GROUP_ENDUSER = "enduser-group";
}
