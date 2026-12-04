package edu.whu.minispring.venue;

/** Alternate notification implementation used to exercise qualifier selection. */
public class CampusNoticeSender implements NoticeSender {

    @Override
    public void send(String recipient, String message) {
        throw new UnsupportedOperationException("TODO: CampusNoticeSender.send is not implemented yet");
    }
}
