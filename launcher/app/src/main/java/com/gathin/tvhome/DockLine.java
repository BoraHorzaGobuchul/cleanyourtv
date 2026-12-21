package com.gathin.tvhome;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

/** dock_line: a thin white line halfway between the dock row's tiles and the row below; it scrolls with them. */
final class DockLine extends RecyclerView.ItemDecoration {
    private final int columns;
    private final float thickness;
    private final Paint paint = new Paint();
    private final Rect card = new Rect();

    DockLine(int columns, float density) {
        this.columns = columns;
        this.thickness = Math.max(1, Math.round(density));
        paint.setColor(0x80FFFFFF);   // half transparent
    }

    @Override
    public void onDraw(@NonNull Canvas canvas, @NonNull RecyclerView grid, @NonNull RecyclerView.State state) {
        int dockBottom = Integer.MIN_VALUE, nextTop = Integer.MAX_VALUE, left = Integer.MAX_VALUE, right = Integer.MIN_VALUE;
        for (int i = 0; i < grid.getChildCount(); i++) {
            View tile = grid.getChildAt(i);
            int position = grid.getChildAdapterPosition(tile);
            View face = tile.findViewById(R.id.card);
            if (face == null || position < 0 || position >= 2 * columns) continue;
            // Layout bounds, not drawn ones: the focused tile grows, the line stays.
            card.set(0, 0, face.getWidth(), face.getHeight());
            grid.offsetDescendantRectToMyCoords(face, card);
            if (position < columns) {
                dockBottom = Math.max(dockBottom, card.bottom);
                left = Math.min(left, card.left);
                right = Math.max(right, card.right);
            } else {
                nextTop = Math.min(nextTop, card.top);
            }
        }
        if (dockBottom == Integer.MIN_VALUE || nextTop == Integer.MAX_VALUE) return;   // one of the rows is off screen
        float y = Math.round((dockBottom + nextTop - thickness) / 2f);
        canvas.drawRect(left, y, right, y + thickness, paint);
    }
}
