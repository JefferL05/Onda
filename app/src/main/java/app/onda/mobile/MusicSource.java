package app.onda.mobile;

import android.content.Context;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * One place music can come from. Screens and the playback service talk to
 * this interface instead of calling a concrete provider directly, so the
 * online source and the device library stay interchangeable and a future
 * provider is a new implementation, not a rewrite of the call sites.
 *
 * Implementations must not change behaviour of the underlying provider:
 * they delegate, they do not reinterpret results.
 */
interface MusicSource {
    /** Stable id: "online" or "local". */
    String id();

    /** True when this source is responsible for the given track url/uri. */
    boolean owns(String url);

    /** Search this source. Online honours the filter; local matches text. */
    List<YoutubeSearch.Result> search(String query, String filter, int limit) throws Exception;

    /** Resolve a track url into a playable stream description. */
    YoutubeAudio.Source resolve(String url, boolean preferHigh) throws Exception;
}

/** Online catalogue (existing extractor-backed search/stream resolution). */
final class OnlineMusicSource implements MusicSource {
    static final OnlineMusicSource INSTANCE = new OnlineMusicSource();

    private OnlineMusicSource() { }

    @Override public String id() { return "online"; }

    @Override public boolean owns(String url) {
        return url != null && (url.startsWith("http://") || url.startsWith("https://"));
    }

    @Override public List<YoutubeSearch.Result> search(String query, String filter, int limit) throws Exception {
        return YoutubeSearch.search(query, filter, limit);
    }

    @Override public YoutubeAudio.Source resolve(String url, boolean preferHigh) throws Exception {
        return YoutubeAudio.resolve(url, preferHigh);
    }
}

/** Music already on the device (MediaStore), read-only. */
final class LocalMusicSource implements MusicSource {
    private final Context context;

    LocalMusicSource(Context context) {
        this.context = context.getApplicationContext();
    }

    @Override public String id() { return "local"; }

    @Override public boolean owns(String url) {
        return url != null && url.startsWith("content://");
    }

    @Override public List<YoutubeSearch.Result> search(String query, String filter, int limit) {
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<YoutubeSearch.Result> out = new ArrayList<>();
        for (LocalMediaStore.Track track : LocalMediaStore.scan(context)) {
            if (!needle.isEmpty()
                    && !track.title.toLowerCase(Locale.ROOT).contains(needle)
                    && !track.artist.toLowerCase(Locale.ROOT).contains(needle)
                    && !track.album.toLowerCase(Locale.ROOT).contains(needle)) continue;
            out.add(new YoutubeSearch.Result(track.uri, track.title, track.artist, track.uri,
                    track.cover, track.duration / 1000, "track", track.album, 0));
            if (limit > 0 && out.size() >= limit) break;
        }
        return out;
    }

    @Override public YoutubeAudio.Source resolve(String url, boolean preferHigh) throws Exception {
        for (LocalMediaStore.Track track : LocalMediaStore.scan(context)) {
            if (track.uri.equals(url)) {
                return new YoutubeAudio.Source(track.uri, track.title, track.artist, track.cover,
                        "", 0, track.album, track.duration / 1000, new ArrayList<>());
            }
        }
        throw new IOException("Arquivo local não encontrado.");
    }
}

/** Picks the source responsible for a url; online is the default. */
final class MusicSources {
    private MusicSources() { }

    static MusicSource online() { return OnlineMusicSource.INSTANCE; }

    static MusicSource local(Context context) { return new LocalMusicSource(context); }

    static MusicSource forUrl(Context context, String url) {
        MusicSource local = local(context);
        return local.owns(url) ? local : online();
    }
}
