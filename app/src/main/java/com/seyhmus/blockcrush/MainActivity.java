
package com.seyhmus.blockcrush;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.RectF;
import android.view.View;
import android.view.MotionEvent;
import android.widget.Toast;
import java.util.Random;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(new GameView());
    }

    class GameView extends View {
        int[][] board = new int[10][10];
        Paint paint = new Paint(3);
        Random random = new Random();
        int score = 0;
        int best = 0;
        int selected = -1;
        int[][][] pieces = new int[3][3][3];

        GameView() {
            super(MainActivity.this);
            loadPieces();
        }

        void loadPieces() {
            for (int p = 0; p < 3; p++) {
                int type = random.nextInt(5);
                for (int y = 0; y < 3; y++)
                    for (int x = 0; x < 3; x++)
                        pieces[p][y][x] = 0;

                if (type == 0) {
                    pieces[p][1][0] = 1;
                    pieces[p][1][1] = 1;
                    pieces[p][1][2] = 1;
                } else if (type == 1) {
                    pieces[p][0][0] = 1;
                    pieces[p][1][0] = 1;
                    pieces[p][2][0] = 1;
                } else if (type == 2) {
                    pieces[p][0][0] = 1;
                    pieces[p][0][1] = 1;
                    pieces[p][1][0] = 1;
                    pieces[p][1][1] = 1;
                } else if (type == 3) {
                    pieces[p][0][0] = 1;
                    pieces[p][1][1] = 1;
                    pieces[p][2][2] = 1;
                } else {
                    pieces[p][0][0] = 1;
                    pieces[p][0][1] = 1;
                    pieces[p][1][1] = 1;
                    pieces[p][1][2] = 1;
                }
            }
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);
            c.drawColor(Color.rgb(18, 25, 43));

            paint.setColor(Color.WHITE);
            paint.setTextSize(58);
            c.drawText("BLOCK CRUSH", 35, 90, paint);

            paint.setTextSize(35);
            c.drawText("Puan: " + score, 35, 150, paint);
            c.drawText("Rekor: " + best, 35, 200, paint);

            float cell = (getWidth() - 30) / 10f;
            float top = 240;

            for (int y = 0; y < 10; y++) {
                for (int x = 0; x < 10; x++) {
                    float l = 15 + x * cell;
                    float t = top + y * cell;
                    paint.setColor(board[y][x] == 0
                            ? Color.rgb(43, 54, 75)
                            : Color.rgb(35, 190, 210));
                    c.drawRoundRect(
                            new RectF(l + 2, t + 2, l + cell - 2, t + cell - 2),
                            7, 7, paint);
                }
            }

            float pieceCell = getWidth() / 13f;
            for (int p = 0; p < 3; p++) {
                float startX = 15 + p * getWidth() / 3f;
                for (int y = 0; y < 3; y++)
                    for (int x = 0; x < 3; x++)
                        if (pieces[p][y][x] == 1) {
                            paint.setColor(Color.rgb(255, 180, 50));
                            float l = startX + x * pieceCell;
                            float t = top + cell * 10 + 55 + y * pieceCell;
                            c.drawRoundRect(new RectF(l + 2, t + 2,
                                    l + pieceCell - 2, t + pieceCell - 2),
                                    7, 7, paint);
                        }
            }

            paint.setColor(Color.WHITE);
            paint.setTextSize(25);
            c.drawText("Bir parçaya dokun, sonra tahtaya dokun",
                    15, getHeight() - 25, paint);
        }

        boolean canPlace(int p, int row, int col) {
            for (int y = 0; y < 3; y++)
                for (int x = 0; x < 3; x++)
                    if (pieces[p][y][x] == 1) {
                        int r = row + y;
                        int cl = col + x;
                        if (r < 0 || r >= 10 || cl < 0 || cl >= 10
                                || board[r][cl] != 0)
                            return false;
                    }
            return true;
        }

        void place(int p, int row, int col) {
            for (int y = 0; y < 3; y++)
                for (int x = 0; x < 3; x++)
                    if (pieces[p][y][x] == 1)
                        board[row + y][col + x] = 1;

            score += 10;
            clearLines();
            pieces[p] = new int[3][3];
            boolean empty = true;
            for (int i = 0; i < 3; i++)
                for (int y = 0; y < 3; y++)
                    for (int x = 0; x < 3; x++)
                        if (pieces[i][y][x] == 1) empty = false;

            if (empty) loadPieces();
            best = Math.max(best, score);
            invalidate();
        }

        void clearLines() {
            boolean[] rows = new boolean[10];
            boolean[] cols = new boolean[10];

            for (int y = 0; y < 10; y++) {
                rows[y] = true;
                for (int x = 0; x < 10; x++)
                    if (board[y][x] == 0) rows[y] = false;
            }

            for (int x = 0; x < 10; x++) {
                cols[x] = true;
                for (int y = 0; y < 10; y++)
                    if (board[y][x] == 0) cols[x] = false;
            }

            for (int y = 0; y < 10; y++)
                if (rows[y])
                    for (int x = 0; x < 10; x++) board[y][x] = 0;

            for (int x = 0; x < 10; x++)
                if (cols[x])
                    for (int y = 0; y < 10; y++) board[y][x] = 0;
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (e.getAction() != MotionEvent.ACTION_DOWN) return true;

            float cell = (getWidth() - 30) / 10f;
            float top = 240;

            if (e.getY() > top + cell * 10 + 35) {
                int p = (int)(e.getX() / (getWidth() / 3f));
                if (p >= 0 && p < 3) selected = p;
            } else if (e.getY() >= top && e.getY() < top + cell * 10
                    && selected >= 0) {
                int col = (int)((e.getX() - 15) / cell);
                int row = (int)((e.getY() - top) / cell);

                if (canPlace(selected, row, col)) {
                    place(selected, row, col);
                    selected = -1;
                } else {
                    Toast.makeText(MainActivity.this,
                            "Buraya yerleştirilemez!", Toast.LENGTH_SHORT).show();
                }
            }

            invalidate();
            return true;
        }
    }
}
