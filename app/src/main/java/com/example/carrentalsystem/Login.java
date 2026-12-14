package com.example.carrentalsystem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class Login extends AppCompatActivity {

    private EditText emailInput;
    private EditText passwordInput;
    private Button signInButton;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        UiHelper.bindBackButton(this);

        emailInput = findViewById(R.id.Lemail);
        passwordInput = findViewById(R.id.Lpass);
        signInButton = findViewById(R.id.login);
        Button registerButton = findViewById(R.id.regi);

        firebaseAuth = FirebaseAuth.getInstance();

        registerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Login.this, Register.class));
            }
        });

        signInButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String email = emailInput.getText().toString().trim();
                final String password = passwordInput.getText().toString();

                if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    emailInput.setError("Valid email required");
                    emailInput.requestFocus();
                } else if (password.isEmpty()) {
                    passwordInput.setError("Password required");
                    passwordInput.requestFocus();
                } else {
                    signInButton.setEnabled(false);
                    firebaseAuth.signInWithEmailAndPassword(email, password)
                            .addOnCompleteListener(Login.this, new OnCompleteListener<AuthResult>() {
                                @Override
                                public void onComplete(@NonNull Task<AuthResult> task) {
                                    signInButton.setEnabled(true);
                                    if (task.isSuccessful()) {
                                        Toast.makeText(Login.this, "Successfully signed in", Toast.LENGTH_SHORT).show();
                                        startActivity(new Intent(Login.this, CustomerHome.class));
                                        finish();
                                    } else {
                                        String msg = task.getException() != null && task.getException().getMessage() != null
                                                ? task.getException().getMessage()
                                                : "Sign in failed";
                                        Toast.makeText(Login.this, "Sign in failed: " + msg, Toast.LENGTH_LONG).show();
                                    }
                                }
                            });
                }
            }
        });
    }
}
