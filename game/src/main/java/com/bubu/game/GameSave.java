package com.bubu.game;

import java.io.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class GameSave implements Serializable {
    private static final Logger logger = Logger.getLogger(GameSave.class.getName());
    private static final String SAVE_FILE = "bubu_game_save.dat";

    private int score;
    private int movesLeft;
    private String[][] boardState;

    public GameSave(int score, int movesLeft, String[][] boardState) {
        this.score = score;
        this.movesLeft = movesLeft;
        this.boardState = boardState;
    }

    public int getScore() {
        return score;
    }

    public int getMovesLeft() {
        return movesLeft;
    }

    public String[][] getBoardState() {
        return boardState;
    }

    public static boolean saveExists() {
        File file = new File(getSaveFilePath());
        return file.exists();
    }

    public static boolean save(GameSave save) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(getSaveFilePath()))) {
            oos.writeObject(save);
            logger.info("游戏存档已保存");
            return true;
        } catch (IOException e) {
            logger.log(Level.SEVERE, "保存游戏失败", e);
            return false;
        }
    }

    public static GameSave load() {
        if (!saveExists()) {
            return null;
        }
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(getSaveFilePath()))) {
            GameSave save = (GameSave) ois.readObject();
            logger.info("游戏存档已加载");
            return save;
        } catch (IOException | ClassNotFoundException e) {
            logger.log(Level.SEVERE, "加载游戏存档失败", e);
            return null;
        }
    }

    public static void deleteSave() {
        File file = new File(getSaveFilePath());
        if (file.exists()) {
            if (file.delete()) {
                logger.info("游戏存档已删除");
            } else {
                logger.warning("无法删除存档文件");
            }
        }
    }

    private static String getSaveFilePath() {
        String userDir = System.getProperty("user.dir");
        return userDir + File.separator + SAVE_FILE;
    }
}
