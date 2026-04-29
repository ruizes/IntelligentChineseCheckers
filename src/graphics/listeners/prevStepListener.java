package graphics.listeners;

import controller.*;
import controller.ChineseCheckers;
import controller.Replay;
import controller.Services;

import java.awt.event.ActionEvent;

class prevStepListener extends ListenerFactory {

    @Override
    public void actionPerformed(ActionEvent arg0) {
        Replay replay = Replay.getInstance();
        if (!replay.isInReplayMode()) {
            Services.msg("No replay loaded!");
            return;
        }

        int currentIndex = replay.getCurrentStepIndex();
        if (currentIndex < 0) {
            Services.msg("Already at the beginning of replay!");
            return;
        }

        Replay.ReplayStep step = replay.getStep(currentIndex);
        if (step == null) {
            return;
        }

        undoStep(step);
        replay.setCurrentStepIndex(currentIndex - 1);
        ChineseCheckers.view.updateReplayInfo();

        if (currentIndex - 1 >= 0) {
            Replay.ReplayStep prevStep = replay.getStep(currentIndex - 1);
            if (prevStep != null) {
                ChineseCheckers.view.showReplayPlayer(prevStep.getPlayer());
            }
        }
    }

    private void undoStep(Replay.ReplayStep step) {
        String piece = step.getPiece();
        int[] from = step.getFrom();
        int[] to = step.getTo();

        Pieces pieces = Pieces.getPieces();
        Diagram diagram = Diagram.getDiagram();

        pieces.moveBackward(piece, to, from);
        ChineseCheckers.view.pieces.move(piece, from);
    }
}
