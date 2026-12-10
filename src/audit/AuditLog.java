package audit;

import java.util.List;

public interface AuditLog {
    void record(String message);
    List<String> entries();
}
