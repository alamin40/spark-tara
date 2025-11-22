package org.example.tara;

/**
 * Yellow box: Proposer
 * - Holds proposer state (ballot, value, etc.)
 * - Given an incoming TaraMessage, decides what to propose next.
 *
 * Later you will copy the algorithm from the old Heron Proposer here.
 */
public class ProposerLogic {

    // TODO: add fields for proposer state (ballot, etc.)

    public TaraMessage onMessage(TaraMessage msg) {
        // TODO: real proposer logic
        // For now, just mark the message as "PROPOSED"
        return new TaraMessage(
                msg.getInstanceId(),
                "PROPOSED",
                msg.getPayload()
        );
    }
}
