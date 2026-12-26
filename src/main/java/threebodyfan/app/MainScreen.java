package threebodyfan.app;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import threebodyfan.modules.*;
import threebodyfan.utils.*;

public class MainScreen implements Screen {

    private Main app;

    public MainScreen(Main app) {
        this.app = app;
        init();
    }

    private final Array<Triangle> triangle = new Array<>();
    private final Array<Rect> rect = new Array<>();
    private final Array<Circle> circle = new Array<>();
    private final Array<Move> moves = new Array<>();
    private final Array<Button> buttons = new Array<>();

    private static final float SLIDE_DURATION = 1.2f;
    private static final float SLIDE_DISTANCE = 800f;

    // 定时器只改这些标志，绘制统一在 render() 里做
    private boolean showTitle = false;
    private boolean buttonsAdded = false;

    private void init() {}

    @Override
    public void dispose() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void pause() {
    }

    @Override
    public void render(float delta) {
        // 0. 推进所有滑行动画
        for (int i = 0; i < moves.size; i++) {
            moves.get(i).update(delta);
        }

        // 1. 清屏
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // 2. 填充图形（按钮本体也在这里画）
        app.shapeFill.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < rect.size; i++) {
            Rect index = rect.get(i);
            if (index.fill()) {
                app.shapeFill.setColor(index.color());
                app.shapeFill.rect(index.x(), index.y(), index.width(), index.height());
            }
        }
        for (int i = 0; i < circle.size; i++) {
            Circle index = circle.get(i);
            if (index.fill()) {
                app.shapeFill.setColor(index.color());
                app.shapeFill.circle(index.x(), index.y(), index.r());
            }
        }
        for (int i = 0; i < triangle.size; i++) {
            Triangle index = triangle.get(i);
            if (index.fill()) {
                app.shapeFill.setColor(index.color());
                float offsetX = (i < moves.size) ? moves.get(i).offsetX() : 0f;
                app.shapeFill.triangle(
                        index.one().x() + offsetX, index.one().y(),
                        index.two().x() + offsetX, index.two().y(),
                        index.three().x() + offsetX, index.three().y());
            }
        }
        for (int i = 0; i < buttons.size; i++) {
            buttons.get(i).draw(app.shapeFill);
        }
        app.shapeFill.end();

        // 3. 线框图形（单独 begin/end）
        app.shape.begin(ShapeRenderer.ShapeType.Line);
        for (int i = 0; i < rect.size; i++) {
            Rect index = rect.get(i);
            if (!index.fill()) {
                app.shape.setColor(index.color());
                app.shape.rect(index.x(), index.y(), index.width(), index.height());
            }
        }
        for (int i = 0; i < circle.size; i++) {
            Circle index = circle.get(i);
            if (!index.fill()) {
                app.shape.setColor(index.color());
                app.shape.circle(index.x(), index.y(), index.r());
            }
        }
        for (int i = 0; i < triangle.size; i++) {
            Triangle index = triangle.get(i);
            if (!index.fill()) {
                app.shape.setColor(index.color());
                float offsetX = (i < moves.size) ? moves.get(i).offsetX() : 0f;
                app.shape.triangle(
                        index.one().x() + offsetX, index.one().y(),
                        index.two().x() + offsetX, index.two().y(),
                        index.three().x() + offsetX, index.three().y());
            }
        }
        app.shape.end();

        // 4. 按钮事件更新
        for (int i = 0; i < buttons.size; i++) {
            buttons.get(i).event();
        }

        // 5. 文字统一在 batch 里画
        app.batch.begin();
        if (showTitle) {
            app.batch.setColor(Color.RED);
            app.font.draw(app.batch, "三体（同人）", 100, 450);
        }
        for (int i = 0; i < buttons.size; i++) {
            buttons.get(i).drawLabel(app.batch);
        }
        app.batch.end();

        // 6. 按钮只添加一次
        if (showTitle && !buttonsAdded) {
            buttonsAdded = true;
            buttons.add(new Button(
                new Rect(200, 25, 100, 100, Color.GRAY, true),
                new Rect(200, 25, 100, 100, Color.WHITE, true),
                null, "游戏模式", app.font));
            buttons.add(new Button(
                new Rect(500, 25, 100, 100, Color.GRAY, true),
                new Rect(500, 25, 100, 100, Color.WHITE, true),
                null, "刘慈欣模式", app.font));
        }
    }

    @Override
    public void resize(int width, int height) {
    }

    @Override
    public void resume() {
    }

    @Override
    public void show() {
        rect.add(new Rect(0, 0, 800, 150, Color.GRAY, true));
        rect.add(new Rect(0, 140, 800, 450, Color.BLACK, true));

        Time.schedule(() -> {
            triangle.add(new Triangle(new Dot(200, 600), new Dot(0, 150), new Dot(400, 150), Color.RED, true));
            triangle.add(new Triangle(new Dot(600, 600), new Dot(800, 150), new Dot(400, 150), Color.RED, true));

            // 滑入：±800 -> 0
            moves.add(new Move(-SLIDE_DISTANCE, 0f, SLIDE_DURATION));
            moves.add(new Move( SLIDE_DISTANCE, 0f, SLIDE_DURATION));
            for (int i = 0; i < moves.size; i++) {
                moves.get(i).start();
            }

            // 出现后等 2 秒画太阳
            Time.schedule(() -> {
                drawSun();

                // 太阳出现后再等 2 秒，两个大三角退去（0 -> ±800）
                Time.schedule(() -> {
                    moves.set(0, new Move(0f, -SLIDE_DISTANCE, SLIDE_DURATION));
                    moves.set(1, new Move(0f,  SLIDE_DISTANCE, SLIDE_DURATION));
                    moves.get(0).start();
                    moves.get(1).start();
                }, 2.0f);

                // 只改状态，不在这里 draw
                showTitle = true;
            }, 2.0f);
        }, 2.0f);
    }

    /** 画红太阳：中心圆 + 10 个围绕的红三角 */
    private void drawSun() {
        int cx = 400;
        int cy = 500;
        int sunR = 60;
        int rayBaseR = 70;
        int rayLen = 55;
        int rayHalfW = 14;

        circle.add(new Circle(cx, cy, sunR, Color.RED, true));

        int count = 10;
        for (int i = 0; i < count; i++) {
            double angle = Math.toRadians(i * 360.0 / count);
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);

            Dot tip = new Dot(
                    (int) Math.round(cx + cos * rayLen),
                    (int) Math.round(cy + sin * rayLen));

            double px = cx + cos * rayBaseR;
            double py = cy + sin * rayBaseR;
            double perpX = -sin;
            double perpY =  cos;

            Dot base1 = new Dot(
                    (int) Math.round(px + perpX * rayHalfW),
                    (int) Math.round(py + perpY * rayHalfW));
            Dot base2 = new Dot(
                    (int) Math.round(px - perpX * rayHalfW),
                    (int) Math.round(py - perpY * rayHalfW));

            triangle.add(new Triangle(tip, base1, base2, Color.RED, true));
        }
    }
}