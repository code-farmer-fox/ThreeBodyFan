package threebodyfan.utils;

/**
 * 一维滑行动画：从 fromX 滑到 toX，带 ease-out cubic 缓动。
 */
public class Move {

    private final float fromX;
    private final float toX;
    private final float duration;
    private float elapsed = 0f;
    private boolean running = false;
    private boolean finished = false;

    public Move(float fromX, float toX, float duration) {
        this.fromX = fromX;
        this.toX = toX;
        this.duration = duration;
    }

    /** 便捷构造：从 distance 滑到 0（distance 负=从左入，正=从右入） */
    public Move(float distance, float duration) {
        this(distance, 0f, duration);
    }

    public void start() {
        elapsed = 0f;
        running = true;
        finished = false;
    }

    public void update(float delta) {
        if (!running) return;
        elapsed += delta;
        if (elapsed >= duration) {
            elapsed = duration;
            running = false;
            finished = true;
        }
    }

    public float offsetX() {
        if (!running && !finished) return fromX;   // 未开始：停在起点
        if (finished) return toX;                   // 已结束：停在终点
        float t = elapsed / duration;
        float ease = 1f - (1f - t) * (1f - t) * (1f - t);
        return fromX + (toX - fromX) * ease;
    }

    public boolean isRunning() { return running; }
    public boolean isFinished() { return finished; }
}