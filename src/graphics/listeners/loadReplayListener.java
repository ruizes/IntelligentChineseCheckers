package graphics.listeners;

import controller.*;
import controller.ChineseCheckers;
import controller.Replay;
import controller.Services;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.event.ActionEvent;
import java.io.File;

class loadReplayListener extends ListenerFactory {

    @Override
    public void actionPerformed(ActionEvent arg0) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Load Replay");
        chooser.setFileFilter(new FileNameExtensionFilter("Chinese Checkers Replay (*.ccr)", "ccr"));

        int result = chooser.showOpenDialog(null);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (file == null) {
            return;
        }

        Replay replay = Replay.getInstance();
        if (!replay.loadFromFile(file)) {
            Services.msg("Failed to load replay! Invalid file format.");
            return;
        }

        if (replay.getTotalSteps() == 0) {
            Services.msg("Replay file is empty!");
            return;
        }

        int numOfPlayers = replay.getNumOfPlayers();

        Diagram.getDiagram().init();
        Players players = Players.getPlayers();
        players.setNumOfPlayers(numOfPlayers);

        players.init(numOfPlayers);
        Pieces.getPieces().init();

        replay.setInReplayMode(true);
        replay.setCurrentStepIndex(-1);
        replay.setPlaying(false);

        ChineseCheckers.view.showReplayControls();
        ChineseCheckers.view.updateReplayInfo();

        Services.msg("Replay loaded successfully! Total steps: " + replay.getTotalSteps());
    }
}
