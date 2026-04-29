package graphics.listeners;

import controller.Replay;
import controller.Services;

import java.awt.event.ActionEvent;

class playReplayListener extends ListenerFactory {

    @Override
    public void actionPerformed(ActionEvent arg0) {
        Replay replay = Replay.getInstance();
        if (!replay.isInReplayMode()) {
            Services.msg("No replay loaded!");
            return;
        }

        if (replay.isPlaying()) {
            replay.setPlaying(false);
            Services.msg("Replay paused.");
        } else {
            if (replay.getCurrentStepIndex() >= replay.getTotalSteps() - 1) {
                replay.setCurrentStepIndex(-1);
            }
            replay.setPlaying(true);
            Services.msg("Replay playing...");
        }
    }
}
