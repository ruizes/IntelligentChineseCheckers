package controller;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Replay {
    private static final String VERSION = "1.0";
    private static Replay instance = new Replay();
    private List<ReplayStep> steps = new ArrayList<>();
    private int currentStepIndex = -1;
    private boolean isInReplayMode = false;
    private boolean isPlaying = false;
    private int playSpeed = 1000;
    private int numOfPlayers = 2;
    private String createTime = "";

    private Replay() {
    }

    public static Replay getInstance() {
        return instance;
    }

    public static class ReplayStep implements Serializable {
        private int stepNumber;
        private String piece;
        private int fromI;
        private int fromJ;
        private int toI;
        private int toJ;
        private char player;

        public ReplayStep(int stepNumber, String piece, int[] from, int[] to, char player) {
            this.stepNumber = stepNumber;
            this.piece = piece;
            this.fromI = from[0];
            this.fromJ = from[1];
            this.toI = to[0];
            this.toJ = to[1];
            this.player = player;
        }

        public int getStepNumber() {
            return stepNumber;
        }

        public String getPiece() {
            return piece;
        }

        public int[] getFrom() {
            return new int[]{fromI, fromJ};
        }

        public int[] getTo() {
            return new int[]{toI, toJ};
        }

        public char getPlayer() {
            return player;
        }

        public String serialize() {
            return stepNumber + "," + piece.trim() + "," + fromI + "," + fromJ + "," + toI + "," + toJ + "," + player;
        }

        public static ReplayStep deserialize(String line) {
            String[] parts = line.split(",");
            int stepNumber = Integer.parseInt(parts[0]);
            String piece = parts[1] + "  ";
            int fromI = Integer.parseInt(parts[2]);
            int fromJ = Integer.parseInt(parts[3]);
            int toI = Integer.parseInt(parts[4]);
            int toJ = Integer.parseInt(parts[5]);
            char player = parts[6].charAt(0);
            return new ReplayStep(stepNumber, piece, new int[]{fromI, fromJ}, new int[]{toI, toJ}, player);
        }
    }

    public void addStep(String piece, int[] from, int[] to, char player) {
        int stepNumber = steps.size() + 1;
        steps.add(new ReplayStep(stepNumber, piece, from, to, player));
    }

    public List<ReplayStep> getSteps() {
        return steps;
    }

    public ReplayStep getStep(int index) {
        if (index >= 0 && index < steps.size()) {
            return steps.get(index);
        }
        return null;
    }

    public int getTotalSteps() {
        return steps.size();
    }

    public int getCurrentStepIndex() {
        return currentStepIndex;
    }

    public void setCurrentStepIndex(int index) {
        this.currentStepIndex = index;
    }

    public boolean isInReplayMode() {
        return isInReplayMode;
    }

    public void setInReplayMode(boolean inReplayMode) {
        isInReplayMode = inReplayMode;
    }

    public boolean isPlaying() {
        return isPlaying;
    }

    public void setPlaying(boolean playing) {
        isPlaying = playing;
    }

    public int getPlaySpeed() {
        return playSpeed;
    }

    public void setPlaySpeed(int playSpeed) {
        this.playSpeed = playSpeed;
    }

    public int getNumOfPlayers() {
        return numOfPlayers;
    }

    public void setNumOfPlayers(int numOfPlayers) {
        this.numOfPlayers = numOfPlayers;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public void clear() {
        steps.clear();
        currentStepIndex = -1;
        isInReplayMode = false;
        isPlaying = false;
        numOfPlayers = 2;
        createTime = "";
    }

    public void removeLastSteps(int count) {
        if (count <= 0 || steps.isEmpty()) {
            return;
        }
        int stepsToRemove = Math.min(count, steps.size());
        for (int i = 0; i < stepsToRemove; i++) {
            steps.remove(steps.size() - 1);
        }
        if (currentStepIndex >= steps.size()) {
            currentStepIndex = steps.size() - 1;
        }
    }

    public boolean saveToFile(File file) {
        return saveToFileWithError(file) == null;
    }

    public String saveToFileWithError(File file) {
        try {
            if (file.exists()) {
                if (!file.delete()) {
                    return "Cannot overwrite existing file: " + file.getAbsolutePath();
                }
            }

            try (PrintWriter writer = new PrintWriter(file)) {
                writer.println("VERSION:" + VERSION);
                writer.println("PLAYERS:" + Players.getPlayers().getNumOfPlayers());
                writer.println("CREATED:" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                writer.println("---MOVES---");
                for (ReplayStep step : steps) {
                    writer.println(step.serialize());
                }
                writer.flush();
                return null;
            }
        } catch (SecurityException e) {
            return "Permission denied: " + e.getMessage();
        } catch (FileNotFoundException e) {
            return "File not found or cannot create: " + e.getMessage();
        } catch (Exception e) {
            return "Error: " + e.getClass().getSimpleName() + " - " + e.getMessage();
        }
    }

    public boolean loadFromFile(File file) {
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            clear();
            String line;
            boolean inMovesSection = false;

            while ((line = reader.readLine()) != null) {
                if (line.startsWith("VERSION:")) {
                    continue;
                } else if (line.startsWith("PLAYERS:")) {
                    numOfPlayers = Integer.parseInt(line.substring(8));
                } else if (line.startsWith("CREATED:")) {
                    createTime = line.substring(8);
                } else if (line.equals("---MOVES---")) {
                    inMovesSection = true;
                } else if (inMovesSection && !line.trim().isEmpty()) {
                    steps.add(ReplayStep.deserialize(line));
                }
            }
            currentStepIndex = -1;
            return true;
        } catch (IOException | NumberFormatException e) {
            return false;
        }
    }

    public void initFromCurrentGame() {
        clear();
        Trace trace = Trace.getTrace();
        int totalSteps = trace.getStep() - 1;
        Players players = Players.getPlayers();

        for (int i = 1; i <= totalSteps; i++) {
            String piece = trace.getPieceAtStep(i);
            if (piece == null) continue;

            int[] from = trace.getPrevPosAtStep(i);
            int[] to = trace.getPostPosAtStep(i);

            if (from == null || to == null) continue;

            char player = piece.charAt(0);
            addStep(piece, from, to, player);
        }

        numOfPlayers = players.getNumOfPlayers();
    }
}
