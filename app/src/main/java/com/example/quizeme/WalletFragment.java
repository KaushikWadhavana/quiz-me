package com.example.quizeme;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.quizeme.databinding.FragmentWalletBinding;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class WalletFragment extends Fragment {

    private FragmentWalletBinding binding;
    private FirebaseFirestore database;
    private User user;

    public WalletFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        database = FirebaseFirestore.getInstance();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentWalletBinding.inflate(inflater, container, false);

        loadUserData();

        binding.sendRequest.setOnClickListener(v -> {
            if (user == null) {
                Toast.makeText(getContext(), "User data not loaded yet!", Toast.LENGTH_SHORT).show();
                return;
            }

            String payPalEmail = binding.emailBox.getText().toString().trim();

            if (TextUtils.isEmpty(payPalEmail)) {
                binding.emailBox.setError("Enter PayPal email");
                return;
            }

            if (user.getCoins() >= 50000) {
                String uid = FirebaseAuth.getInstance().getUid();
                WithdrawRequest request = new WithdrawRequest(uid, payPalEmail, user.getName());

                database.collection("withdraws")
                        .document(uid)
                        .set(request)
                        .addOnSuccessListener(aVoid ->
                                Toast.makeText(getContext(), "Request sent successfully", Toast.LENGTH_SHORT).show()
                        )
                        .addOnFailureListener(e ->
                                Toast.makeText(getContext(), "Failed to send request: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                        );
            } else {
                Toast.makeText(getContext(), "You need at least 50,000 coins to withdraw.", Toast.LENGTH_SHORT).show();
            }
        });

        return binding.getRoot();
    }

    private void loadUserData() {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) {
            Toast.makeText(getContext(), "User not logged in!", Toast.LENGTH_SHORT).show();
            return;
        }

        database.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        user = documentSnapshot.toObject(User.class);
                        if (user != null) {
                            binding.currentCoins.setText(String.valueOf(user.getCoins()));
                        } else {
                            Toast.makeText(getContext(), "Failed to load user data", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(getContext(), "User document not found", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Error loading user: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}
