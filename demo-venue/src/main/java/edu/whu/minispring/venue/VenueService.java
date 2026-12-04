package edu.whu.minispring.venue;

import edu.whu.minispring.annotation.Monitored;
import edu.whu.minispring.annotation.Qualifier;

/** Venue workflow skeleton. Business behavior is implemented in phase four. */
public class VenueService implements VenueOperations {

    private final VenueStore venueStore;
    private final NoticeSender noticeSender;

    public VenueService(
            VenueStore venueStore,
            @Qualifier("emailNotice") NoticeSender noticeSender) {
        this.venueStore = venueStore;
        this.noticeSender = noticeSender;
    }

    @Override
    @Monitored
    public String reserve(String activityId, String room, String leader) {
        throw new UnsupportedOperationException("TODO: VenueService.reserve is not implemented yet");
    }

    @Override
    public int getRegisteredCount() {
        throw new UnsupportedOperationException("TODO: VenueService.getRegisteredCount is not implemented yet");
    }

    protected VenueStore venueStore() {
        return venueStore;
    }

    protected NoticeSender noticeSender() {
        return noticeSender;
    }
}
