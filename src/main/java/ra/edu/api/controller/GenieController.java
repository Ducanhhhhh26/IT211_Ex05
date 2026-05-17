package ra.edu.api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ra.edu.api.dto.CreateItemWishRequest;
import ra.edu.api.dto.UpdateStatusWishRequest;
import ra.edu.api.model.WishHistoryEntry;
import ra.edu.api.model.WishItem;
import ra.edu.api.service.GenieService;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/genie")
public class GenieController {
    private final GenieService genieService;

    public GenieController(GenieService genieService) {
        this.genieService = genieService;
    }

    @PostMapping("/wishes/items")
    public ResponseEntity<Map<String, Object>> createItem(@RequestBody CreateItemWishRequest request) {
        WishItem item = genieService.createItem(request == null ? null : request.getName());
        return ResponseEntity.ok(response("CREATE_ITEM", "Da thuc hien dieu uoc tao item.", item));
    }

    @PatchMapping("/wishes/items/{id}/status")
    public ResponseEntity<Map<String, Object>> updateStatus(@PathVariable Long id,
                                                            @RequestBody UpdateStatusWishRequest request) {
        WishItem item = genieService.updateStatus(id, request == null ? null : request.getStatus());
        return ResponseEntity.ok(response("UPDATE_STATUS", "Da thuc hien dieu uoc cap nhat trang thai.", item));
    }

    @GetMapping("/wishes/fortunes/random")
    public ResponseEntity<Map<String, Object>> randomFortune() {
        String fortune = genieService.randomAdvice();
        Map<String, String> data = new LinkedHashMap<>();
        data.put("fortune", fortune);
        return ResponseEntity.ok(response("RANDOM_ADVICE", "Da nhan thong diep ngau nhien.", data));
    }

    @GetMapping("/wishes/history")
    public ResponseEntity<Map<String, Object>> history() {
        List<WishHistoryEntry> history = genieService.getHistory();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("remainingWishes", genieService.getWishesRemaining());
        body.put("totalHistoryRecords", history.size());
        body.put("history", history);
        return ResponseEntity.ok(body);
    }

    private Map<String, Object> response(String wishType, String message, Object data) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("wishType", wishType);
        body.put("message", message);
        body.put("remainingWishes", genieService.getWishesRemaining());
        body.put("data", data);
        return body;
    }
}
