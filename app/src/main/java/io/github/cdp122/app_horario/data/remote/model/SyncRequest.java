package io.github.cdp122.app_horario.data.remote.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class SyncRequest {
    @SerializedName("changes")
    private List<SyncChange> changes;

    public SyncRequest(List<SyncChange> changes) {
        this.changes = changes;
    }

    public List<SyncChange> getChanges() { return changes; }
}