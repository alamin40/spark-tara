package org.example.tara;

import java.io.Serializable;

/**
 * Basic message type for TARA on Spark.
 * Later we will add more fields (instance id, ballot, etc.).
 */
public class TaraMessage implements Serializable {

    private String instanceId;  // which consensus instance
    private String type;        // e.g. "REQUEST", "PROPOSE", "COMMIT", "REPLY"
    private String payload;     // command or other data

    // Empty constructor is required by Spark Encoders.bean(...)
    public TaraMessage() {}

    public TaraMessage(String instanceId, String type, String payload) {
        this.instanceId = instanceId;
        this.type = type;
        this.payload = payload;
    }

    public String getInstanceId() {
        return instanceId;
    }

    public void setInstanceId(String instanceId) {
        this.instanceId = instanceId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    /**
     * Small helper: convert a raw text line into a TaraMessage.
     * For now we use a very simple format: "instanceId|type|payload"
     */
    public static TaraMessage fromRawString(String line) {
        if (line == null || line.isBlank()) {
            return new TaraMessage("unknown", "UNKNOWN", "");
        }

        // Split by comma instead of '|'
        String[] parts = line.split(",", 3);

        String inst = parts.length > 0 ? parts[0].trim() : "default";
        String t    = parts.length > 1 ? parts[1].trim() : "REQUEST";
        String p    = parts.length > 2 ? parts[2].trim() : "";

        return new TaraMessage(inst, t, p);
    }


    @Override
    public String toString() {
        return "TaraMessage{" +
                "instanceId='" + instanceId + '\'' +
                ", type='" + type + '\'' +
                ", payload='" + payload + '\'' +
                '}';
    }
}
