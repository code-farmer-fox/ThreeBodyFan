package threebodyfan.app;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import threebodyfan.utils.Font;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

public class Main extends Game {

    SpriteBatch batch;
    ShapeRenderer shapeFill;
    ShapeRenderer shape;
    BitmapFont font;

    @Override
    public void create() {
        shape = new ShapeRenderer();
        shapeFill = new ShapeRenderer();
        batch = new SpriteBatch();
        Font.readContext();
        FreeTypeFontParameter fontP = Font.getParameter();
        fontP.size = 64;
        font = Font.getFont(2);
        setScreen(new MainScreen(this));
    }
    
}