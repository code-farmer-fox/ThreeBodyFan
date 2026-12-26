package threebodyfan.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;

public class Font {

    private static final String[] FONT_PATHS = {
        "fonts/AlibabaPuHuiTi-3-45-Light.otf",
        "fonts/AlibabaPuHuiTi-3-65-Medium.ttf",
        "fonts/AlibabaPuHuiTi-3-115-Black.ttf"
    };

    private static String context;
    private static final BitmapFont[] CACHE = new BitmapFont[FONT_PATHS.length];

    public static void readContext() {
        FileHandle f = Gdx.files.internal("fonts/content.txt");
        context = f.readString();
    }

    public static FreeTypeFontParameter getParameter() {
        FreeTypeFontParameter p = new FreeTypeFontParameter();
        p.characters = context;
        return p;
    }

public static BitmapFont getFont(int level, int size) {
    if (level < 0 || level >= FONT_PATHS.length)
        throw new IllegalArgumentException("level must be 0~2");
    if (CACHE[level] == null) {
        FreeTypeFontGenerator gen =
            new FreeTypeFontGenerator(Gdx.files.internal(FONT_PATHS[level]));
        FreeTypeFontParameter p = getParameter();
        p.size = size;                 // 传入
        CACHE[level] = gen.generateFont(p);
        gen.dispose();
    }
    return CACHE[level];
}

    public static void dispose() {
        for (int i = 0; i < CACHE.length; i++) {
            if (CACHE[i] != null) {
                CACHE[i].dispose();
                CACHE[i] = null;
            }
        }
    }
}
