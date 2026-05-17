package ra.edu.api.service;

import org.springframework.stereotype.Service;
import ra.edu.api.exception.BadRequestException;
import ra.edu.api.exception.WishForbiddenException;
import ra.edu.api.model.WishHistoryEntry;
import ra.edu.api.model.WishItem;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class GenieService {
    private static final int MAX_WISHES = 3;

    private final AtomicInteger wishesUsed = new AtomicInteger(0);
    private final AtomicLong itemIdGenerator = new AtomicLong(0);
    private final Map<Long, WishItem> items = new ConcurrentHashMap<>();
    private final List<WishHistoryEntry> history = new ArrayList<>();

    public synchronized WishItem createItem(String name) {
        if (name == null || name.isBlank()) {
            throw new BadRequestException("Ten item khong duoc de trong.");
        }
        consumeWishOrThrow("CREATE_ITEM", "name=" + name);
        long id = itemIdGenerator.incrementAndGet();
        WishItem item = new WishItem(id, name.trim(), "NEW");
        items.put(id, item);
        addHistory("CREATE_ITEM", "id=" + id, true, "Da tao item moi.");
        return item;
    }

    public synchronized WishItem updateStatus(Long id, String status) {
        if (id == null) {
            throw new BadRequestException("Id item khong hop le.");
        }
        if (status == null || status.isBlank()) {
            throw new BadRequestException("Trang thai khong duoc de trong.");
        }
        consumeWishOrThrow("UPDATE_STATUS", "id=" + id + ", status=" + status);
        WishItem item = items.get(id);
        if (item == null) {
            addHistory("UPDATE_STATUS", "id=" + id, false, "Khong tim thay item.");
            throw new BadRequestException("Khong tim thay item voi id = " + id + ".");
        }
        item.setStatus(status.trim());
        addHistory("UPDATE_STATUS", "id=" + id, true, "Da cap nhat trang thai.");
        return item;
    }

    public synchronized String randomAdvice() {
        consumeWishOrThrow("RANDOM_ADVICE", "fortune");
        String[] fortunes = new String[]{
                "Ban se gap mot co hoi moi trong tuan nay.",
                "Kien tri hom nay se tao ket qua lon ngay mai.",
                "Hay dau tu vao ky nang, do la dieu uoc ben vung nhat."
        };
        int index = wishesUsed.get() % fortunes.length;
        String result = fortunes[index];
        addHistory("RANDOM_ADVICE", "fortune", true, result);
        return result;
    }

    public synchronized List<WishHistoryEntry> getHistory() {
        return new ArrayList<>(history);
    }

    public synchronized int getWishesRemaining() {
        return MAX_WISHES - wishesUsed.get();
    }

    private void consumeWishOrThrow(String wishName, String detail) {
        if (wishesUsed.get() >= MAX_WISHES) {
            addHistory(wishName, detail, false, "Than den da het luot uoc!");
            throw new WishForbiddenException("Than den da het luot uoc!");
        }
        wishesUsed.incrementAndGet();
    }

    private void addHistory(String wishName, String detail, boolean accepted, String message) {
        history.add(new WishHistoryEntry(wishName, detail, accepted, message, LocalDateTime.now()));
    }
}
