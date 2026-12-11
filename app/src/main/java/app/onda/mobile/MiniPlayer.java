package app.onda.mobile;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

/**
 * Persistent bottom player. Reads the shared PlayerController snapshot, so it
 * is always truthful across tabs and never sends a command into the void.
 */
final class MiniPlayer {
    private final MainActivity host;
    private final PlayerController player;
    private final Runnable expand;
    private final LinearLayout shell;
    private final LinearLayout bar;
    private final LinearLayout progressTrack;
    private final View progressFill;
    private final ImageView cover;
    private final TextView title;
    private final TextView subtitle;
    private final ImageView playIcon;
    private final ImageView nextIcon;
    private final ImageView likeIcon;

    MiniPlayer(MainActivity host, PlayerController player, Runnable expand) {
        this.host = host;
        this.player = player;
        this.expand = expand;
        Context context = host;
        shell = Ui.column(context);
        shell.setPadding(Ui.dp(context, 10), Ui.dp(context, 4), Ui.dp(context, 10), Ui.dp(context, 8));

        bar = Ui.row(context);
        bar.setPadding(Ui.dp(context, 8), Ui.dp(context, 8), Ui.dp(context, 6), Ui.dp(context, 8));
        // Elevated tone (S3 over BG) + strong border + shadow: reads as floating.
        bar.setBackground(Ui.surfaceStrong(context, Ui.S3, Ui.RADIUS_L));
        bar.setElevation(Ui.dp(context, 4));
        cover = Ui.cover(context, 44, Ui.RADIUS_S);
        bar.addView(cover);
        LinearLayout words = Ui.column(context);
        words.setPadding(Ui.dp(context, 12), 0, Ui.dp(context, 6), 0);
        title = Ui.title(context, "", Ui.TEXT_BODY, Ui.TEXT);
        title.setMaxLines(1);
        words.addView(title);
        subtitle = Ui.meta(context, "");
        subtitle.setPadding(0, Ui.dp(context, 2), 0, 0);
        words.addView(subtitle);
        bar.addView(words, new LinearLayout.LayoutParams(0, -2, 1));
        likeIcon = Widgets.iconButton(context, Glyph.HEART_BORDER, Ui.TEXT3, 18);
        likeIcon.setContentDescription("Curtir");
        likeIcon.setOnClickListener(Widgets.debounced(v -> {
            LibraryStore.Track track = LibraryStore.shared(context).find(player.state().url);
            if (track == null) return;
            LibraryStore.shared(context).toggleLike(track);
            update();
        }));
        bar.addView(likeIcon, new LinearLayout.LayoutParams(Ui.dp(context, 48), Ui.dp(context, 48)));
        playIcon = Glyph.view(context, Glyph.PLAY, 22, Ui.BG);
        LinearLayout playButton = Ui.column(context);
        playButton.setGravity(Gravity.CENTER);
        playButton.setBackground(Ui.aurora(context, Ui.RADIUS_PILL));
        playButton.addView(playIcon);
        Ui.ripple(playButton, Ui.RADIUS_PILL);
        playButton.setContentDescription("Ouvir ou pausar");
        playButton.setOnClickListener(Widgets.debounced(v -> player.toggle()));
        bar.addView(playButton, new LinearLayout.LayoutParams(Ui.dp(context, 48), Ui.dp(context, 48)));
        nextIcon = Widgets.iconButton(context, Glyph.NEXT, Ui.TEXT2, 20);
        nextIcon.setContentDescription("Próxima música");
        nextIcon.setOnClickListener(Widgets.debounced(v -> player.next()));
        bar.addView(nextIcon, new LinearLayout.LayoutParams(Ui.dp(context, 48), Ui.dp(context, 48)));
        bar.setOnClickListener(v -> expand.run());
        bar.setContentDescription("Abrir o player");
        Ui.ripple(bar, Ui.RADIUS_L);
        Ui.roundClip(bar, Ui.RADIUS_L); // outline for the elevation shadow

        progressTrack = Ui.row(context);
        progressTrack.setBackgroundColor(Ui.S1);
        progressFill = new View(context);
        progressFill.setBackgroundColor(Ui.CYAN);
        progressTrack.addView(progressFill, new LinearLayout.LayoutParams(0, Ui.dp(context, 2), 0));

        shell.addView(progressTrack, new LinearLayout.LayoutParams(-1, Ui.dp(context, 2)));
        shell.addView(bar);
        host.rootMiniHost().addView(shell, new LinearLayout.LayoutParams(-1, -2));
        update();
    }

    void layout() { update(); }

    void setVisible(boolean visible) {
        if (visible) update();
        else shell.setVisibility(View.GONE);
    }

    void collapse() {
        if (host.browserVisible()) return;
        setVisible(true);
    }

    void update() {
        PlayerController.State state = player.state();
        shell.setVisibility(state.hasTrack ? View.VISIBLE : View.GONE);
        if (!state.hasTrack) return;
        if (!state.title.equals(title.getText().toString())) title.setText(state.title);
        String detail;
        if (state.loading || state.buffering) {
            detail = "Carregando áudio…";
        } else {
            detail = state.artist.isEmpty() ? state.status : state.artist;
        }
        subtitle.setText(detail);
        cover.setTag(null);
        CoverCache.with(host).load(cover, state.cover);
        playIcon.setImageDrawable(Glyph.drawable(
                state.playing || (state.loading && state.playing) ? Glyph.PAUSE : Glyph.PLAY, Ui.BG, true));
        likeIcon.setImageDrawable(Glyph.drawable(state.liked ? Glyph.HEART : Glyph.HEART_BORDER, state.liked ? Ui.CYAN : Ui.TEXT3));
        likeIcon.setContentDescription(state.liked ? "Música curtida" : "Curtir");
        updatePosition();
    }

    void updatePosition() {
        PlayerController.State state = player.state();
        int percent = state.progressPercent();
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) progressFill.getLayoutParams();
        int width = progressTrack.getWidth();
        params.width = Math.max(0, width * percent / 100);
        params.weight = 0;
        progressFill.setLayoutParams(params);
    }
}
