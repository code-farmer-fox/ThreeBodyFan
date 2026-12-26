package threebodyfan.modules;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector3;

public class Button {

    private final Rect normalRect;
    private final Rect hoverRect;
    private final Runnable onClick;
    private final String label;
    private final BitmapFont font;

    private boolean hovered = false;
    private boolean pressed = false;

    private final Vector3 tmp = new Vector3();

    public Button(Rect normalRect, Rect hoverRect, Runnable onClick, String label, BitmapFont font) {
        this.normalRect = normalRect;
        this.hoverRect = hoverRect;
        this.onClick = onClick;
        this.label = label;
        this.font = font;
    }

    public void init() {
        hovered = false;
        pressed = false;
    }

    public void draw(ShapeRenderer sr) {
        Rect r = (hovered && !pressed) ? hoverRect : normalRect;
        sr.setColor(r.color());
        sr.rect(r.x(), r.y(), r.width(), r.height());

        if (pressed) {
            sr.setColor(0f, 0f, 0f, 0.25f);
            sr.rect(r.x(), r.y(), r.width(), r.height());
        }
    }

    public void drawLabel(SpriteBatch batch) {
        if (label == null || label.isEmpty() || font == null) return;
        Rect r = (hovered && !pressed) ? hoverRect : normalRect;
        float approxW = label.length() * font.getRegion().getRegionWidth() * 0.5f;
        float x = r.x() + (r.width() - approxW) / 2f;
        float y = r.y() + r.height() / 2f + font.getCapHeight() / 2f;
        font.draw(batch, label, x, y);
    }

    /**
     * 自己读取鼠标位置并处理事件。
     * @param viewport 用于把屏幕坐标转成世界坐标
     */
    public void event() {
        tmp.set(Gdx.input.getX(), 600 - Gdx.input.getY(), 0);

        boolean inside = tmp.x >= normalRect.x() && tmp.x <= normalRect.x() + normalRect.width()
                      && tmp.y >= normalRect.y() && tmp.y <= normalRect.y() + normalRect.height();

        hovered = inside;

        boolean mouseDown = Gdx.input.isTouched();
        boolean justClicked = Gdx.input.justTouched();

        if (justClicked && inside) {
            pressed = true;
        }
        if (pressed && !mouseDown) {
            pressed = false;
            if (inside && onClick != null) {
                onClick.run();
            }
        }
    }

    public boolean isHovered() { return hovered; }
    public boolean isPressed() { return pressed; }
}