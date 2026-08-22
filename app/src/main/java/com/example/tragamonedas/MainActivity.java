package com.example.tragamonedas;

import android.app.Activity;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

public class MainActivity extends Activity implements OnClickListener {

    int dificultad = 100;
    int columna;

    boolean[] continuar = {false, false, false};
    TextView tv, textDificultad;

    int[] fotoId = {
            R.drawable.bar, R.drawable.campanas, R.drawable.cereza,
            R.drawable.limon, R.drawable.naranja, R.drawable.siete, R.drawable.uvas
    };

    int[][] secuencia = {
            {0, 1, 2, 3, 4, 5, 6},
            {6, 5, 4, 3, 2, 1, 0},
            {4, 5, 3, 2, 6, 1, 0}
    };

    ImageView[][] imagev = new ImageView[3][3];

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tv = (TextView) findViewById(R.id.texto);
        textDificultad = (TextView) findViewById(R.id.dificultad);

        imagev[0][0] = (ImageView) findViewById(R.id.imageView11);
        imagev[1][0] = (ImageView) findViewById(R.id.imageView21);
        imagev[2][0] = (ImageView) findViewById(R.id.imageView31);

        imagev[0][1] = (ImageView) findViewById(R.id.imageView12);
        imagev[1][1] = (ImageView) findViewById(R.id.imageView22);
        imagev[2][1] = (ImageView) findViewById(R.id.imageView32);

        imagev[0][2] = (ImageView) findViewById(R.id.imageView13);
        imagev[1][2] = (ImageView) findViewById(R.id.imageView23);
        imagev[2][2] = (ImageView) findViewById(R.id.imageView33);

        findViewById(R.id.button1).setOnClickListener(this);
        findViewById(R.id.button2).setOnClickListener(this);
        findViewById(R.id.button3).setOnClickListener(this);
        findViewById(R.id.button4).setOnClickListener(this);
        findViewById(R.id.button5).setOnClickListener(this); // Botón de Reset
        findViewById(R.id.button6).setOnClickListener(this);
    }

    class MiAsyncTask extends AsyncTask<Integer, Integer, String> {
        @Override
        protected String doInBackground(Integer... parameter) {
            int columna = parameter[0];
            while (continuar[columna]) {
                int elemento1 = secuencia[columna][0];
                for (int i = 0; i < 6; i++) {
                    secuencia[columna][i] = secuencia[columna][i + 1];
                }
                secuencia[columna][6] = elemento1;
                try {
                    Thread.sleep(Math.abs(dificultad));
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                publishProgress(columna);
            }
            return "Stop columna " + (columna + 1);
        }

        @Override
        protected void onProgressUpdate(Integer... progress) {
            int col = progress[0];
            for (int i = 0; i < 3; i++) {
                imagev[i][col].setImageResource(fotoId[secuencia[col][i]]);
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (!continuar[0] && !continuar[1] && !continuar[2]) {
                if (secuencia[0][1] == secuencia[1][1] && secuencia[0][1] == secuencia[2][1]) {
                    tv.setText("¡¡¡PREMIO!!!");
                } else {
                    tv.setText("Suerte la próxima vez");
                }
            } else {
                tv.setText("" + result);
            }
        }
    }

    @Override
    public void onClick(View boton) {
        int id = boton.getId();

        // 1. Botón 5 ahora es nuestro RESET
        if (id == R.id.button5) {
            resetJuego();
        }
        // 2. Botones de dificultad (4 y 6)
        else if (id == R.id.button4 || id == R.id.button6) {
            if (id == R.id.button4) dificultad -= 10;
            if (id == R.id.button6) dificultad += 10;
            textDificultad.setText("Dificultad " + dificultad);
        }
        // 3. Botones de rodillos (1, 2, 3)
        else {
            if (id == R.id.button1) columna = 0;
            if (id == R.id.button2) columna = 1;
            if (id == R.id.button3) columna = 2;

            continuar[columna] = !continuar[columna];

            if (continuar[columna]) {
                new MiAsyncTask().executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, columna);
                ((Button) boton).setText("Parar");
            } else {
                ((Button) boton).setText("Continuar");
            }
        }
    }

    private void resetJuego() {
        // Detiene todos los rodillos cambiando sus estados a false
        for (int i = 0; i < 3; i++) continuar[i] = false;

        // Restablece la secuencia original
        secuencia = new int[][]{{0, 1, 2, 3, 4, 5, 6}, {6, 5, 4, 3, 2, 1, 0}, {4, 5, 3, 2, 6, 1, 0}};

        // Refresca visualmente todos los ImageViews
        for (int c = 0; c < 3; c++) {
            for (int f = 0; f < 3; f++) {
                imagev[f][c].setImageResource(fotoId[secuencia[c][f]]);
            }
        }
        tv.setText("Juego reiniciado");
    }
}