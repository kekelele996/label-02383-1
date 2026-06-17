package com.bubu.game;

import java.io.*;
import java.util.Properties;
import java.util.logging.Logger;

public class GameSave {
    private static final Logger logger = Logger.getLogger(GameSave.class.getName());
    private static final String SAVE_DIR = System.getProperty("user.home") + File.separator + ".bubu_game";
    private static final String SAVE_FILE = "savegame.dat";

    private int score;
    private int movesLeft;
    private String boardState;
    private long saveTime;

    public GameSave() {
    }

    public GameSave(int score, int movesLeft, String boardState) {
        this.score = score;
        this.movesLeft = movesLeft;
        this.boardState = boardState;
        this.saveTime = System.currentTimeMillis();
    }

    public int getScore() {
        return score;
    }

    public int getMovesLeft() {
        return movesLeft;
    }

    public String getBoardState() {
        return boardState;
    }

    public long getSaveTime() {
        return saveTime;
    }

    public boolean save() {
        try {
            File dir = new File(SAVE_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            Properties props = new Properties();
            props.setProperty("score", String.valueOf(score));
            props.setProperty("movesLeft", String.valueOf(movesLeft));
            props.setProperty("boardState", boardState);
            props.setProperty("saveTime", String.valueOf(saveTime));

            File saveFile = new File(SAVE_DIR, SAVE_FILE);
            try (FileOutputStream fos = new FileOutputStream(saveFile)) {
                props.store(fos, "BuBu Game Save File");
            }

            logger.info("游戏存档成功: " + saveFile.getAbsolutePath());
            return true;
        } catch (IOException e) {
            logger.severe("存档失败: " + e.getMessage());
            return false;
        }
    }

    public static GameSave load() {
        File saveFile = new File(SAVE_DIR, SAVE_FILE);
        if (!saveFile.exists()) {
            logger.info("没有找到存档文件");
            return null;
        }

        try {
            Properties props = new Properties();
            try (FileInputStream fis = new FileInputStream(saveFile)) {
                props.load(fis);
            }

            GameSave save = new GameSave();
            save.score = Integer.parseInt(props.getProperty("score", "0"));
            save.movesLeft = Integer.parseInt(props.getProperty("movesLeft", "0"));
            save.boardState = props.getProperty("boardState", "");
            save.saveTime = Long.parseLong(props.getProperty("saveTime", "0"));

            logger.info("读取存档成功: 分数=" + save.score + ", 步数=" + save.movesLeft);
            return save;
        } catch (IOException | NumberFormatException e) {
            logger.severe("读取存档失败: " + e.getMessage());
            return null;
        }
    }

    public static boolean hasSave() {
        File saveFile = new File(SAVE_DIR, SAVE_FILE);
        return saveFile.exists();
    }

    public static void deleteSave() {
        File saveFile = new File(SAVE_DIR, SAVE_FILE);
        if (saveFile.exists()) {
            saveFile.delete();
            logger.info("存档已删除");
        }
    }

    public static String serializeBoard(GameBoard board) {
        StringBuilder sb = new StringBuilder();
        for (int row = 0; row < GameBoard.ROWS; row++) {
            for (int col = 0; col < GameBoard.COLS; col++) {
                Block block = board.getBlock(row, col);
                if (block != null) {
                    sb.append(block.getType().ordinal());
                } else {
                    sb.append("-1");
                }
                sb.append(",");
            }
        }
        return sb.toString();
    }

    public static BlockType[][] deserializeBoard(String boardState) {
        if (boardState == null || boardState.isEmpty()) {
            return null;
        }

        String[] parts = boardState.split(",");
        if (parts.length != GameBoard.ROWS * GameBoard.COLS) {
            return null;
        }

        BlockType[][] result = new BlockType[GameBoard.ROWS][GameBoard.COLS];
        int index = 0;
        for (int row = 0; row < GameBoard.ROWS; row++) {
            for (int col = 0; col < GameBoard.COLS; col++) {
                int ordinal = Integer.parseInt(parts[index]);
                if (ordinal >= 0 && ordinal < BlockType.values().length) {
                    result[row][col] = BlockType.values()[ordinal];
                } else {
                    result[row][col] = null;
                }
                index++;
            }
        }
        return result;
    }
}
