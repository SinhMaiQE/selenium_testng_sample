package com.crm.automation.core.reporting;

import org.monte.media.Format;
import org.monte.media.FormatKeys;
import org.monte.media.math.Rational;
import org.monte.screenrecorder.ScreenRecorder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.AWTException;
import java.awt.Dimension;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.monte.media.FormatKeys.EncodingKey;
import static org.monte.media.FormatKeys.FrameRateKey;
import static org.monte.media.FormatKeys.KeyFrameIntervalKey;
import static org.monte.media.FormatKeys.MIME_AVI;
import static org.monte.media.FormatKeys.MediaTypeKey;
import static org.monte.media.FormatKeys.MimeTypeKey;
import static org.monte.media.VideoFormatKeys.CompressorNameKey;
import static org.monte.media.VideoFormatKeys.DepthKey;
import static org.monte.media.VideoFormatKeys.ENCODING_AVI_TECHSMITH_SCREEN_CAPTURE;
import static org.monte.media.VideoFormatKeys.QualityKey;

/**
 * Desktop screen recording (Monte). Only meaningful for a local, non-headless browser on a machine with a display.
 * Each recording writes to its own uniquely named file, so parallel threads no longer overwrite each other.
 * Note: it records the whole screen, so with several parallel browsers every video shows all of them.
 */
public final class VideoRecorder {

    private static final Logger LOG = LoggerFactory.getLogger(VideoRecorder.class);
    private static final Path VIDEO_DIR = Paths.get("target", "videos");
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");
    private static final ThreadLocal<ScreenRecorder> RECORDER = new ThreadLocal<>();

    private VideoRecorder() {
    }

    public static boolean isSupported() {
        return !GraphicsEnvironment.isHeadless();
    }

    public static void start(String testName) {
        if (!isSupported()) {
            LOG.debug("No display available, video recording skipped");
            return;
        }
        try {
            Files.createDirectories(VIDEO_DIR);
            File target = VIDEO_DIR.resolve(AllureAttachments.safe(testName) + "_"
                    + LocalDateTime.now().format(TS) + "_t" + Thread.currentThread().getId() + ".avi").toFile();

            GraphicsConfiguration gc = GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice().getDefaultConfiguration();
            Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();

            ScreenRecorder recorder = new SingleFileRecorder(gc, new Rectangle(0, 0, screen.width, screen.height), target);
            recorder.start();
            RECORDER.set(recorder);
        } catch (IOException | AWTException | RuntimeException e) {
            LOG.warn("Could not start video recording for {}", testName, e);
        }
    }

    /** Stops recording; attaches the video when {@code keep} is true, otherwise deletes it. */
    public static void stop(boolean keep) {
        ScreenRecorder recorder = RECORDER.get();
        if (recorder == null) {
            return;
        }
        try {
            recorder.stop();
            for (File f : recorder.getCreatedMovieFiles()) {
                if (keep) {
                    AllureAttachments.video(f.toPath());
                } else {
                    Files.deleteIfExists(f.toPath());
                }
            }
        } catch (IOException | RuntimeException e) {
            LOG.warn("Could not stop video recording", e);
        } finally {
            RECORDER.remove();
        }
    }

    /** Writes to one fixed file instead of Monte's second-resolution timestamp name. */
    private static final class SingleFileRecorder extends ScreenRecorder {
        private final File target;

        SingleFileRecorder(GraphicsConfiguration gc, Rectangle area, File target) throws IOException, AWTException {
            super(gc, area,
                    new Format(MediaTypeKey, FormatKeys.MediaType.FILE, MimeTypeKey, MIME_AVI),
                    new Format(MediaTypeKey, FormatKeys.MediaType.VIDEO,
                            EncodingKey, ENCODING_AVI_TECHSMITH_SCREEN_CAPTURE,
                            CompressorNameKey, ENCODING_AVI_TECHSMITH_SCREEN_CAPTURE,
                            DepthKey, 24,
                            FrameRateKey, Rational.valueOf(15),
                            QualityKey, 1.0f,
                            KeyFrameIntervalKey, 15 * 60),
                    new Format(MediaTypeKey, FormatKeys.MediaType.VIDEO, EncodingKey, "black",
                            FrameRateKey, Rational.valueOf(30)),
                    null,
                    target.getParentFile());
            this.target = target;
        }

        @Override
        protected File createMovieFile(Format fileFormat) {
            return target;
        }
    }
}
