package com.example.brickblast;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.brickblast.game.GameLogic;
import com.example.brickblast.model.Block;
import com.example.brickblast.model.MoveResult;

import org.junit.Before;
import org.junit.Test;

/** Unit tests for the game rules (they run on the computer, no phone needed). */
public class GameLogicTest {

    private GameLogic game;

    @Before
    public void setUp() {
        game = new GameLogic();
    }

    /** Puts a 1x1 block in slot 0 and places it at (row, col). */
    private MoveResult placeSingle(int row, int col) {
        game.getCurrentShapes().set(0, new Block(new int[][]{{1}}, 1));
        return game.placeBlock(0, row, col);
    }

    @Test
    public void cannotPlaceOutsideBoard() {
        Block line = new Block(new int[][]{{1, 1, 1}}, 2);
        assertFalse(game.canPlaceBlock(line, 0, 6));   // would stick out on the right
        assertTrue(game.canPlaceBlock(line, 0, 5));
    }

    @Test
    public void cannotPlaceOnTopOfAnotherBlock() {
        placeSingle(3, 3);
        game.getCurrentShapes().set(0, new Block(new int[][]{{1}}, 1));
        assertNull(game.placeBlock(0, 3, 3));
    }

    @Test
    public void fillingARowClearsItAndGivesTenPoints() {
        placeSingle(5, 5);                              // one extra block, so the board is not empty after the clear
        for (int c = 0; c < 7; c++) {
            assertNotNull(placeSingle(0, c));
        }
        assertEquals(8, game.getScore());               // 1 point per square

        MoveResult last = placeSingle(0, 7);
        assertEquals(1, last.getLinesCleared());
        assertFalse(last.isPerfectClear());
        assertEquals(1 + 10, last.getPoints());         // square + 1 line
        assertEquals(0, game.getBoard()[0][0]);         // row is empty again
        assertEquals(1, game.getBoard()[5][5] == 0 ? 0 : 1);
    }

    @Test
    public void clearingTheWholeBoardGivesPerfectClearBonus() {
        for (int c = 0; c < 7; c++) placeSingle(0, c);
        MoveResult last = placeSingle(0, 7);
        assertTrue(last.isPerfectClear());
        assertEquals(1 + 10 + 100, last.getPoints());
    }

    @Test
    public void clearingTwoLinesAtOnceIsACombo() {
        // Fill row 0 and column 0 except the corner (0,0)
        for (int i = 1; i < 8; i++) {
            placeSingle(0, i);
            placeSingle(i, 0);
        }
        MoveResult result = placeSingle(0, 0);          // completes BOTH lines
        assertEquals(2, result.getLinesCleared());
        // 1 square + 10 x 2 x 2 = 41, plus 100 for an empty board
        assertTrue(result.isPerfectClear());
        assertEquals(1 + 40 + 100, result.getPoints());
    }

    @Test
    public void streakGrowsOnBackToBackClears() {
        for (int c = 0; c < 8; c++) placeSingle(0, c);  // clear row 0 -> streak 1
        for (int c = 0; c < 7; c++) placeSingle(1, c);  // these moves clear nothing -> streak 0
        assertEquals(0, game.getStreak());
        placeSingle(1, 7);                              // clear row 1 -> streak 1
        assertEquals(1, game.getStreak());
    }

    @Test
    public void shapeLibraryHasManyShapes() {
        assertTrue(Block.getShapeCount() >= 25);
    }
}
