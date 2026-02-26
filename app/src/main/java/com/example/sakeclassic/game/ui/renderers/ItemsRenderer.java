package com.example.sakeclassic.game.ui.renderers;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;

import com.example.sakeclassic.R;
import com.example.sakeclassic.game.model.engine.GameItem;
import com.example.sakeclassic.game.model.engine.ItemType;
import com.example.sakeclassic.game.model.state.GameState;

import java.util.HashMap;
import java.util.Map;

public class ItemsRenderer {

    private int cellWidth = 0;
    private int cellHeight = 0;

    private final Map<ItemType, Bitmap> itemBitmaps = new HashMap<>();

    public ItemsRenderer(Context context) {
        // Cargar los bitmaps de los diferentes items
        Bitmap appleBitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.fresa);
        Bitmap monsterBitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.monster);
        Bitmap lifeBitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.life);
        Bitmap timeBitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.time);
        Bitmap copaBitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.copa);

        itemBitmaps.put(ItemType.APPLE, appleBitmap);
        itemBitmaps.put(ItemType.MONSTER, monsterBitmap);
        itemBitmaps.put(ItemType.LIFE, lifeBitmap);
    }

    public void setCellSize(int w, int h) {
        this.cellWidth = w;
        this.cellHeight = h;

        // Escalar todos los bitmaps al tamaño de celda
        for (Map.Entry<ItemType, Bitmap> entry : itemBitmaps.entrySet()) {
            Bitmap scaled = Bitmap.createScaledBitmap(entry.getValue(), w, h, false);
            itemBitmaps.put(entry.getKey(), scaled);
        }
    }

    public void draw(Canvas canvas, GameState state) {
        if (state.items == null || state.items.isEmpty()) return;

        for (GameItem item : state.items) {
            Bitmap bitmap = itemBitmaps.get(item.type);
            if (bitmap != null) {
                canvas.drawBitmap(
                        bitmap,
                        item.x * cellWidth,
                        item.y * cellHeight,
                        null
                );
            }
        }
    }
}