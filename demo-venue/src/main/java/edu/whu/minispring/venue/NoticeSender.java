package edu.whu.minispring.venue;

/** Notification boundary used by the venue application. */
public interface NoticeSender {

    void send(String recipient, String message);
}
