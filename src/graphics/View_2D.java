package graphics;
/**
 * Class View_2D. Presenting elements in 2 D View.
 *
 * @author Tong
 * @version 3.10 2014.1.10
 */

import controller.*;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class View_2D {

    public static Timer timer;
    public ImageIcon imgBoardToDisplay = new ImageIcon(".\\res\\Board_default.png");
    public JLayeredPane panel = new JLayeredPane();
    public JFrame frame;
    public Menu menu;
    public AudioPlayer audioPlayer;
    public Piece_2D pieces;
    private JLabel lblBoard, lblBar, lblPlayer, lblTime;
    private Counter counter;
    private ImageIcon imgProgressBar = new ImageIcon(".\\res\\ProcessBar.png");

    private JPanel replayPanel;
    private JLabel lblReplayInfo, lblReplayPlayer;
    private JButton btnPlayPause, btnNext, btnPrev, btnReset;
    private JSlider sliderSpeed;
    private ReplayPlayThread replayPlayThread;

    public void init() {
        //init and add components
        audioPlayer = new AudioPlayer();

        lblBoard = new JLabel(imgBoardToDisplay);
        lblBoard.setBounds(0, 20, 1366, 768);

        lblPlayer = new JLabel(new ImageIcon());
        lblPlayer.setBounds(1000, 350, 90, 90);

        counter = new Counter();
        counter.setBounds(1000, 450, 90, 12);

        lblBar = new JLabel(imgProgressBar);
        lblBar.setBounds(1000, 450, 90, 12);

        lblTime = new JLabel();
        lblTime.setForeground(Color.GRAY);
        lblTime.setFont(new Font("Georgia", Font.BOLD, 20));
        lblTime.setBounds(1120, 730, 300, 30);

        panel.add(lblBoard, JLayeredPane.DEFAULT_LAYER);
        panel.add(lblTime, JLayeredPane.MODAL_LAYER);

        pieces = new Piece_2D();

        menu = new Menu();
        menu.setRetractOption(false);
        menu.disableGameProcessStatue();

        frame = new Frame();
        frame.setLayeredPane(panel);
        frame.setJMenuBar(menu);
        frame.setVisible(true);

        imgBoardToDisplay = new ImageIcon(".\\res\\Board_Starry.png");

        TimerThread timerThread = new TimerThread("Timer");
        timerThread.start();
    }

    public void display() {
        panel.add(counter, JLayeredPane.MODAL_LAYER);
        panel.add(lblBar, JLayeredPane.MODAL_LAYER);
        panel.add(lblPlayer, JLayeredPane.MODAL_LAYER);

        setBoardAppearance(imgBoardToDisplay);

        menu.setGameProcessStatue(true);

        audioPlayer.start();
    }

    public void setBoardAppearance(ImageIcon path) {
        lblBoard.setIcon(path);
        panel.repaint();
    }

    public void updateCounter() {
        counter.setSizeOnRemainingSeconds((int) timer.listen());
        panel.repaint();
    }

    public void showCurrentPlayer() {
        lblPlayer.setIcon(new ImageIcon(".\\res\\Player_" + Players.getPlayers().getCurrentPlayer() + ".PNG"));
        panel.repaint();
    }

    class TimerThread extends Thread {
        TimerThread(String name) {
            super(name);
        }

        @Override
        public void run() {
            while (true) {
                lblTime.setText(new SimpleDateFormat("yyyy-MM-dd hh:mm:ss").format(new Date()));
                frame.repaint();
                try {
                    Thread.sleep(0500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public void initReplayControls() {
        replayPanel = new JPanel();
        replayPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));
        replayPanel.setBackground(new Color(50, 50, 50, 200));
        replayPanel.setBounds(50, 20, 700, 50);

        lblReplayInfo = new JLabel("Replay: Step 0/0");
        lblReplayInfo.setForeground(Color.WHITE);
        lblReplayInfo.setFont(new Font("Georgia", Font.BOLD, 14));

        lblReplayPlayer = new JLabel(new ImageIcon());
        lblReplayPlayer.setBounds(0, 0, 30, 30);

        btnPrev = new JButton("<<");
        btnPrev.setToolTipText("Previous Step (F7)");
        btnPrev.addActionListener(e -> executePrevStep());

        btnPlayPause = new JButton("Play");
        btnPlayPause.setToolTipText("Play/Pause (F5)");
        btnPlayPause.addActionListener(e -> togglePlayPause());

        btnNext = new JButton(">>");
        btnNext.setToolTipText("Next Step (F6)");
        btnNext.addActionListener(e -> executeNextStep());

        btnReset = new JButton("Reset");
        btnReset.setToolTipText("Reset to Beginning (F8)");
        btnReset.addActionListener(e -> executeReset());

        JLabel lblSpeed = new JLabel("Speed:");
        lblSpeed.setForeground(Color.WHITE);

        sliderSpeed = new JSlider(JSlider.HORIZONTAL, 200, 2000, 1000);
        sliderSpeed.setMajorTickSpacing(600);
        sliderSpeed.setMinorTickSpacing(200);
        sliderSpeed.setPaintTicks(true);
        sliderSpeed.setPaintLabels(true);
        sliderSpeed.setBackground(new Color(50, 50, 50, 200));
        sliderSpeed.setForeground(Color.WHITE);
        sliderSpeed.addChangeListener(e -> {
            int speed = 2200 - sliderSpeed.getValue();
            Replay.getInstance().setPlaySpeed(speed);
        });

        replayPanel.add(lblReplayInfo);
        replayPanel.add(btnPrev);
        replayPanel.add(btnPlayPause);
        replayPanel.add(btnNext);
        replayPanel.add(btnReset);
        replayPanel.add(lblSpeed);
        replayPanel.add(sliderSpeed);

        panel.add(replayPanel, JLayeredPane.PALETTE_LAYER);
        replayPanel.setVisible(false);
    }

    public void showReplayControls() {
        if (replayPanel == null) {
            initReplayControls();
        }
        replayPanel.setVisible(true);
        panel.repaint();
    }

    public void hideReplayControls() {
        if (replayPanel != null) {
            replayPanel.setVisible(false);
        }
        if (replayPlayThread != null) {
            replayPlayThread.stopPlay();
        }
        panel.repaint();
    }

    public void updateReplayInfo() {
        Replay replay = Replay.getInstance();
        int current = replay.getCurrentStepIndex() + 1;
        int total = replay.getTotalSteps();

        if (lblReplayInfo != null) {
            lblReplayInfo.setText("Replay: Step " + current + "/" + total);
        }

        if (btnPlayPause != null) {
            btnPlayPause.setText(replay.isPlaying() ? "Pause" : "Play");
        }

        panel.repaint();
    }

    public void showReplayPlayer(char player) {
        if (lblPlayer != null) {
            lblPlayer.setIcon(new ImageIcon(".\\res\\Player_" + player + ".PNG"));
            panel.repaint();
        }
    }

    private void executeNextStep() {
        Replay replay = Replay.getInstance();
        if (!replay.isInReplayMode()) {
            return;
        }

        int nextIndex = replay.getCurrentStepIndex() + 1;
        if (nextIndex >= replay.getTotalSteps()) {
            replay.setPlaying(false);
            updateReplayInfo();
            return;
        }

        Replay.ReplayStep step = replay.getStep(nextIndex);
        if (step == null) {
            return;
        }

        executeStep(step);
        replay.setCurrentStepIndex(nextIndex);
        updateReplayInfo();
    }

    private void executePrevStep() {
        Replay replay = Replay.getInstance();
        if (!replay.isInReplayMode()) {
            return;
        }

        int currentIndex = replay.getCurrentStepIndex();
        if (currentIndex < 0) {
            return;
        }

        Replay.ReplayStep step = replay.getStep(currentIndex);
        if (step == null) {
            return;
        }

        undoStep(step);
        replay.setCurrentStepIndex(currentIndex - 1);
        updateReplayInfo();

        if (currentIndex - 1 >= 0) {
            Replay.ReplayStep prevStep = replay.getStep(currentIndex - 1);
            if (prevStep != null) {
                showReplayPlayer(prevStep.getPlayer());
            }
        }
    }

    private void executeReset() {
        Replay replay = Replay.getInstance();
        if (!replay.isInReplayMode()) {
            return;
        }

        replay.setPlaying(false);
        if (replayPlayThread != null) {
            replayPlayThread.stopPlay();
        }
        replay.setCurrentStepIndex(-1);

        Diagram.getDiagram().init();
        Players players = Players.getPlayers();
        int numOfPlayers = players.getNumOfPlayers();

        players.init(numOfPlayers);
        Pieces.getPieces().init();

        updateReplayInfo();
    }

    private void togglePlayPause() {
        Replay replay = Replay.getInstance();
        if (!replay.isInReplayMode()) {
            return;
        }

        if (replay.isPlaying()) {
            replay.setPlaying(false);
            if (replayPlayThread != null) {
                replayPlayThread.stopPlay();
            }
        } else {
            if (replay.getCurrentStepIndex() >= replay.getTotalSteps() - 1) {
                executeReset();
            }
            replay.setPlaying(true);
            replayPlayThread = new ReplayPlayThread();
            replayPlayThread.start();
        }
        updateReplayInfo();
    }

    private void executeStep(Replay.ReplayStep step) {
        String piece = step.getPiece();
        int[] from = step.getFrom();
        int[] to = step.getTo();

        Pieces pieces = Pieces.getPieces();

        pieces.moveAward(piece, from, to);
        this.pieces.move(piece, to);
        showReplayPlayer(step.getPlayer());
    }

    private void undoStep(Replay.ReplayStep step) {
        String piece = step.getPiece();
        int[] from = step.getFrom();
        int[] to = step.getTo();

        Pieces pieces = Pieces.getPieces();

        pieces.moveBackward(piece, to, from);
        this.pieces.move(piece, from);
    }

    class ReplayPlayThread extends Thread {
        private volatile boolean running = true;

        public void stopPlay() {
            running = false;
        }

        @Override
        public void run() {
            Replay replay = Replay.getInstance();
            while (running && replay.isPlaying()) {
                int nextIndex = replay.getCurrentStepIndex() + 1;
                if (nextIndex >= replay.getTotalSteps()) {
                    replay.setPlaying(false);
                    running = false;
                    SwingUtilities.invokeLater(() -> updateReplayInfo());
                    break;
                }

                Replay.ReplayStep step = replay.getStep(nextIndex);
                if (step == null) {
                    running = false;
                    break;
                }

                SwingUtilities.invokeLater(() -> {
                    executeStep(step);
                    replay.setCurrentStepIndex(nextIndex);
                    updateReplayInfo();
                });

                try {
                    Thread.sleep(replay.getPlaySpeed());
                } catch (InterruptedException e) {
                    running = false;
                }
            }
        }
    }

}
