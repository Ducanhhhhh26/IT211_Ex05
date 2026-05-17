package ra.edu.api.model;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class WishHistoryEntry {
    private final String wishName;
    private final String detail;
    private final boolean accepted;
    private final String message;
    private final LocalDateTime timestamp;

    public WishHistoryEntry(String wishName, String detail, boolean accepted, String message, LocalDateTime timestamp) {
        this.wishName = wishName;
        this.detail = detail;
        this.accepted = accepted;
        this.message = message;
        this.timestamp = timestamp;
    }

}
