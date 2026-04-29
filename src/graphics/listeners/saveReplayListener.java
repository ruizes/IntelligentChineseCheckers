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

        if (file.exists()) {
            int confirm = JOptionPane.showConfirmDialog(null,
                    "File already exists. Do you want to overwrite it?",
                    "Confirm Overwrite",
                    JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
        }

        Replay replay = Replay.getInstance();
        
        if (replay.getTotalSteps() == 0) {
            replay.initFromCurrentGame();
        }

        int stepCount = replay.getTotalSteps();
        if (stepCount == 0) {
            Trace trace = Trace.getTrace();
            int traceSteps = trace.getStep() - 1;
            if (traceSteps <= 0) {
                Services.msg("No moves to save! Please make at least one move first.");
            } else {
                Services.msg("No moves to save! Trace has " + traceSteps + " steps but failed to sync.");
            }
            return;
        }

        try {
            File parentDir = file.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                if (!parentDir.mkdirs()) {
                    Services.msg("Failed to create directory: " + parentDir.getAbsolutePath());
                    return;
                }
            }

            String error = replay.saveToFileWithError(file);
            if (error == null) {
                Services.msg("Replay saved successfully!\nFile: " + file.getAbsolutePath() + "\nTotal moves: " + stepCount);
            } else {
                Services.msg("Failed to save replay:\n" + error);
            }
        } catch (SecurityException e) {
            Services.msg("Permission denied: Cannot write to " + file.getAbsolutePath());
        } catch (Exception e) {
            Services.msg("Failed to save replay: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }
}
