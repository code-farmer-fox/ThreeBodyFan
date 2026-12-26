package threebodyfan.utils;

import com.badlogic.gdx.utils.Timer;

public class Time {
    public static void schedule(Runnable run, float time) {
        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {
                run.run();
            }
        }, time);
    }
}
