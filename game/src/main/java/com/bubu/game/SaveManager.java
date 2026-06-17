package com.bubu.game;

import java.io.*;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SaveManager {
    private static final Logger logger = Logger.getLogger(SaveManager.class.getName());
    private static final String SAVE_DIR = System.getProperty("user.home") + File.separator + ".bubu_match3";
    private static final String SAVE_FILE = SAVE_DIR + File.separator + "save.properties";

    public static boolean hasSave() {
        File file = new File(SAVE_FILE);
        return file.exists() && file.length() > 0;
    }

    public static boolean save(int score, int movesLeft, GameState state, Block[][] blocks) {
        File dir = new File(SAVE_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        Properties props = new Properties();
        props.setProperty("score", String.valueOf(score));
        props.setProperty("movesLeft", String.valueOf(movesLeft));
        props.setProperty("gameState", state.name());

        StringBuilder boardData = new StringBuilder();
        for (int row = 0; row < GameBoard.ROWS; row++) {
            StringBuilder rowData = new StringBuilder();
            for (int col = 0; col < GameBoard.COLS; col++) {
                if (col > 0)
                    rowData.append(",");
                if (blocks[row][col] != null) {
                    rowData.append(blocks[row][col].getType().name());
                } else {
                    rowData.append("EMPTY");
                }
            }
            if (row > 0)
                boardData.append(";");
            boardData.append(rowData);
        }
        props.setProperty("board", boardData.toString());

        try (FileOutputStream fos = new FileOutputStream(SAVE_FILE)) {
            props.store(fos, "BuBu Match3 Save");
            logger.info("游戏存档成功");
            return true;
        } catch (IOException e) {
            logger.log(Level.WARNING, "存档失败: " + e.getMessage(), e);
            return false;
        }
    }

    public static SaveData load() {
        if (!hasSave())
            return null;

        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(SAVE_FILE)) {
            props.load(fis);
        } catch (IOException e) {
            logger.log(Level.WARNING, "读档失败: " + e.getMessage(), e);
            return null;
        }

        try {
            int score = Integer.parseInt(props.getProperty("score", "0"));
            int movesLeft = Integer.parseInt(props.getProperty("movesLeft", "0"));
            GameState state = GameState.valueOf(props.getProperty("gameState", "PLAYING"));

            String boardStr = props.getProperty("board", "");
            BlockType[][] boardTypes = new BlockType[GameBoard.ROWS][GameBoard.COLS];
            String[] rows = boardStr.split(";");
            for (int row = 0; row < Math.min(rows.length, GameBoard.ROWS); row++) {
                String[] cols = rows[row].split(",");
                for (int col = 0; col < Math.min(cols.length, GameBoard.COLS); col++) {
                    if (!cols[col].equals("EMPTY")) {
                        boardTypes[row][col] = BlockType.valueOf(cols[col]);
                    }
                }
            }

            logger.info("读档成功");
            return new SaveData(score, movesLeft, state, boardTypes);
        } catch (Exception e) {
            logger.log(Level.WARNING, "存档数据损坏: " + e.getMessage(), e);
            return null;
        }
    }

    public static void deleteSave() {
        File file = new File(SAVE_FILE);
        if (file.exists()) {
            file.delete();
            logger.info("存档已删除");
        }
    }

    public static class SaveData {
        public final int score;
        public final int movesLeft;
        public final GameState state;
        public final BlockType[][] boardTypes;

        public SaveData(int score, int movesLeft, GameState state, BlockType[][] boardTypes) {
            this.score = score;
            this.movesLeft = movesLeft;
            this.state = state;
            this.boardTypes = boardTypes;
        }
    }
}
