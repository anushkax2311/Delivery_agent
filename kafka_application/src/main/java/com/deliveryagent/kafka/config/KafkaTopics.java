package com.deliveryagent.kafka.config;

public final class KafkaTopics {

    private KafkaTopics() {}

    public static final String DELIVERY_LOCATION = "delivery-location";
    public static final String DELIVERY_NOTIFICATIONS = "delivery-notifications";
    public static final String LOCATION_ANALYTICS = "location-analytics";

    public static final String CONSUMER_GROUP_TRACKING   = "delivery-tracking-group";
    public static final String CONSUMER_GROUP_ANALYTICS  = "delivery-analytics-group";
    public static final String CONSUMER_GROUP_ENDUSER    = "enduser-group";
}
