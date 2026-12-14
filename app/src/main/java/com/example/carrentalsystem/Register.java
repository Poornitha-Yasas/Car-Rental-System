package com.example.carrentalsystem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.carrentalsystem.Models.Users;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class Register extends AppCompatActivity {

    private EditText nameInput;
    private EditText emailInput;
    private EditText ageInput;
    private EditText phoneInput;
    private EditText passwordInput;
    private Button registerButton;
    private DatabaseReference usersRef;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        UiHelper.bindBackButton(this);

        nameInput = findViewById(R.id.Uname);
        emailInput = findViewById(R.id.Remail);
        ageInput = findViewById(R.id.Age);
        phoneInput = findViewById(R.id.contct);
        passwordInput = findViewById(R.id.password);
        registerButton = findViewById(R.id.register);
        TextView goToLogin = findViewById(R.id.gotologin);

        goToLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Register.this, Login.class));
                finish();
            }
        });

        firebaseAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("User");

        registerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String name = nameInput.getText().toString().trim();
                final String email = emailInput.getText().toString().trim();
                final String age = ageInput.getText().toString().trim();
                final String phone = phoneInput.getText().toString().trim();
                final String password = passwordInput.getText().toString();

                boolean validName = validateUserName();
                boolean validEmail = validateEmail();
                boolean validAge = validateAge();
                boolean validPhone = validatePhone();
                boolean validPass = validatePassword();

                if (!validName || !validEmail || !validAge || !validPhone || !validPass) {
                    Toast.makeText(Register.this, "Please fix the highlighted fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                registerButton.setEnabled(false);
                firebaseAuth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener(Register.this, new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                if (task.isSuccessful()) {
                                    FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                                    if (currentUser == null) {
                                        registerButton.setEnabled(true);
                                        Toast.makeText(Register.this, "Sign up failed: user unavailable", Toast.LENGTH_LONG).show();
                                        return;
                                    }
                                    String userId = currentUser.getUid();
                                    Users userProfile = new Users(userId, name, email, age, phone, "");
                                    usersRef.child(userId).setValue(userProfile)
                                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                @Override
                                                public void onSuccess(Void unused) {
                                                    registerButton.setEnabled(true);
                                                    Toast.makeText(Register.this, "Signed up successfully", Toast.LENGTH_SHORT).show();
                                                    startActivity(new Intent(Register.this, CustomerHome.class));
                                                    finish();
                                                }
                                            })
                                            .addOnFailureListener(new OnFailureListener() {
                                                @Override
                                                public void onFailure(@NonNull Exception e) {
                                                    registerButton.setEnabled(true);
                                                    Toast.makeText(Register.this, "Account created, but profile save failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                                    startActivity(new Intent(Register.this, CustomerHome.class));
                                                    finish();
                                                }
                                            });
                                } else {
                                    registerButton.setEnabled(true);
                                    String msg = task.getException() != null && task.getException().getMessage() != null
                                            ? task.getException().getMessage()
                                            : "Sign up failed";
                                    Toast.makeText(Register.this, "Sign up failed: " + msg, Toast.LENGTH_LONG).show();
                                }
                            }
                        });
            }
        });
    }

    public boolean validateUserName() {
        String value = nameInput.getText().toString().trim();

        if (value.isEmpty()) {
            nameInput.setError("Field cannot be empty");
            return false;
        } else if (value.length() < 3) {
            nameInput.setError("Name must be at least 3 characters");
            return false;
        } else if (value.length() > 30) {
            nameInput.setError("Name too long (max 30 characters)");
            return false;
        } else {
            nameInput.setError(null);
            return true;
        }
    }

    public boolean validateEmail() {
        String value = emailInput.getText().toString().trim();

        if (value.isEmpty()) {
            emailInput.setError("Field cannot be empty");
            return false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(value).matches()) {
            emailInput.setError("Invalid email address");
            return false;
        } else {
            emailInput.setError(null);
            return true;
        }
    }

    public boolean validateAge() {
        String value = ageInput.getText().toString().trim();

        if (value.isEmpty()) {
            ageInput.setError("Field cannot be empty");
            return false;
        }
        try {
            int ageNum = Integer.parseInt(value);
            if (ageNum < 16 || ageNum > 120) {
                ageInput.setError("Enter a valid age");
                return false;
            }
        } catch (NumberFormatException e) {
            ageInput.setError("Enter a valid number");
            return false;
        }
        ageInput.setError(null);
        return true;
    }

    public boolean validatePhone() {
        String value = phoneInput.getText().toString().trim();

        if (value.isEmpty()) {
            phoneInput.setError("Field cannot be empty");
            return false;
        } else {
            phoneInput.setError(null);
            return true;
        }
    }

    public boolean validatePassword() {
        String value = passwordInput.getText().toString();

        if (value.isEmpty()) {
            passwordInput.setError("Field cannot be empty");
            return false;
        } else if (value.length() < 6) {
            passwordInput.setError("Password must be at least 6 characters");
            return false;
        } else if (value.contains(" ")) {
            passwordInput.setError("Password cannot contain spaces");
            return false;
        } else {
            passwordInput.setError(null);
            return true;
        }
    }
}
