package graphics.listeners;

import controller.*;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.event.ActionEvent;
import java.io.File;

class saveReplayListener extends ListenerFactory {

    @Override
    public void actionPerformed(ActionEvent arg0) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Replay");
        chooser.setFileFilter(new FileNameExtensionFilter("Chinese Checkers Replay (*.ccr)", "ccr"));
        chooser.setSelectedFile(new File("replay.ccr"));

        int result = chooser.showSaveDialog(null);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (file == null) {
            return;
        }

        if (!file.getName().toLowerCase().endsWith(".ccr")) {
            file = new File(file.getAbsolutePath() + ".ccr");
        }

        Replay replay = Replay.getInstance();
        
        if (replay.getTotalSteps() == 0) {
            replay.initFromCurrentGame();
        }

        if (replay.getTotalSteps() == 0) {
            Services.msg("No moves to save! Please make at least one move first.");
            return;
        }

        try {
            if (replay.saveToFile(file)) {
                Services.msg("Replay saved successfully! Total moves: " + replay.getTotalSteps());
            } else {
                Services.msg("Failed to save replay: Cannot write to file.");
            }
        } catch (Exception e) {
            Services.msg("Failed to save replay: " + e.getMessage());
        }
    }
}
