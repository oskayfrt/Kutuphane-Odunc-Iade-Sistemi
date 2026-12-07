package tr.edu.kutuphane.ui;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.TreeMap;
import java.util.zip.ZipInputStream;
import javafx.animation.AnimationTimer;
import javafx.concurrent.Task;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/** Plays the packaged 24 fps frames in a JavaFX layer. */
final class FxFilm {
    private final ImageView view;
    private AnimationTimer timer;
    private Task<byte[][]> loading;
    private Runnable completion;
    private boolean frameShown;

    FxFilm(ImageView view) {
        this.view = view;
    }

    void play(String asset, Runnable after) {
        completion = after;
        Task<byte[][]> task = new Task<>() {
            @Override protected byte[][] call() throws IOException {
                var frames = new TreeMap<String, byte[]>();
                try (var resource = FxFilm.class.getResourceAsStream(asset)) {
                    if (resource == null) return new byte[0][];
                    try (var zip = new ZipInputStream(resource)) {
                        for (var entry = zip.getNextEntry(); entry != null && !isCancelled(); entry = zip.getNextEntry()) {
                            if (entry.getName().endsWith(".jpg")) frames.put(entry.getName(), zip.readAllBytes());
                        }
                    }
                }
                return frames.values().toArray(byte[][]::new);
            }
        };
        loading = task;
        task.setOnSucceeded(event -> {
            if (loading != task) return;
            loading = null;
            if (task.getValue().length == 0) finish();
            else animate(task.getValue());
        });
        task.setOnFailed(event -> { if (loading == task) finish(); });
        Thread worker = new Thread(task, "library-film");
        worker.setDaemon(true);
        worker.start();
    }

    private void animate(byte[][] frames) {
        timer = new AnimationTimer() {
            private long start = -1;
            private int shown = -1;

            @Override public void handle(long now) {
                if (start == -1) start = now;
                int index = (int) ((now - start) * 24 / 1_000_000_000L);
                if (index >= frames.length) {
                    finish();
                } else if (index != shown) {
                    shown = index;
                    frameShown = true;
                    view.setImage(new Image(new ByteArrayInputStream(frames[index])));
                }
            }
        };
        timer.start();
    }

    boolean hasFrame() {
        return frameShown;
    }

    void finish() {
        if (timer != null) timer.stop();
        if (loading != null) loading.cancel();
        loading = null;
        Runnable after = completion;
        completion = null;
        if (after != null) after.run();
    }
}
