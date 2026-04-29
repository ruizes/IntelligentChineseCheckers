package graphics.listeners;

import controller.*;
import controller.ChineseCheckers;
import controller.Replay;
import controller.Services;

import java.awt.event.ActionEvent;

class nextStepListener extends ListenerFactory {

    @Override
    public void actionPerformed(ActionEvent arg0) {
        Replay replay = Replay.getInstance();
        if (!replay.isInReplayMode()) {
            Services.msg("No replay loaded!");
            return;
        }

        int nextIndex = replay.getCurrentStepIndex() + 1;
        if (nextIndex >= replay.getTotalSteps()) {
            Services.msg("Already at the end of replay!");
            return;
        }

        Replay.ReplayStep step = replay.getStep(nextIndex);
        if (step == null) {
            return;
        }

        executeStep(step);
        replay.setCurrentStepIndex(nextIndex);
        ChineseCheckers.view.updateReplayInfo();
    }

    private void executeStep(Replay.ReplayStep step) {
        String piece = step.getPiece();
        int[] from = step.getFrom();
        int[] to = step.getTo();

        Pieces pieces = Pieces.getPieces();
        Diagram diagram = Diagram.getDiagram();

        pieces.moveAward(piece, from, to);
        ChineseCheckers.view.pieces.move(piece, to);
        ChineseCheckers.view.showReplayPlayer(step.getPlayer());
    }
}
