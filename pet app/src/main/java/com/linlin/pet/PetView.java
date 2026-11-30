package com.linlin.pet;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;

import java.io.InputStream;
import java.util.Random;

public class PetView extends View {

    private static final String[] HEAD = {"嘿嘿…", "别摸头啦", "舒服～", "头发会乱掉的"};
    private static final String[] FACE = {"唔！", "戳到脸了", "痒痒的", "轻一点啦"};
    private static final String[] BODY = {"呀！", "别戳肚子", "怕痒！", "那里不行啦"};
    private static final String[] IDLE = {
            "林林在忙什么呢", "今天也要开心呀", "我爱你，林林",
            "陪我待一会儿嘛", "记得喝水哦", "眼睛累了就看看远处"
    };

    private Bitmap sprite;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF dst = new RectF();
    private final RectF bubbleRect = new RectF();
    private final WindowManager wm;
    private final WindowManager.LayoutParams lp;
    private final Random rnd = new Random();
    private final float density;

    private long t0 = System.currentTimeMillis();
    private long nextIdle = System.currentTimeMillis() + 60000;
    private String bubble = null;
    private long bubbleUntil = 0;

    private float downRawX, downRawY;
    private int startX, startY;
    private long downTime;
    private boolean moved;

    public PetView(Context c, WindowManager wm, WindowManager.LayoutParams lp) {
        super(c);
        this.wm = wm;
        this.lp = lp;
        this.density = c.getResources().getDisplayMetrics().density;
        try {
            InputStream is = c.getAssets().open("pet.png");
            sprite = BitmapFactory.decodeStream(is);
            is.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        textPaint.setColor(Color.parseColor("#2A3440"));
        textPaint.setTextSize(13 * density);
        bubble = "我来啦～";
        bubbleUntil = System.currentTimeMillis() + 3000;
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int w = (int) (200 * density);
        int h = (int) (270 * density);
        setMeasuredDimension(w, h);
    }

    @Override
    protected void onDraw(Canvas cv) {
        if (sprite == null) return;

        long now = System.currentTimeMillis();
        float t = (now - t0) / 1000f;
        float bob = (float) Math.sin(t * 1.6) * 4 * density;

        float pad = 8 * density;
        float bubbleSpace = 64 * density;
        float availW = getWidth() - pad * 2;
        float availH = getHeight() - bubbleSpace - pad;
        float sc = Math.min(availW / sprite.getWidth(), availH / sprite.getHeight());
        float dw = sprite.getWidth() * sc;
        float dh = sprite.getHeight() * sc;
        float left = (getWidth() - dw) / 2f;
        float top = getHeight() - dh - pad + bob;

        // 影子
        paint.setColor(0x22000000);
        cv.drawOval(new RectF(left + dw * 0.12f, top + dh * 0.93f,
                left + dw * 0.88f, top + dh * 0.99f), paint);

        paint.setColor(0xFFFFFFFF);
        dst.set(left, top, left + dw, top + dh);
        cv.drawBitmap(sprite, null, dst, paint);

        if (bubble != null && now < bubbleUntil) {
            drawBubble(cv, bubble, getWidth() / 2f, top - 6 * density);
        }

        if (now > nextIdle && (bubble == null || now > bubbleUntil)) {
            bubble = IDLE[rnd.nextInt(IDLE.length)];
            bubbleUntil = now + 4000;
            nextIdle = now + 90000 + rnd.nextInt(60000);
        }

        postInvalidateDelayed(50);
    }

    private void drawBubble(Canvas cv, String text, float cx, float bottomY) {
        float tw = textPaint.measureText(text);
        float w = tw + 20 * density;
        float h = 28 * density;
        float x = cx - w / 2f;
        float y = bottomY - h;
        if (y < 0) y = 0;

        bubbleRect.set(x, y, x + w, y + h);
        paint.setColor(0xF2FAFDFF);
        cv.drawRoundRect(bubbleRect, 10 * density, 10 * density, paint);

        // 小尾巴
        android.graphics.Path path = new android.graphics.Path();
        path.moveTo(cx - 5 * density, y + h);
        path.lineTo(cx + 5 * density, y + h);
        path.lineTo(cx, y + h + 8 * density);
        path.close();
        cv.drawPath(path, paint);

        cv.drawText(text, x + 10 * density, y + h * 0.68f, textPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downRawX = e.getRawX();
                downRawY = e.getRawY();
                startX = lp.x;
                startY = lp.y;
                downTime = System.currentTimeMillis();
                moved = false;
                return true;

            case MotionEvent.ACTION_MOVE: {
                float dx = e.getRawX() - downRawX;
                float dy = e.getRawY() - downRawY;
                if (Math.abs(dx) > 8 * density || Math.abs(dy) > 8 * density) moved = true;
                if (moved) {
                    lp.x = startX + (int) dx;
                    lp.y = startY + (int) dy;
                    try { wm.updateViewLayout(this, lp); } catch (Exception ex) { }
                }
                return true;
            }

            case MotionEvent.ACTION_UP:
                if (!moved && System.currentTimeMillis() - downTime < 400) {
                    poke(e.getY());
                }
                return true;
        }
        return super.onTouchEvent(e);
    }

    private void poke(float y) {
        float r = y / getHeight();
        String[] set = r < 0.45f ? HEAD : (r > 0.78f ? BODY : FACE);
        bubble = set[rnd.nextInt(set.length)];
        bubbleUntil = System.currentTimeMillis() + 2400;
        invalidate();
    }
}
