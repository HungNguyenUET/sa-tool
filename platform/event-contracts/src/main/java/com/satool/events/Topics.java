package com.satool.events;

/** Kafka topic names. One topic per aggregate; partition key = aggregate id. */
public final class Topics {

    public static final String CONTENT_POST_EVENTS = "content.post.events.v1";

    private Topics() {
    }
}
