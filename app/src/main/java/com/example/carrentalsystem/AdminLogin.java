package com.example.carrentalsystem;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class AdminLogin extends AppCompatActivity {

    Button log;
    EditText editText1;
    EditText editText2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);
        UiHelper.bindBackButton(this);

        editText1 = findViewById(R.id.Aemail);
        editText2 = findViewById(R.id.Apass);
        log = findViewById(R.id.Alogin);

        log.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = editText1.getText().toString().trim();
                String password = editText2.getText().toString().trim();

                if (username.equalsIgnoreCase("admin") && password.equals("admin")) {
                    Toast.makeText(AdminLogin.this, "Successfully signed in", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(AdminLogin.this, AdminHome.class);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(AdminLogin.this, "Invalid admin credentials (use admin / admin)", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
