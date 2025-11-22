package org.example.tara;

/**
 * Yellow box: Reply Sink
 * - Sends replies back to clients.
 * - In Spark, it will likely format the reply as String or write to a sink (socket, Kafka, etc.).
 */
public class ReplySinkLogic {

    public String formatForClient(TaraMessage reply) {
        // Simple string representation; later you can define a protocol.
        return "[instance=" + reply.getInstanceId() + "] " + reply.getPayload();
    }
}
