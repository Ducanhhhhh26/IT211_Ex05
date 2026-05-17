package ra.edu.api.model;

import lombok.Getter;
import lombok.Setter;

@Getter
public class WishItem {
    private final Long id;
    private final String name;
    @Setter
    private String status;

    public WishItem(Long id, String name, String status) {
        this.id = id;
        this.name = name;
        this.status = status;
    }

}
