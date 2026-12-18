package com.example.brickblast;

import android.content.ClipData;
import android.content.Intent;
import android.os.Bundle;
import android.view.DragEvent;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class GameActivity extends AppCompatActivity {

    private TextView tvScore;
    private TextView tvHighScore;
    private GridLayout gridBoard;
    private FrameLayout slot1;
    private FrameLayout slot2;
    private FrameLayout slot3;

    private ScoreManager scoreManager;
    private SoundManager soundManager;
    private GameLogic gameLogic;
    private View[][] cellViews;

    private int selectedShapeIndex = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        scoreManager = new ScoreManager(this);
        soundManager = new SoundManager();
        gameLogic = new GameLogic();
        cellViews = new View[GameLogic.GRID_SIZE][GameLogic.GRID_SIZE];

        tvScore = findViewById(R.id.tv_score);
        tvHighScore = findViewById(R.id.tv_high_score);
        gridBoard = findViewById(R.id.grid_board);
        slot1 = findViewById(R.id.slot_block_1);
        slot2 = findViewById(R.id.slot_block_2);
        slot3 = findViewById(R.id.slot_block_3);
        Button btnRestart = findViewById(R.id.btn_restart);

        btnRestart.setOnClickListener(v -> restartGame());

        setupTraySlotListeners();
        setupBoardUI();
        updateBoardGridUI();
        renderBlockTray();
        updateScoresUI();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateScoresUI();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (soundManager != null) {
            soundManager.release();
        }
    }

    private void setupBoardUI() {
        gridBoard.removeAllViews();
        gridBoard.setRowCount(GameLogic.GRID_SIZE);
        gridBoard.setColumnCount(GameLogic.GRID_SIZE);

        gridBoard.post(() -> {
            int boardWidth = gridBoard.getWidth();
            if (boardWidth <= 0) {
                boardWidth = getResources().getDisplayMetrics().widthPixels - 96;
            }
            int totalMargins = GameLogic.GRID_SIZE * 6; // 3px left + 3px right per cell
            int cellSize = Math.max(40, (boardWidth - totalMargins) / GameLogic.GRID_SIZE);

            for (int r = 0; r < GameLogic.GRID_SIZE; r++) {
                for (int c = 0; c < GameLogic.GRID_SIZE; c++) {
                    final int row = r;
                    final int col = c;

                    View cellView = new View(GameActivity.this);
                    GridLayout.LayoutParams params = new GridLayout.LayoutParams(
                            GridLayout.spec(row, 1, 1f),
                            GridLayout.spec(col, 1, 1f)
                    );
                    params.width = cellSize;
                    params.height = cellSize;
                    params.setMargins(3, 3, 3, 3);
                    cellView.setLayoutParams(params);
                    cellView.setBackgroundResource(R.drawable.bg_cell_empty);

                    cellView.setOnClickListener(v -> onCellClicked(row, col));

                    cellViews[row][col] = cellView;
                    gridBoard.addView(cellView);
                }
            }
            updateBoardGridUI();
        });

        // Attach board-level OnDragListener for precise touch-to-grid mapping and ghost previews
        gridBoard.setOnDragListener((v, event) -> {
            int action = event.getAction();
            int draggedShapeIndex = -1;
            if (event.getLocalState() instanceof Integer) {
                draggedShapeIndex = (Integer) event.getLocalState();
            }

            float x = event.getX();
            float y = event.getY();

            int boardW = gridBoard.getWidth();
            int boardH = gridBoard.getHeight();

            if (boardW <= 0 || boardH <= 0) {
                return false;
            }

            float cellW = (float) boardW / GameLogic.GRID_SIZE;
            float cellH = (float) boardH / GameLogic.GRID_SIZE;

            int hoverCol = (int) (x / cellW);
            int hoverRow = (int) (y / cellH);

            List<Block> shapes = gameLogic.getCurrentShapes();
            Block draggedBlock = (draggedShapeIndex >= 0 && draggedShapeIndex < shapes.size()) ? shapes.get(draggedShapeIndex) : null;

            int anchorRow = hoverRow;
            int anchorCol = hoverCol;
            if (draggedBlock != null) {
                anchorRow = hoverRow - (draggedBlock.getRows() / 2);
                anchorCol = hoverCol - (draggedBlock.getCols() / 2);
            }

            switch (action) {
                case DragEvent.ACTION_DRAG_STARTED:
                    return true;

                case DragEvent.ACTION_DRAG_ENTERED:
                case DragEvent.ACTION_DRAG_LOCATION:
                    if (draggedShapeIndex != -1 && draggedBlock != null) {
                        showDragPreview(draggedShapeIndex, anchorRow, anchorCol);
                    }
                    return true;

                case DragEvent.ACTION_DRAG_EXITED:
                    clearDragPreview();
                    return true;

                case DragEvent.ACTION_DROP:
                    clearDragPreview();
                    if (draggedShapeIndex != -1 && draggedBlock != null) {
                        boolean success = gameLogic.placeBlock(draggedShapeIndex, anchorRow, anchorCol);
                        if (success) {
                            selectedShapeIndex = -1;
                            soundManager.playPlaceSound();
                            animateAndClearLines(() -> {
                                updateBoardGridUI();
                                renderBlockTray();
                                updateScoresUI();

                                if (gameLogic.isGameOver()) {
                                    triggerGameOver();
                                }
                            });
                        } else {
                            Toast.makeText(GameActivity.this, "Cannot place block here!", Toast.LENGTH_SHORT).show();
                        }
                    }
                    return true;

                case DragEvent.ACTION_DRAG_ENDED:
                    clearDragPreview();
                    return true;

                default:
                    break;
            }
            return false;
        });
    }

    private void setupTraySlotListeners() {
        setupSlotTouchAndClick(slot1, 0);
        setupSlotTouchAndClick(slot2, 1);
        setupSlotTouchAndClick(slot3, 2);
    }

    private void setupSlotTouchAndClick(FrameLayout slot, int shapeIndex) {
        slot.setOnClickListener(v -> selectShape(shapeIndex));

        slot.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                List<Block> shapes = gameLogic.getCurrentShapes();
                if (shapeIndex < shapes.size()) {
                    Block block = shapes.get(shapeIndex);
                    if (block != null && !block.isUsed()) {
                        selectShape(shapeIndex);
                        ClipData data = ClipData.newPlainText("shapeIndex", String.valueOf(shapeIndex));
                        View.DragShadowBuilder shadowBuilder = new View.DragShadowBuilder(v);
                        v.startDragAndDrop(data, shadowBuilder, shapeIndex, 0);
                        return true;
                    }
                }
            }
            return false;
        });
    }

    private void selectShape(int index) {
        List<Block> shapes = gameLogic.getCurrentShapes();
        if (index < 0 || index >= shapes.size()) {
            return;
        }

        Block selectedBlock = shapes.get(index);
        if (selectedBlock == null || selectedBlock.isUsed()) {
            Toast.makeText(this, "This shape has already been placed!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedShapeIndex == index) {
            selectedShapeIndex = -1;
        } else {
            selectedShapeIndex = index;
        }

        updateTraySlotHighlights();
    }

    private void onCellClicked(int row, int col) {
        if (selectedShapeIndex == -1) {
            Toast.makeText(this, "Tap or drag a shape below to select it first!", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = gameLogic.placeBlock(selectedShapeIndex, row, col);

        if (success) {
            selectedShapeIndex = -1;
            soundManager.playPlaceSound();
            animateAndClearLines(() -> {
                updateBoardGridUI();
                renderBlockTray();
                updateScoresUI();

                if (gameLogic.isGameOver()) {
                    triggerGameOver();
                }
            });
        } else {
            Toast.makeText(this, "Cannot place block here! Out of bounds or space occupied.", Toast.LENGTH_SHORT).show();
        }
    }

    private void animateAndClearLines(Runnable onComplete) {
        List<Integer> fullRows = gameLogic.getCompletedRows();
        List<Integer> fullCols = gameLogic.getCompletedColumns();

        if (fullRows.isEmpty() && fullCols.isEmpty()) {
            gameLogic.clearCompletedLines();
            onComplete.run();
            return;
        }

        // Play line clear success sound tone
        soundManager.playClearSound();

        // Flash completed rows and columns with clearing animation
        for (int r : fullRows) {
            for (int c = 0; c < GameLogic.GRID_SIZE; c++) {
                if (cellViews[r][c] != null) {
                    cellViews[r][c].setBackgroundResource(R.drawable.bg_cell_clearing);
                    cellViews[r][c].animate().scaleX(0.85f).scaleY(0.85f).setDuration(200);
                }
            }
        }
        for (int c : fullCols) {
            for (int r = 0; r < GameLogic.GRID_SIZE; r++) {
                if (cellViews[r][c] != null) {
                    cellViews[r][c].setBackgroundResource(R.drawable.bg_cell_clearing);
                    cellViews[r][c].animate().scaleX(0.85f).scaleY(0.85f).setDuration(200);
                }
            }
        }

        gridBoard.postDelayed(() -> {
            for (int r : fullRows) {
                for (int c = 0; c < GameLogic.GRID_SIZE; c++) {
                    if (cellViews[r][c] != null) {
                        cellViews[r][c].setScaleX(1.0f);
                        cellViews[r][c].setScaleY(1.0f);
                    }
                }
            }
            for (int c : fullCols) {
                for (int r = 0; r < GameLogic.GRID_SIZE; r++) {
                    if (cellViews[r][c] != null) {
                        cellViews[r][c].setScaleX(1.0f);
                        cellViews[r][c].setScaleY(1.0f);
                    }
                }
            }

            gameLogic.clearCompletedLines();
            onComplete.run();
        }, 250);
    }

    private void showDragPreview(int shapeIndex, int startRow, int startCol) {
        clearDragPreview();

        List<Block> shapes = gameLogic.getCurrentShapes();
        if (shapeIndex < 0 || shapeIndex >= shapes.size()) {
            return;
        }

        Block block = shapes.get(shapeIndex);
        if (block == null || block.isUsed()) {
            return;
        }

        boolean isValid = gameLogic.canPlaceBlock(block, startRow, startCol);
        int previewDrawable = isValid ? R.drawable.bg_cell_preview_valid : R.drawable.bg_cell_preview_invalid;

        int[][] shape = block.getShape();
        int rows = block.getRows();
        int cols = block.getCols();

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (shape[r][c] != 0) {
                    int targetRow = startRow + r;
                    int targetCol = startCol + c;
                    if (targetRow >= 0 && targetRow < GameLogic.GRID_SIZE && targetCol >= 0 && targetCol < GameLogic.GRID_SIZE) {
                        if (cellViews[targetRow][targetCol] != null) {
                            cellViews[targetRow][targetCol].setBackgroundResource(previewDrawable);
                        }
                    }
                }
            }
        }
    }

    private void clearDragPreview() {
        int[][] board = gameLogic.getBoard();
        for (int r = 0; r < GameLogic.GRID_SIZE; r++) {
            for (int c = 0; c < GameLogic.GRID_SIZE; c++) {
                if (cellViews[r][c] != null) {
                    int cellValue = board[r][c];
                    if (cellValue != 0) {
                        cellViews[r][c].setBackgroundResource(cellValue);
                    } else {
                        cellViews[r][c].setBackgroundResource(R.drawable.bg_cell_empty);
                    }
                }
            }
        }
    }

    private void renderBlockTray() {
        List<Block> shapes = gameLogic.getCurrentShapes();
        renderBlockInSlot(slot1, shapes.size() > 0 ? shapes.get(0) : null);
        renderBlockInSlot(slot2, shapes.size() > 1 ? shapes.get(1) : null);
        renderBlockInSlot(slot3, shapes.size() > 2 ? shapes.get(2) : null);

        updateTraySlotHighlights();
    }

    private void updateTraySlotHighlights() {
        slot1.setBackgroundResource(selectedShapeIndex == 0 ? R.drawable.bg_slot_selected : R.drawable.bg_slot_default);
        slot2.setBackgroundResource(selectedShapeIndex == 1 ? R.drawable.bg_slot_selected : R.drawable.bg_slot_default);
        slot3.setBackgroundResource(selectedShapeIndex == 2 ? R.drawable.bg_slot_selected : R.drawable.bg_slot_default);
    }

    private void renderBlockInSlot(FrameLayout slot, Block block) {
        slot.removeAllViews();
        if (block == null || block.isUsed()) {
            return;
        }

        int[][] shape = block.getShape();
        int rows = block.getRows();
        int cols = block.getCols();

        LinearLayout blockContainer = new LinearLayout(this);
        blockContainer.setOrientation(LinearLayout.VERTICAL);
        blockContainer.setGravity(Gravity.CENTER);

        int miniCellSize = (int) (getResources().getDisplayMetrics().density * 18);

        for (int r = 0; r < rows; r++) {
            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            rowLayout.setGravity(Gravity.CENTER);

            for (int c = 0; c < cols; c++) {
                View cell = new View(this);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(miniCellSize, miniCellSize);
                params.setMargins(2, 2, 2, 2);
                cell.setLayoutParams(params);

                if (shape[r][c] != 0) {
                    cell.setBackgroundResource(block.getDrawableResId());
                } else {
                    cell.setBackgroundResource(android.R.color.transparent);
                }
                rowLayout.addView(cell);
            }
            blockContainer.addView(rowLayout);
        }

        slot.addView(blockContainer);
    }

    private void restartGame() {
        gameLogic.resetGame();
        scoreManager.resetCurrentScore();
        selectedShapeIndex = -1;
        updateBoardGridUI();
        renderBlockTray();
        updateScoresUI();
        Toast.makeText(this, "Game Restarted!", Toast.LENGTH_SHORT).show();
    }

    private void updateBoardGridUI() {
        clearDragPreview();
    }

    private void updateScoresUI() {
        int currentScore = gameLogic.getCurrentScore();
        scoreManager.saveCurrentScore(currentScore);
        scoreManager.checkAndSaveHighScore(currentScore);

        tvScore.setText(String.valueOf(currentScore));
        tvHighScore.setText(String.valueOf(scoreManager.getHighScore()));
    }

    private void triggerGameOver() {
        Intent intent = new Intent(GameActivity.this, GameOverActivity.class);
        intent.putExtra(GameOverActivity.EXTRA_FINAL_SCORE, gameLogic.getCurrentScore());
        startActivity(intent);
        finish();
    }
}
