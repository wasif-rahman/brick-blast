package com.example.brickblast.ui.game;

import com.example.brickblast.utils.ThemeHelper;
import com.example.brickblast.R;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Build;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.example.brickblast.ui.BaseActivity;
import androidx.activity.OnBackPressedCallback;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;

import com.example.brickblast.databinding.ActivityGameBinding;
import com.example.brickblast.game.BlockView;
import com.example.brickblast.game.GameLogic;
import com.example.brickblast.model.Block;
import com.example.brickblast.model.MoveResult;
import com.example.brickblast.utils.InsetsHelper;
import com.example.brickblast.utils.ScoreManager;
import com.example.brickblast.utils.SettingsManager;
import com.example.brickblast.utils.SoundManager;
import com.example.brickblast.utils.VibrationHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.List;
import java.util.ArrayList;

/**
 * The game screen.
 *
 * VIEW BINDING: instead of calling findViewById() for every view, Android
 * generates the class ActivityGameBinding from activity_game.xml. It has one
 * field per view with an id (binding.boardView, binding.tvScore ...).
 * It is type-safe (no casting) and null-safe (no wrong ids).
 *
 * DRAG AND DROP: when you touch a piece in the tray we create a full-size
 * copy of it (the "floating piece") inside drag_layer. It follows your finger,
 * a little ABOVE it so your finger does not hide it. The board shows a ghost
 * of where it will land. When you lift your finger we place it, or fly it back.
 */
public class GameActivity extends BaseActivity {

    // Extras sent to GameOverActivity with putExtra()
    public static final String EXTRA_SCORE = "extra_score";
    public static final String EXTRA_LINES = "extra_lines";
    public static final String EXTRA_BEST_COMBO = "extra_best_combo";
    public static final String EXTRA_BEST_STREAK = "extra_best_streak";
    public static final String EXTRA_MOVES = "extra_moves";

    private ActivityGameBinding binding;
    private GameLogic gameLogic;
    private ScoreManager scoreManager;
    private SettingsManager settings;
    private SoundManager soundManager;
    private VibrationHelper vibration;

    private BlockView[] trayViews;
    private FrameLayout[] traySlots;

    // ---- Drag state ----
    private int draggingIndex = -1;       // which piece (0..2) is being dragged, -1 = none
    private BlockView floatingPiece;      // the full-size copy that follows the finger
    private int targetRow = -1;           // board square under the piece's top-left corner
    private int targetCol = -1;
    private boolean targetValid = false;

    private int displayedScore = 0;
    private boolean gameOverShown = false;
    private final Runnable gameOverRunnable = this::triggerGameOver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGameBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        InsetsHelper.applySystemBarPadding(binding.getRoot());

        gameLogic = new GameLogic();
        scoreManager = new ScoreManager(this);
        settings = new SettingsManager(this);
        soundManager = new SoundManager(this);
        vibration = new VibrationHelper(this);

        binding.boardView.setGameLogic(gameLogic);
        trayViews = new BlockView[]{binding.blockView1, binding.blockView2, binding.blockView3};
        traySlots = new FrameLayout[]{binding.slot1, binding.slot2, binding.slot3};

        setupTopBar();
        for (int i = 0; i < traySlots.length; i++) {
            setupSlotTouch(i);
        }

        protectTrayFromBackGesture();

