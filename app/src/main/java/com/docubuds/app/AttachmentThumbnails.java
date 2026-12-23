package com.docubuds.app;

import android.content.Context;
import android.graphics.*;
import android.graphics.pdf.PdfRenderer;
import android.os.*;
import android.os.storage.StorageManager;
import android.util.LruCache;
import android.view.*;
import java.nio.ByteBuffer;
import java.util.*;
import java.util.concurrent.*;

/** On-demand, bounded, session-only previews. No plaintext thumbnail files are written. */
final class AttachmentThumbnails {
  interface Reader {
    byte[] read() throws Exception;
  }

  interface Session {
    boolean allowed();
  }

  private final Handler main = new Handler(Looper.getMainLooper());
  private final Session session;
  private final Context context;
  private final ThreadPoolExecutor worker =
      new ThreadPoolExecutor(
          1,
          1,
          0,
          TimeUnit.SECONDS,
          new ArrayBlockingQueue<>(32),
          runnable -> {
            Thread thread = new Thread(runnable, "DocuBuds previews");
            thread.setPriority(Thread.MIN_PRIORITY);
            return thread;
          },
          new ThreadPoolExecutor.AbortPolicy());
  private final LruCache<String, Bitmap> cache =
      new LruCache<String, Bitmap>(4 * 1024 * 1024) {
        @Override
        protected int sizeOf(String key, Bitmap bitmap) {
          return bitmap.getAllocationByteCount();
        }
      };
  private final Set<Preview> views = Collections.newSetFromMap(new WeakHashMap<>());
  private final Set<String> pending = new HashSet<>();
  private final LinkedHashMap<String, Boolean> unavailable =
      new LinkedHashMap<String, Boolean>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
          return size() > 128;
        }
      };
  private volatile int epoch;
  private volatile boolean closed;

  AttachmentThumbnails(Context context, Session session) {
    this.context = context;
    this.session = session;
  }

  View view(String key, String name, String mime, Reader reader, boolean dark) {
    Preview view = new Preview(key, name, mime, reader, dark);
    views.add(view);
    return view;
  }

  void clear() {
    epoch++;
    worker.getQueue().clear();
    pending.clear();
    cache.evictAll();
    unavailable.clear();
    for (Preview view : new ArrayList<>(views)) {
      if (view != null) {
        view.bitmap = null;
        view.invalidate();
      }
    }
  }

  void refreshVisible() {
    for (Preview view : new ArrayList<>(views)) if (view != null) view.post(view::request);
  }

  void close() {
    closed = true;
    clear();
    worker.shutdownNow();
  }

  static Bitmap image(byte[] bytes, int edge) throws Exception {
    return ImageDecoder.decodeBitmap(
        ImageDecoder.createSource(ByteBuffer.wrap(bytes)),
        (decoder, info, source) -> {
          int width = info.getSize().getWidth(), height = info.getSize().getHeight();
          double scale = Math.min(1d, edge / (double) Math.max(width, height));
          decoder.setTargetSize(
              Math.max(1, (int) Math.round(width * scale)),
              Math.max(1, (int) Math.round(height * scale)));
          decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
        });
  }

  private Bitmap pdf(byte[] bytes) throws Exception {
    HandlerThread thread = new HandlerThread("DocuBuds PDF thumbnail memory");
    thread.start();
    try (ParcelFileDescriptor fd =
            context
                .getSystemService(StorageManager.class)
                .openProxyFileDescriptor(
                    ParcelFileDescriptor.MODE_READ_ONLY,
                    new ProxyFileDescriptorCallback() {
                      @Override
                      public long onGetSize() {
                        return bytes.length;
                      }

                      @Override
                      public int onRead(long offset, int size, byte[] target) {
                        if (offset >= bytes.length) return 0;
                        int count = Math.min(size, bytes.length - (int) offset);
                        System.arraycopy(bytes, (int) offset, target, 0, count);
                        return count;
                      }

                      @Override
                      public void onRelease() {}
                    },
                    new Handler(thread.getLooper()));
        PdfRenderer renderer = new PdfRenderer(fd)) {
      if (renderer.getPageCount() == 0) throw new IllegalArgumentException("Empty PDF");
      try (PdfRenderer.Page page = renderer.openPage(0)) {
        double scale = 320d / Math.max(page.getWidth(), page.getHeight());
        Bitmap bitmap =
            Bitmap.createBitmap(
                Math.max(1, (int) Math.round(page.getWidth() * scale)),
                Math.max(1, (int) Math.round(page.getHeight() * scale)),
                Bitmap.Config.ARGB_8888);
        bitmap.eraseColor(Color.WHITE);
        try {
          page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
          return bitmap;
        } catch (RuntimeException error) {
          bitmap.recycle();
          throw error;
        }
      }
    } finally {
      thread.quitSafely();
    }
  }

  private void load(Preview view) {
    if (closed || !session.allowed()) return;
    Bitmap hit = cache.get(view.key);
    if (hit != null) {
      view.show(hit);
      return;
    }
    if (unavailable.containsKey(view.key)) {
      view.unavailable();
      return;
    }
    String requestedType = AttachmentInfo.mime(view.name, view.mime);
    if (!requestedType.startsWith("image/")
        && !requestedType.equals("application/pdf")
        && !(requestedType.equals("application/octet-stream")
            && AttachmentInfo.extension(view.name).isEmpty())) {
      unavailable.put(view.key, true);
      view.unavailable();
      return;
    }
    if (pending.contains(view.key)) return;
    final int generation = epoch;
    final String key = view.key;
    pending.add(key);
    try {
      worker.execute(
          () -> {
            byte[] bytes = null;
            Bitmap decoded = null;
            try {
              if (generation != epoch || !session.allowed()) return;
              bytes = view.reader.read();
              if (generation != epoch || !session.allowed()) return;
              String type = AttachmentInfo.mime(view.name, view.mime);
              if (type.equals("application/pdf")) decoded = pdf(bytes);
              else if (type.startsWith("image/") || type.equals("application/octet-stream"))
                decoded = image(bytes, 320);
            } catch (Exception | OutOfMemoryError ignored) {
              // File stays intact; show its real type rather than an invented document preview.
            } finally {
              if (bytes != null) Arrays.fill(bytes, (byte) 0);
              Bitmap result = decoded;
              main.post(
                  () -> {
                    if (generation != epoch || closed || !session.allowed()) {
                      if (result != null) result.recycle();
                      return;
                    }
                    pending.remove(key);
                    if (result != null) cache.put(key, result);
                    else unavailable.put(key, true);
                    for (Preview bound : new ArrayList<>(views)) {
                      if (bound != null && bound.isAttachedToWindow() && bound.key.equals(key)) {
                        if (result != null
                            && bound.isShown()
                            && bound.getGlobalVisibleRect(bound.visible)) bound.show(result);
                        else if (result == null) bound.unavailable();
                        else bound.bitmap = null;
                      }
                    }
                    refreshVisible();
                  });
            }
          });
    } catch (RejectedExecutionException ignored) {
      pending.remove(key);
    }
  }

  private final class Preview extends View implements ViewTreeObserver.OnScrollChangedListener {
    final String key, name, mime;
    final Reader reader;
    final boolean dark;
    final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    final Rect visible = new Rect();
    final RectF box = new RectF();
    final Path clip = new Path();
    Bitmap bitmap;

    Preview(String key, String name, String mime, Reader reader, boolean dark) {
      super(context);
      this.key = key;
      this.name = name;
      this.mime = mime;
      this.reader = reader;
      this.dark = dark;
      setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    @Override
    protected void onAttachedToWindow() {
      super.onAttachedToWindow();
      getViewTreeObserver().addOnScrollChangedListener(this);
      post(this::request);
    }

    @Override
    protected void onDetachedFromWindow() {
      if (getViewTreeObserver().isAlive())
        getViewTreeObserver().removeOnScrollChangedListener(this);
      bitmap = null;
      super.onDetachedFromWindow();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
      post(this::request);
    }

    @Override
    public void onScrollChanged() {
      request();
    }

    void request() {
      boolean onScreen = isAttachedToWindow() && isShown() && getGlobalVisibleRect(visible);
      if (!onScreen) {
        bitmap = null;
        return;
      }
      if (bitmap == null) load(this);
    }

    void show(Bitmap value) {
      bitmap = value;
      setContentDescription("Image preview: " + name);
      invalidate();
    }

    void unavailable() {
      setContentDescription("File preview unavailable: " + name);
      invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
      super.onDraw(canvas);
      float radius = getResources().getDisplayMetrics().density * 10;
      box.set(0, 0, getWidth(), getHeight());
      paint.setColor(Color.parseColor(dark ? "#363052" : "#E9E5F8"));
      canvas.drawRoundRect(box, radius, radius, paint);
      if (bitmap != null && !bitmap.isRecycled() && session.allowed()) {
        float inset = getResources().getDisplayMetrics().density * 2;
        float scale =
            Math.min(
                (getWidth() - inset * 2) / bitmap.getWidth(),
                (getHeight() - inset * 2) / bitmap.getHeight());
        float w = bitmap.getWidth() * scale, h = bitmap.getHeight() * scale;
        clip.reset();
        clip.addRoundRect(box, radius, radius, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(clip);
        box.set(
            (getWidth() - w) / 2,
            (getHeight() - h) / 2,
            (getWidth() + w) / 2,
            (getHeight() + h) / 2);
        canvas.drawBitmap(bitmap, null, box, paint);
        canvas.restore();
      } else {
        paint.setColor(Color.parseColor(dark ? "#C0ABFF" : "#5544CE"));
        paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        String label = AttachmentInfo.label(name, mime);
        paint.setTextSize(
            Math.min(getWidth() * .19f, getResources().getDisplayMetrics().scaledDensity * 13));
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(
            label,
            getWidth() / 2f,
            getHeight() / 2f - (paint.ascent() + paint.descent()) / 2f,
            paint);
      }
    }
  }
}
