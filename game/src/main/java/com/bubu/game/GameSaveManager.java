package com.bubu.game;

import java.io.*;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class GameSaveManager {
    private static final Logger logger = Logger.getLogger(GameSaveManager.class.getName());
    private static final String SAVE_FILE_NAME = ".bubu_match3_save.dat";
    private static final String SCORE_KEY = "score";
    private static final String MOVES_LEFT_KEY = "movesLeft";
    private static final String BOARD_KEY = "board";
    private static final String GAME_STATE_KEY = "gameState";

    private final File saveFile;

    public GameSaveManager() {
        String userHome = System.getProperty("user.home");
        this.saveFile = new File(userHome, SAVE_FILE_NAME);
    }

    public boolean hasSave() {
        return saveFile.exists() && saveFile.isFile();
    }

    public boolean saveGame(int score, int movesLeft, GameBoard board, GameState state) {
        if (state != GameState.PLAYING) {
            deleteSave();
            return false;
        }

        Properties props = new Properties();
        props.setProperty(SCORE_KEY, String.valueOf(score));
        props.setProperty(MOVES_LEFT_KEY, String.valueOf(movesLeft));
        props.setProperty(GAME_STATE_KEY, state.name());
        props.setProperty(BOARD_KEY, serializeBoard(board));

        try (FileOutputStream fos = new FileOutputStream(saveFile)) {
            props.store(fos, "BuBu Match3 Game Save");
            logger.info("游戏已保存到: " + saveFile.getAbsolutePath());
            return true;
        } catch (IOException e) {
            logger.log(Level.SEVERE, "保存游戏失败", e);
            return false;
        }
    }

    public GameSaveData loadGame() {
        if (!hasSave()) {
            return null;
        }

        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(saveFile)) {
            props.load(fis);

            int score = Integer.parseInt(props.getProperty(SCORE_KEY, "0"));
            int movesLeft = Integer.parseInt(props.getProperty(MOVES_LEFT_KEY, "20"));
            GameState state = GameState.valueOf(props.getProperty(GAME_STATE_KEY, "PLAYING"));
            BlockType[][] boardData = deserializeBoard(props.getProperty(BOARD_KEY, ""));

            if (boardData == null) {
                logger.warning("棋盘数据无效，删除存档");
                deleteSave();
                return null;
            }

            logger.info("成功读取存档: 分数=" + score + ", 剩余步数=" + movesLeft);
            return new GameSaveData(score, movesLeft, boardData, state);
        } catch (IOException | NumberFormatException e) {
            logger.log(Level.WARNING, "读取存档失败", e);
            deleteSave();
            return null;
        }
    }

    public void deleteSave() {
        if (saveFile.exists()) {
            boolean deleted = saveFile.delete();
            if (deleted) {
                logger.info("存档已删除");
            } else {
                logger.warning("无法删除存档文件");
            }
        }
    }

    private String serializeBoard(GameBoard board) {
        StringBuilder sb = new StringBuilder();
        for (int row = 0; row < GameBoard.ROWS; row++) {
            for (int col = 0; col < GameBoard.COLS; col++) {
                Block block = board.getBlock(row, col);
                if (block != null) {
                    sb.append(block.getType().ordinal());
                } else {
                    sb.append(-1);
                }
                if (row < GameBoard.ROWS - 1 || col < GameBoard.COLS - 1) {
                    sb.append(",");
                }
            }
        }
        return sb.toString();
    }

    private BlockType[][] deserializeBoard(String data) {
        if (data == null || data.isEmpty()) {
            return null;
        }

        String[] parts = data.split(",");
        if (parts.length != GameBoard.ROWS * GameBoard.COLS) {
            return null;
        }

        BlockType[][] board = new BlockType[GameBoard.ROWS][GameBoard.COLS];
        BlockType[] types = BlockType.values();

        try {
            for (int row = 0; row < GameBoard.ROWS; row++) {
                for (int col = 0; col < GameBoard.COLS; col++) {
                    int index = row * GameBoard.COLS + col;
                    int ordinal = Integer.parseInt(parts[index].trim());
                    if (ordinal >= 0 && ordinal < types.length) {
                        board[row][col] = types[ordinal];
                    } else {
                        board[row][col] = null;
                    }
                }
            }
            return board;
        } catch (NumberFormatException e) {
            logger.log(Level.WARNING, "解析棋盘数据失败", e);
            return null;
        }
    }

    public static class GameSaveData {
        public final int score;
        public final int movesLeft;
        public final BlockType[][] boardData;
        public final GameState gameState;

        public GameSaveData(int score, int movesLeft, BlockType[][] boardData, GameState gameState) {
            this.score = score;
            this.movesLeft = movesLeft;
            this.boardData = boardData;
            this.gameState = gameState;
        }
    }
}
