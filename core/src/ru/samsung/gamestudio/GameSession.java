package ru.samsung.gamestudio;

import com.badlogic.gdx.utils.TimeUtils;
import ru.samsung.gamestudio.managers.MemoryManager;

import java.util.ArrayList;

public class GameSession {

    public GameState state;
    public Difficulty difficulty = Difficulty.EASY;
    long nextTrashSpawnTime;
    long sessionStartTime;
    long pauseStartTime;
    private int score;
    int destructedTrashNumber;

    public GameSession() {
    }

    public void startGame() {
        startGame(MemoryManager.loadDifficulty());
    }

    public void startGame(Difficulty difficulty) {
        this.difficulty = difficulty == null ? Difficulty.EASY : difficulty;
        state = GameState.PLAYING;
        score = 0;
        destructedTrashNumber = 0;
        sessionStartTime = TimeUtils.millis();
        nextTrashSpawnTime = sessionStartTime + getBaseTrashCoolDown();
    }

    public void pauseGame() {
        state = GameState.PAUSED;
        pauseStartTime = TimeUtils.millis();
    }

    public void resumeGame() {
        state = GameState.PLAYING;
        sessionStartTime += TimeUtils.millis() - pauseStartTime;
    }

    public void endGame() {
        updateScore();
        state = GameState.ENDED;
        ArrayList<Integer> recordsTable = MemoryManager.loadRecordsTable();
        if (recordsTable == null) {
            recordsTable = new ArrayList<>();
        }
        int foundIdx = 0;
        for (; foundIdx < recordsTable.size(); foundIdx++) {
            if (recordsTable.get(foundIdx) < getScore()) break;
        }
        recordsTable.add(foundIdx, getScore());
        MemoryManager.saveTableOfRecords(recordsTable);
    }

    public void destructionRegistration() {
        destructedTrashNumber += 1;
    }

    public void updateScore() {
        long elapsedMs = Math.max(0L, TimeUtils.millis() - sessionStartTime);
        float timeFactor = difficulty == Difficulty.HARD ? 1.5f : 1.0f;
        score = (int) ((elapsedMs / 100f) * timeFactor) + destructedTrashNumber * getTrashScoreReward();
    }

    public int getScore() {
        return score;
    }

    public boolean shouldSpawnTrash() {
        long now = TimeUtils.millis();
        if (nextTrashSpawnTime <= now) {
            long interval = (long) (getBaseTrashCoolDown() * getTrashPeriodCoolDown(now));
            interval = Math.max(350L, interval);
            nextTrashSpawnTime = now + interval;
            return true;
        }
        return false;
    }

    private long getBaseTrashCoolDown() {
        return difficulty == Difficulty.HARD
                ? GameSettings.HARD_TRASH_COOL_DOWN
                : GameSettings.EASY_TRASH_COOL_DOWN;
    }

    private float getSpawnDecay() {
        return difficulty == Difficulty.HARD
                ? GameSettings.HARD_SPAWN_DECAY
                : GameSettings.EASY_SPAWN_DECAY;
    }

    private int getTrashScoreReward() {
        return difficulty == Difficulty.HARD
                ? GameSettings.HARD_TRASH_SCORE
                : GameSettings.EASY_TRASH_SCORE;
    }

    private float getTrashPeriodCoolDown(long now) {
        float elapsedSeconds = Math.max(0f, (now - sessionStartTime) / 1000f);
        double factor = Math.exp(-getSpawnDecay() * elapsedSeconds);
        return (float) Math.max(0.35, factor);
    }
}
