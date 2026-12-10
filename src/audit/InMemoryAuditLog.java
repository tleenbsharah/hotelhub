package audit;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class InMemoryAuditLog implements AuditLog {

    private final Clock clock;
    private final List<String> entries = new ArrayList<>();

    public InMemoryAuditLog(Clock clock) {
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public void record(String message) {
        entries.add("[" + LocalDateTime.now(clock).withNano(0) + "] " + message);
    }

    @Override
    public List<String> entries() {
        return Collections.unmodifiableList(entries);
    }
}
