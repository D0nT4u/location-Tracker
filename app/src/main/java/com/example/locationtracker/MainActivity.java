package com.example.locationtracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private EditText emailInput, passwordInput;
    private Button loginButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginButton = findViewById(R.id.loginButton);

        loginButton.setOnClickListener(v -> {
            String email = emailInput.getText().toString().trim();
            String password = passwordInput.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(MainActivity.this, "Please enter email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            mAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        if (task.isSuccessful()) {
                            String userId = mAuth.getCurrentUser().getUid();
                            // 🔴 THIS WILL SHOW THE USER ID ON YOUR PHONE SCREEN!
                            Toast.makeText(MainActivity.this, "Your User ID: " + userId, Toast.LENGTH_LONG).show();
                            fetchRealNameAndProceed(userId);
                        } else {
                            Toast.makeText(MainActivity.this, "Authentication failed. Check email/password.", Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }

    private void fetchRealNameAndProceed(String userId) {
        db.collection("Users").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String realName = documentSnapshot.getString("realName");
                        Toast.makeText(MainActivity.this, "Welcome, " + realName, Toast.LENGTH_LONG).show();
                        Intent intent = new Intent(MainActivity.this, MapsActivity.class);
                        intent.putExtra("USER_REAL_NAME", realName);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(MainActivity.this, "ERROR: User document not found for UID: " + userId, Toast.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(MainActivity.this, "Failed to retrieve user data: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}