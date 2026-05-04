package io.github.cdp122.app_horario.data.remote.model;

import com.google.gson.annotations.SerializedName;

public class SyncChange {
    @SerializedName("id")
    private String id;
    
    @SerializedName("action")
    private String action; // CREATE, UPDATE, DELETE
    
    @SerializedName("type")
    private String type; // HORARIO, HORA
    
    @SerializedName("data")
    private Object data;

    public SyncChange(String id, String action, String type, Object data) {
        this.id = id;
        this.action = action;
        this.type = type;
        this.data = data;
    }

    public String getId() { return id; }
    public String getAction() { return action; }
    public String getType() { return type; }
    public Object getData() { return data; }
}