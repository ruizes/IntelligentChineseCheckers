package graphics.listeners;

import controller.*;
import controller.ChineseCheckers;
import controller.Replay;
import controller.Services;

import java.awt.event.ActionEvent;

class resetReplayListener extends ListenerFactory {

    @Override
    public void actionPerformed(ActionEvent arg0) {
        Replay replay = Replay.getInstance();
        if (!replay.isInReplayMode()) {
            Services.msg("No replay loaded!");
            return;
        }

        replay.setPlaying(false);
        replay.setCurrentStepIndex(-1);

        Diagram.getDiagram().init();
        Players players = Players.getPlayers();
        int numOfPlayers = players.getNumOfPlayers();

        players.init(numOfPlayers);
        Pieces.getPieces().init();

        ChineseCheckers.view.updateReplayInfo();
        Services.msg("Replay reset to beginning.");
    }
}