        // BACK (gesture or button): ask first, so a game is never lost by accident
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                confirmLeave();
            }
        });

        updateScoreUI(false);
        // Wait until the layout is measured so we know the slot sizes, then draw the pieces
        binding.getRoot().post(this::renderTray);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        soundManager.release();
    }

    // =====================================================================
    //  Top bar buttons
    // =====================================================================

    private void setupTopBar() {
        binding.btnBack.setOnClickListener(v -> confirmLeave());

        binding.btnSound.setOnClickListener(v -> {
            settings.setSoundOn(!settings.isSoundOn());
            updateToggleIcons();
        });

        binding.btnVibration.setOnClickListener(v -> {
            settings.setVibrationOn(!settings.isVibrationOn());
            updateToggleIcons();
            vibration.medium();   // tiny buzz so the player feels it is ON
        });

        binding.btnRestart.setOnClickListener(v ->
                new MaterialAlertDialogBuilder(this)
                        .setTitle(R.string.restart_title)
                        .setMessage(R.string.restart_message)
                        .setNegativeButton(R.string.cancel, null)
                        .setPositiveButton(R.string.restart, (d, w) -> restartGame())
                        .show());

        updateToggleIcons();
    }

    /** Leave straight away if nothing was played yet, otherwise ask first. */
    private void confirmLeave() {
        if (gameLogic.getMovesMade() == 0 || gameOverShown) {
            finish();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.leave_title)
                .setMessage(R.string.leave_message)
                .setNegativeButton(R.string.keep_playing, null)
                .setPositiveButton(R.string.leave, (d, w) -> finish())
                .show();
    }

    /**
     * On gesture navigation, swiping in from the left/right screen edge means "Back".
     * The tray pieces sit near those edges, so starting a drag there could close the game.
     * We tell Android not to use edge-swipes as Back over the tray (Android 10+).
     */
    private void protectTrayFromBackGesture() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return;
        binding.tray.addOnLayoutChangeListener((v, left, top, right, bottom, oldL, oldT, oldR, oldB) -> {
            List<Rect> rects = new ArrayList<>();
            rects.add(new Rect(0, 0, v.getWidth(), v.getHeight()));
            v.setSystemGestureExclusionRects(rects);
        });
    }

    private void updateToggleIcons() {
        binding.btnSound.setImageResource(settings.isSoundOn() ? R.drawable.ic_volume_on : R.drawable.ic_volume_off);
        binding.btnSound.setAlpha(settings.isSoundOn() ? 1f : 0.45f);
        binding.btnVibration.setAlpha(settings.isVibrationOn() ? 1f : 0.35f);
    }

    private void restartGame() {
        binding.getRoot().removeCallbacks(gameOverRunnable);   // cancel a pending game over
        gameLogic.resetGame();
        gameOverShown = false;
        binding.boardView.clearPreview();
        binding.boardView.invalidate();
        updateScoreUI(false);
        renderTray();
    }

    // =====================================================================
    //  Tray (the 3 pieces at the bottom)
    // =====================================================================

    private void renderTray() {
        for (int i = 0; i < trayViews.length; i++) {
            Block block = gameLogic.getShape(i);
            BlockView view = trayViews[i];
            if (block == null || block.isUsed()) {
                view.setVisibility(View.INVISIBLE);
                continue;
            }
            boolean isNewPiece = view.getBlock() != block;
            view.setBlock(block, getTrayCellSize(i));
            view.setVisibility(View.VISIBLE);
            // Pieces that fit nowhere are shown faded
            view.setAlpha(gameLogic.canPlaceAnywhere(block) ? 1f : 0.3f);

            if (isNewPiece) {
                // Small "appear" animation for newly dealt pieces
                view.setScaleX(0.4f);
                view.setScaleY(0.4f);
                view.animate().scaleX(1f).scaleY(1f).setDuration(260)
                        .setStartDelay(i * 70L)
                        .setInterpolator(new OvershootInterpolator()).start();
            }
        }
    }

    /** Tray squares are small, so even a 5-long piece fits in its slot. */
    private float getTrayCellSize(int slotIndex) {
        float maxSize = dp(22);
        int slotWidth = traySlots[slotIndex].getWidth();
        if (slotWidth <= 0) return dp(18);
        return Math.min(maxSize, (slotWidth - dp(12)) / 5f);
    }

    // =====================================================================
    //  Drag and drop (custom, using onTouch)
    // =====================================================================

    @SuppressLint("ClickableViewAccessibility")
    private void setupSlotTouch(int index) {
        traySlots[index].setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    return startDrag(index, event);
                case MotionEvent.ACTION_MOVE:
                    if (draggingIndex == index) moveFloatingPiece(event.getRawX(), event.getRawY());
                    return true;
                case MotionEvent.ACTION_UP:
                    if (draggingIndex == index) endDrag();
                    v.performClick();
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    if (draggingIndex == index) cancelDrag();
                    return true;
                default:
                    return false;
            }
        });
    }

    private boolean startDrag(int index, MotionEvent event) {
        Block block = gameLogic.getShape(index);
        if (draggingIndex != -1 || block == null || block.isUsed() || gameOverShown) {
            return false;
        }
        draggingIndex = index;
        targetValid = false;

        // Create the full-size floating piece (same square size as the board)
        float cellSize = binding.boardView.getCellSize();
        floatingPiece = new BlockView(this);
        floatingPiece.setBlock(block, cellSize);
        int width = (int) (block.getCols() * cellSize);
        int height = (int) (block.getRows() * cellSize);
        binding.dragLayer.addView(floatingPiece, new FrameLayout.LayoutParams(width, height));

        // Grows from the tray size to full size, from its bottom centre
        floatingPiece.setPivotX(width / 2f);
        floatingPiece.setPivotY(height);
        float startScale = getTrayCellSize(index) / cellSize;
        floatingPiece.setScaleX(startScale);
        floatingPiece.setScaleY(startScale);
        floatingPiece.animate().scaleX(1f).scaleY(1f).setDuration(120).start();

        trayViews[index].setVisibility(View.INVISIBLE);
        moveFloatingPiece(event.getRawX(), event.getRawY());
        vibration.light();
        return true;
    }

    /** Puts the floating piece above the finger and updates the ghost preview on the board. */
    private void moveFloatingPiece(float rawX, float rawY) {
        if (floatingPiece == null) return;
        Block block = gameLogic.getShape(draggingIndex);
        float cellSize = binding.boardView.getCellSize();
        float width = block.getCols() * cellSize;
        float height = block.getRows() * cellSize;

        // Screen position of the drag layer (to turn screen coordinates into layer coordinates)
        int[] layerPos = new int[2];
        binding.dragLayer.getLocationOnScreen(layerPos);

        // Piece is centred on the finger horizontally and sits LIFT pixels above it
        float lift = dp(36);
        float left = rawX - width / 2f;
        float top = rawY - height - lift;
        floatingPiece.setX(left - layerPos[0]);
        floatingPiece.setY(top - layerPos[1]);

        // Which board square is under the CENTRE of the piece's top-left square?
        int[] cell = binding.boardView.screenPointToCell(left + cellSize / 2f, top + cellSize / 2f);
        targetRow = cell[0];
        targetCol = cell[1];
        targetValid = gameLogic.canPlaceBlock(block, targetRow, targetCol);

        if (targetValid) {
            binding.boardView.showPreview(block, targetRow, targetCol);
        } else {
            binding.boardView.clearPreview();
        }
    }

    private void endDrag() {
        binding.boardView.clearPreview();
        if (targetValid) {
            int index = draggingIndex;
            removeFloatingPiece();
            draggingIndex = -1;
            performMove(index, targetRow, targetCol);
        } else {
            // Not a valid spot: buzz only if the piece was over the board
            if (targetRow >= -1 && targetRow <= GameLogic.GRID_SIZE
                    && targetCol >= -1 && targetCol <= GameLogic.GRID_SIZE) {
                vibration.error();
                soundManager.playInvalid();
            }
            cancelDrag();
        }
    }

    /** Fly the floating piece back to its slot, then show the tray piece again. */
    private void cancelDrag() {
        binding.boardView.clearPreview();
        int index = draggingIndex;
        if (floatingPiece == null || index == -1) {
            draggingIndex = -1;
            return;
        }
        BlockView piece = floatingPiece;
        floatingPiece = null;
        draggingIndex = -1;

        int[] slotPos = new int[2];
        int[] layerPos = new int[2];
        traySlots[index].getLocationOnScreen(slotPos);
        binding.dragLayer.getLocationOnScreen(layerPos);
        float slotCenterX = slotPos[0] - layerPos[0] + traySlots[index].getWidth() / 2f;
        float slotCenterY = slotPos[1] - layerPos[1] + traySlots[index].getHeight() / 2f;
        float scale = getTrayCellSize(index) / binding.boardView.getCellSize();

        piece.setPivotX(piece.getWidth() / 2f);
        piece.setPivotY(piece.getHeight() / 2f);
        piece.animate()
                .x(slotCenterX - piece.getWidth() / 2f)
                .y(slotCenterY - piece.getHeight() / 2f)
                .scaleX(scale).scaleY(scale)
                .setDuration(180)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(() -> {
                    binding.dragLayer.removeView(piece);
                    trayViews[index].setVisibility(View.VISIBLE);
                })
                .start();
    }

    private void removeFloatingPiece() {
        if (floatingPiece != null) {
            binding.dragLayer.removeView(floatingPiece);
            floatingPiece = null;
        }
    }

    // =====================================================================
    //  Placing a piece: logic + feedback (animation, sound, vibration, text)
    // =====================================================================

    private void performMove(int index, int row, int col) {
        MoveResult result = gameLogic.placeBlock(index, row, col);
        if (result == null) return;

        binding.boardView.playPlaceAnimation(result.getPlacedCells());

        if (result.getLinesCleared() > 0) {
            binding.boardView.playClearAnimation(result.getClearedCells());
            if (result.getLinesCleared() >= 2 || result.getStreak() >= 2) {
                soundManager.playCombo();
                vibration.strong();
            } else {
                soundManager.playClear();
                vibration.medium();
            }
            showBanner(result);
        } else {
            soundManager.playPlace();
            vibration.light();
        }

        showPointsPopup(result.getPoints(), row, col);
        updateScoreUI(true);
        renderTray();

        if (gameLogic.isGameOver()) {
            gameOverShown = true;
            // Wait so the player can see the last move, then go to Game Over
            binding.getRoot().postDelayed(gameOverRunnable, 1100);
        }
    }

    private void updateScoreUI(boolean animate) {
        int newScore = gameLogic.getScore();
        int best = Math.max(scoreManager.getHighScore(), newScore);
        binding.tvBest.setText(String.valueOf(best));

        if (animate && newScore != displayedScore) {
            // Count up from the old score to the new score
            ValueAnimator counter = ValueAnimator.ofInt(displayedScore, newScore);
            counter.setDuration(400);
            counter.addUpdateListener(a -> binding.tvScore.setText(String.valueOf(a.getAnimatedValue())));
            counter.start();
            binding.tvScore.animate().scaleX(1.15f).scaleY(1.15f).setDuration(120)
                    .withEndAction(() -> binding.tvScore.animate().scaleX(1f).scaleY(1f).setDuration(160).start())
                    .start();
        } else {
            binding.tvScore.setText(String.valueOf(newScore));
        }
        displayedScore = newScore;

        int streak = gameLogic.getStreak();
        if (streak >= 2) {
            binding.tvStreak.setText(getString(R.string.streak_format, streak));
            binding.tvStreak.setVisibility(View.VISIBLE);
        } else {
            binding.tvStreak.setVisibility(View.INVISIBLE);
        }
    }

    /** "+12" text that floats up from where the piece was placed. */
    private void showPointsPopup(int points, int row, int col) {
        // Small label: card-coloured background + normal text colour, so it is readable on any block
        TextView popup = makeBadge("+" + points, 18,
                ThemeHelper.color(this, R.attr.bb_card), ThemeHelper.color(this, R.attr.bb_text));
        float cellSize = binding.boardView.getCellSize();
        int[] boardPos = new int[2];
        int[] layerPos = new int[2];
        binding.boardView.getLocationOnScreen(boardPos);
        binding.dragLayer.getLocationOnScreen(layerPos);
        float x = boardPos[0] - layerPos[0] + binding.boardView.getPaddingLeft() + (col + 0.5f) * cellSize;
        float y = boardPos[1] - layerPos[1] + binding.boardView.getPaddingTop() + row * cellSize;

        // WRAP_CONTENT is important: without it a FrameLayout child fills the whole screen,
        // and the label's background would cover the game like a big dark panel.
        binding.dragLayer.addView(popup, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT));
        popup.post(() -> {
            popup.setX(x - popup.getWidth() / 2f);
            popup.setY(y - popup.getHeight() / 2f);
            popup.animate().translationYBy(-dp(70)).alpha(0f).setDuration(900)
                    .withEndAction(() -> binding.dragLayer.removeView(popup)).start();
        });
    }

    /** Big text in the middle of the board: COMBO / STREAK / PERFECT. */
    private void showBanner(MoveResult result) {
        String text;
        int color;
        if (result.isPerfectClear()) {
            text = getString(R.string.perfect_clear);
            color = ThemeHelper.color(this, R.attr.bb_gold);
        } else if (result.getLinesCleared() >= 2) {
            text = getString(R.string.combo_format, result.getLinesCleared());
            color = ThemeHelper.color(this, R.attr.bb_highlight);
        } else if (result.getStreak() >= 2) {
            text = getString(R.string.streak_format, result.getStreak());
            color = ThemeHelper.color(this, R.attr.bb_warm);
        } else {
            text = getString(R.string.nice);
            color = ThemeHelper.color(this, R.attr.bb_success);
        }

        // Solid coloured label with black or white text (whichever is easier to read)
        TextView banner = makeBadge(text, 30, color, readableTextOn(color));
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        binding.dragLayer.addView(banner, params);
        banner.setScaleX(0.3f);
        banner.setScaleY(0.3f);
        banner.setAlpha(0f);
        banner.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(260)
                .setInterpolator(new OvershootInterpolator(2f))
                .withEndAction(() -> banner.animate().alpha(0f).translationYBy(-dp(40))
                        .setStartDelay(450).setDuration(350)
                        .withEndAction(() -> binding.dragLayer.removeView(banner)).start())
                .start();
    }

    /**
     * Text inside a rounded "pill" with a solid background. Drawing text straight on the board
     * was hard to read when the blocks underneath had a similar colour.
     */
    private TextView makeBadge(String text, int sizeSp, int backgroundColor, int textColor) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(textColor);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        tv.setTypeface(androidx.core.content.res.ResourcesCompat.getFont(this, R.font.poppins_extrabold));
        tv.setPadding((int) dp(18), (int) dp(6), (int) dp(18), (int) dp(6));

        GradientDrawable pill = new GradientDrawable();
        pill.setColor(backgroundColor);
        pill.setCornerRadius(dp(40));
        pill.setStroke((int) dp(2), ThemeHelper.color(this, R.attr.bb_card_stroke));
        tv.setBackground(pill);
        tv.setElevation(dp(8));       // soft shadow lifts it above the blocks
        return tv;
    }

    /** Dark text on light colours, white text on dark colours. */
    private int readableTextOn(int backgroundColor) {
        return ColorUtils.calculateLuminance(backgroundColor) > 0.4
                ? Color.parseColor("#1A1D13") : Color.WHITE;
    }

    private void triggerGameOver() {
        if (isFinishing()) return;
        soundManager.playGameOver();
        vibration.strong();

        // Send the results to the Game Over screen with putExtra()
        Intent intent = new Intent(this, GameOverActivity.class);
        intent.putExtra(EXTRA_SCORE, gameLogic.getScore());
        intent.putExtra(EXTRA_LINES, gameLogic.getTotalLinesCleared());
        intent.putExtra(EXTRA_BEST_COMBO, gameLogic.getBestCombo());
        intent.putExtra(EXTRA_BEST_STREAK, gameLogic.getBestStreak());
        intent.putExtra(EXTRA_MOVES, gameLogic.getMovesMade());
        startActivity(intent);
        finish();
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }
}
