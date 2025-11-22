package org.example.tara;

/**
 * Yellow box: Committer
 * - Tracks which value has been committed.
 * - When enough conditions are met, emits a COMMIT message.
 */
public class CommitterLogic {

    // TODO: add committer state (e.g. accepted ballots, quorum info)

    public TaraMessage onMessage(TaraMessage msg) {
        // TODO: real commit rules
        // For now, just mark as COMMIT.
        return new TaraMessage(
                msg.getInstanceId(),
                "COMMIT",
                msg.getPayload()
        );
    }
}
