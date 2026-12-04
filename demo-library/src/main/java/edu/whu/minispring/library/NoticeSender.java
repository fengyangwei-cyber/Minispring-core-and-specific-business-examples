package edu.whu.minispring.library;

/** Notification boundary used by the library application. */
public interface NoticeSender {

    void send(String recipient, String message);
}
