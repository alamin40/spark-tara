package org.example.tara;

/**
 * Yellow box: Request Source
 * - Takes client commands and turns them into initial TaraMessage objects.
 * - In Spark this will probably run inside a map() or flatMap() step.
 */
public class RequestSourceLogic {

    public TaraMessage toRequest(String rawCommand) {
        // TODO: build a proper TaraMessage for a new client command
        // For now, just wrap the raw command.
        return new TaraMessage("instance-1", "REQUEST", rawCommand);
    }
}
