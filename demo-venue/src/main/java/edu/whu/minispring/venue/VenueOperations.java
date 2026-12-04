package edu.whu.minispring.venue;

/** Public operations of the venue registration application. */
public interface VenueOperations {

    String reserve(String activityId, String room, String leader);

    int getRegisteredCount();
}
