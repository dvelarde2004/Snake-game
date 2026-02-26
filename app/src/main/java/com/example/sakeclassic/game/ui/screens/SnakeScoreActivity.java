package com.example.sakeclassic.game.ui.screens;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.ImageView;

import com.example.sakeclassic.R;
import com.example.sakeclassic.game.model.data.User;
import com.example.sakeclassic.game.model.data.UserRepository;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class SnakeScoreActivity extends Activity {

    private LinearLayout scoresContainer;
    private UserRepository repo;
    private Spinner spinnerRankingType;
    private ImageView iconCol1, iconCol2, iconCol3, iconCol4;
    private TextView col5;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.snake_activity_scores);

        scoresContainer = findViewById(R.id.scoresContainer);
        spinnerRankingType = findViewById(R.id.spinnerRankingType);
        iconCol1 = findViewById(R.id.iconCol1);
        iconCol2 = findViewById(R.id.iconCol2);
        iconCol3 = findViewById(R.id.iconCol3);
        iconCol4 = findViewById(R.id.iconCol4);
        col5 = findViewById(R.id.col5);

        repo = new UserRepository(this);

        // Configurar spinner
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                new String[]{
                        "Mejor Puntuación",
                        "Puntos Totales",
                        "Tiempo Jugado",
                        "Fresas Cogidas",
                        "Monstruos",
                        "Vidas"
                }
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRankingType.setAdapter(spinnerAdapter);

        spinnerRankingType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateColumnHeaders(position);
                switch (position) {
                    case 0:
                        showRankingByBestScore();
                        break;
                    case 1:
                        showRankingByTotalPoints();
                        break;
                    case 2:
                        showRankingByPlayTime();
                        break;
                    case 3:
                        showRankingByStrawberries();
                        break;
                    case 4:
                        showRankingByMonsters();
                        break;
                    case 5:
                        showRankingByLives();
                        break;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                showRankingByBestScore();
            }
        });
    }

    private void updateColumnHeaders(int position) {
        // Los iconos ya están en el layout, solo cambiamos el texto de la última columna
        switch (position) {
            case 0: // Mejor Puntuación
                col5.setText("BEST");
                break;
            case 1: // Puntos Totales
                col5.setText("TOTAL");
                break;
            case 2: // Tiempo Jugado
                col5.setText("TIME");
                break;
            case 3: // Fresas
                col5.setText("🍓");
                break;
            case 4: // Monstruos
                col5.setText("👾");
                break;
            case 5: // Vidas
                col5.setText("❤️");
                break;
        }
    }

    private void addRow(int position, User user, String col5Value) {
        View rowView = getLayoutInflater().inflate(R.layout.item_score_row, null);

        TextView txtPosition = rowView.findViewById(R.id.txtPosition);
        TextView txtUsername = rowView.findViewById(R.id.txtUsername);
        TextView txtStrawberries = rowView.findViewById(R.id.txtStrawberries);
        TextView txtMonsters = rowView.findViewById(R.id.txtMonsters);
        TextView txtLives = rowView.findViewById(R.id.txtLives);
        TextView txtTime = rowView.findViewById(R.id.txtTime);
        TextView txtPoints = rowView.findViewById(R.id.txtPoints);

        txtPosition.setText(String.valueOf(position));
        txtUsername.setText(user.username);
        txtStrawberries.setText(String.valueOf(user.totalStrawberries));
        txtMonsters.setText(String.valueOf(user.totalMonsters));
        txtLives.setText(String.valueOf(user.totalLives));
        txtTime.setText(formatTime(user.totalPlayTime));
        txtPoints.setText(col5Value);

        // Animación de entrada
        TranslateAnimation anim = new TranslateAnimation(100, 0, 0, 0);
        anim.setDuration(300);
        anim.setStartOffset(position * 50);
        rowView.startAnimation(anim);

        scoresContainer.addView(rowView);
    }

    private void showRankingByBestScore() {
        scoresContainer.removeAllViews();
        List<User> ranking = repo.getRanking();

        for (int i = 0; i < ranking.size(); i++) {
            User u = ranking.get(i);
            addRow(i + 1, u, String.valueOf(u.bestScore));
        }
    }

    private void showRankingByTotalPoints() {
        scoresContainer.removeAllViews();
        List<User> ranking = repo.getRankingByTotalPoints();

        for (int i = 0; i < ranking.size(); i++) {
            User u = ranking.get(i);
            addRow(i + 1, u, String.valueOf(u.totalPoints));
        }
    }

    private void showRankingByPlayTime() {
        scoresContainer.removeAllViews();
        List<User> ranking = repo.getRankingByPlayTime();

        for (int i = 0; i < ranking.size(); i++) {
            User u = ranking.get(i);
            addRow(i + 1, u, formatTime(u.totalPlayTime));
        }
    }

    private void showRankingByStrawberries() {
        scoresContainer.removeAllViews();
        List<User> ranking = repo.getRankingByStrawberries();

        for (int i = 0; i < ranking.size(); i++) {
            User u = ranking.get(i);
            addRow(i + 1, u, String.valueOf(u.totalStrawberries));
        }
    }

    private void showRankingByMonsters() {
        scoresContainer.removeAllViews();
        List<User> ranking = repo.getRankingByMonsters();

        for (int i = 0; i < ranking.size(); i++) {
            User u = ranking.get(i);
            addRow(i + 1, u, String.valueOf(u.totalMonsters));
        }
    }

    private void showRankingByLives() {
        scoresContainer.removeAllViews();
        List<User> ranking = repo.getRankingByLives();

        for (int i = 0; i < ranking.size(); i++) {
            User u = ranking.get(i);
            addRow(i + 1, u, String.valueOf(u.totalLives));
        }
    }

    private String formatTime(long millis) {
        long minutes = TimeUnit.MILLISECONDS.toMinutes(millis);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(millis) % 60;
        return String.format("%d:%02d", minutes, seconds);
    }
}