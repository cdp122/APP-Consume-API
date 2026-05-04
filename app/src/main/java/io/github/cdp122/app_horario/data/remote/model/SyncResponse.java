package io.github.cdp122.app_horario.data.remote.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class SyncResponse {
    @SerializedName("errors")
    private List<SyncError> errors;

    public List<SyncError> getErrors() { return errors; }

    public static class SyncError {
        @SerializedName("id")
        private String id;
        @SerializedName("message")
        private String message;

        public String getId() { return id; }
        public String getMessage() { return message; }
    }
}