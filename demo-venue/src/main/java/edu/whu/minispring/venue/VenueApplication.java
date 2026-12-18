package edu.whu.minispring.venue;

import edu.whu.minispring.context.MiniApplicationContext;
import edu.whu.minispring.scope.ScopeType;

/** Venue application entry point. */
public final class VenueApplication {

    private VenueApplication() {
    }

    public static void main(String[] args) {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("venueStore", VenueStore.class, ScopeType.SINGLETON);
            context.register("emailNotice", EmailNoticeSender.class, ScopeType.SINGLETON);
            context.register("campusNotice", CampusNoticeSender.class, ScopeType.SINGLETON);
            context.register("venueService", VenueService.class, ScopeType.SINGLETON);
            context.start();

            VenueOperations venueOperations = context.getBean(VenueOperations.class);
            String receipt = venueOperations.reserve("A-801", "教学楼201", "小林");
            System.out.println(receipt);
        }
    }
}
