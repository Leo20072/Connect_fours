package com.example.connect_fours;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // יצירת המופע של המשחק והגדרתו כתוכן המסך
        ConnectFourView gameView = new ConnectFourView(this);
        setContentView(gameView);
    }
}