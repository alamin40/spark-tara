package org.example.tara;

/**
 * Yellow box: Executor
 * - Applies committed commands to the service state machine.
 * - Produces a reply/result for the client.
 */
public class ExecutorLogic {

    // TODO: add service state here (e.g. key-value store)

    public TaraMessage onMessage(TaraMessage msg) {
        // TODO: execute the command on state machine
        // For now: echo payload back in a REPLY.
        String result = "Executed: " + msg.getPayload();
        return new TaraMessage(
                msg.getInstanceId(),
                "REPLY",
                result
        );
    }
}
