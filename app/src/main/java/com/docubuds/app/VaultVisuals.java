package com.docubuds.app;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;

/** Static presentation only: no file, credential, authentication or storage access. */
final class VaultVisuals {
  static final class Background extends Drawable {
    private final float density;
    private final boolean dark;
    private final int bg;
    private final Paint p = new Paint(3);

    Background(float d, boolean night, int base) {
      density = d;
      dark = night;
      bg = base;
    }

    private int dp(float n) {
      return Math.round(n * density);
    }

    public void draw(Canvas c) {
      Rect b = getBounds();
      c.drawColor(bg);
      p.setShader(
          new LinearGradient(
              0,
              0,
              b.width(),
              b.height(),
              new int[] {
                Color.parseColor(dark ? "#28243D" : "#DCDCF0"),
                bg,
                Color.parseColor(dark ? "#182D32" : "#DDEBE7")
              },
              null,
              Shader.TileMode.CLAMP));
      c.drawRect(b, p);
      p.setShader(null);
      p.setColor(dark ? 0x0CFFFFFF : 0x125B50A0);
      p.setStyle(Paint.Style.STROKE);
      p.setStrokeWidth(dp(1));
      for (int i = 0; i < 6; i++)
        c.drawCircle(b.width() + dp(60), dp(190 + i * 52), dp(110 + i * 42), p);
      p.setStyle(Paint.Style.FILL);
      for (int y = dp(100); y < b.height(); y += dp(42))
        for (int x = dp(18); x < b.width(); x += dp(42)) c.drawCircle(x, y, dp(1), p);
    }

    public void setAlpha(int a) {}

    public void setColorFilter(ColorFilter f) {}

    public int getOpacity() {
      return PixelFormat.OPAQUE;
    }
  }

  static final class Dock extends Drawable {
    private final float density;
    private final int colour;
    private final Paint p = new Paint(3);

    Dock(float d, int c) {
      density = d;
      colour = c;
    }

    private int dp(float n) {
      return Math.round(n * density);
    }

    public void draw(Canvas c) {
      float w = getBounds().width(), h = getBounds().height();
      p.setColor(colour);
      Path q = new Path();
      q.moveTo(dp(26), dp(8));
      q.lineTo(w * .37f, dp(8));
      q.cubicTo(w * .43f, dp(8), w * .44f, 0, w * .5f, 0);
      q.cubicTo(w * .56f, 0, w * .57f, dp(8), w * .63f, dp(8));
      q.lineTo(w - dp(26), dp(8));
      q.quadTo(w, dp(8), w, dp(34));
      q.lineTo(w, h - dp(24));
      q.quadTo(w, h, w - dp(24), h);
      q.lineTo(dp(24), h);
      q.quadTo(0, h, 0, h - dp(24));
      q.lineTo(0, dp(34));
      q.quadTo(0, dp(8), dp(26), dp(8));
      q.close();
      c.drawPath(q, p);
    }

    public void setAlpha(int a) {}

    public void setColorFilter(ColorFilter f) {}

    public int getOpacity() {
      return PixelFormat.TRANSLUCENT;
    }
  }

  static final class Paper extends View {
    final String label;
    final Paint p = new Paint(3);
    private final float density;

    private int dp(float n) {
      return Math.round(n * density);
    }

    Paper(android.content.Context context, String l) {
      super(context);
      density = context.getResources().getDisplayMetrics().density;
      label = l;
      setMinimumHeight(dp(100));
      setContentDescription("Document symbol");
    }

    protected void onDraw(Canvas c) {
      float w = getWidth(), h = getHeight();
      boolean passport = label.contains("PASSPORT");
      p.setStyle(Paint.Style.FILL);
      p.setColor(passport ? Color.rgb(42, 48, 74) : Color.WHITE);
      c.drawRoundRect(0, 0, w, h, dp(6), dp(6), p);
      if (passport) {
        p.setColor(Color.rgb(222, 205, 160));
        p.setTextSize(Math.min(w * .13f, dp(11)));
        p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        p.setTextAlign(Paint.Align.CENTER);
        c.drawText("PASSPORT", w * .5f, h * .22f, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1, w * .014f));
        float radius = w * .22f;
        float x = w * .5f, y = h * .52f;
        c.drawCircle(x, y, radius, p);
        c.drawOval(x - radius * .5f, y - radius, x + radius * .5f, y + radius, p);
        c.drawLine(x - radius, y, x + radius, y, p);
        c.drawArc(x - radius, y - radius * .52f, x + radius, y + radius * .52f, 0, 180, false, p);
        p.setStyle(Paint.Style.FILL);
        p.setTextSize(w * .09f);
        c.drawText("", w * .5f, h * .83f, p);
      } else {
        p.setColor(Color.rgb(106, 80, 171));
        c.drawRoundRect(w * .12f, h * .12f, w * .48f, h * .16f, 2, 2, p);
        p.setColor(Color.rgb(180, 184, 198));
        for (int i = 0; i < 6; i++)
          c.drawRoundRect(
              w * .12f,
              h * (.28f + i * .07f),
              w * (i == 5 ? .60f : .87f),
              h * (.295f + i * .07f),
              1,
              1,
              p);
        p.setColor(Color.rgb(237, 231, 250));
        c.drawRoundRect(w * .12f, h * .77f, w * .87f, h * .91f, 3, 3, p);
        p.setColor(Color.rgb(120, 101, 157));
        p.setTextAlign(Paint.Align.LEFT);
        p.setTextSize(Math.min(w * .085f, dp(10)));
        c.drawText("", w * .18f, h * .86f, p);
      }
    }
  }
}
