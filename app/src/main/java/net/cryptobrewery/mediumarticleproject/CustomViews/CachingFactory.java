package net.cryptobrewery.mediumarticleproject.CustomViews;

import android.content.res.AssetManager;
import android.graphics.Typeface;

import java.util.HashMap;
import java.util.Map;

public class CachingFactory {

    private static final Map<String, Typeface> fontCache = new HashMap<>();

    public static Typeface getFont(String name, AssetManager assetManager) {
        Typeface cached = fontCache.get(name);
        if (cached != null) {
            return cached;
        }
        Typeface typeface = Typeface.createFromAsset(assetManager, name);
        if (typeface == null) {
            throw new RuntimeException("Font not found: " + name);
        }
        fontCache.put(name, typeface);
        return typeface;
    }
}
