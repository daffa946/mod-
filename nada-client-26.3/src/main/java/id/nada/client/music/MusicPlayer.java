package id.nada.client.music;

import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.Decoder;
import javazoom.jl.decoder.Header;
import javazoom.jl.decoder.SampleBuffer;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/** Plays MP3 files from a folder, plus direct MP3 links listed in links.txt. */
public class MusicPlayer {
    public record Track(String title, String source) {}

    private final Path folder;
    private List<Track> tracks = List.of();
    private int index;
    private Thread thread;
    private volatile int session;      // changes whenever playback is restarted or stopped
    private volatile boolean paused;
    private volatile float volume = 0.5f;
    private volatile long playedMs;
    private volatile String error;

    public MusicPlayer(Path folder) {
        this.folder = folder;
        reload();
    }

    public synchronized void reload() {
        List<Track> found = new ArrayList<>();
        try {
            Files.createDirectories(folder);
            try (Stream<Path> files = Files.list(folder)) {
                files.filter(f -> f.getFileName().toString().toLowerCase().endsWith(".mp3"))
                        .sorted()
                        .forEach(f -> {
                            String n = f.getFileName().toString();
                            found.add(new Track(n.substring(0, n.length() - 4), f.toString()));
                        });
            }
            // links.txt: one per line, "Title | https://..."
            Path links = folder.resolve("links.txt");
            if (Files.exists(links)) {
                for (String line : Files.readAllLines(links)) {
                    String[] p = line.split("\\|", 2);
                    if (p.length == 2 && p[1].trim().startsWith("http")) {
                        found.add(new Track(p[0].trim(), p[1].trim()));
                    }
                }
            }
        } catch (IOException e) {
            error = e.getMessage();
        }
        tracks = found;
        if (index >= tracks.size()) index = 0;
    }

    public synchronized Track current() { return tracks.isEmpty() ? null : tracks.get(index); }
    public boolean playing() { return thread != null && thread.isAlive(); }
    public boolean paused() { return paused; }
    public long playedMs() { return playedMs; }
    public String error() { return error; }
    public float volume() { return volume; }
    public void addVolume(float d) { volume = Math.max(0f, Math.min(1f, volume + d)); }

    public synchronized void toggle() {
        if (playing()) paused = !paused;
        else start();
    }

    public synchronized void skip(int step) {
        if (tracks.isEmpty()) return;
        index = Math.floorMod(index + step, tracks.size());
        start();
    }

    public synchronized void stop() {
        session++;
        paused = false;
        thread = null;
    }

    private synchronized void start() {
        stop();
        Track track = current();
        if (track == null) return;
        int mine = session;
        error = null;
        playedMs = 0;
        thread = new Thread(() -> play(track, mine), "nada-music");
        thread.setDaemon(true);
        thread.start();
    }

    private InputStream open(Track t) throws IOException {
        if (t.source().startsWith("http")) return URI.create(t.source()).toURL().openStream();
        return Files.newInputStream(Path.of(t.source()));
    }

    private void play(Track track, int mine) {
        SourceDataLine line = null;
        double ms = 0;
        try (InputStream in = new BufferedInputStream(open(track))) {
            Bitstream stream = new Bitstream(in);
            Decoder decoder = new Decoder();
            Header header;
            while (mine == session && (header = stream.readFrame()) != null) {
                SampleBuffer out = (SampleBuffer) decoder.decodeFrame(header, stream);
                if (line == null) {
                    AudioFormat format = new AudioFormat(out.getSampleFrequency(), 16, out.getChannelCount(), true, false);
                    line = AudioSystem.getSourceDataLine(format);
                    line.open(format);
                    line.start();
                }
                short[] samples = out.getBuffer();
                byte[] bytes = new byte[out.getBufferLength() * 2];
                for (int i = 0; i < out.getBufferLength(); i++) {
                    int s = (int) (samples[i] * volume);
                    bytes[i * 2] = (byte) s;
                    bytes[i * 2 + 1] = (byte) (s >> 8);
                }
                while (paused && mine == session) Thread.sleep(50);
                line.write(bytes, 0, bytes.length);
                ms += header.ms_per_frame();
                if (mine == session) playedMs = (long) ms;
                stream.closeFrame();
            }
            if (mine == session) {
                if (line != null) line.drain();
                synchronized (this) {
                    if (mine == session) skip(1); // auto next
                }
            }
        } catch (Exception e) {
            if (mine == session) error = e.getClass().getSimpleName() + ": " + e.getMessage();
        } finally {
            if (line != null) line.close();
        }
    }
}
