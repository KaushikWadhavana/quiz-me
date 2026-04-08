package com.example.quizeme;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.quizeme.databinding.FragmentProfileBinding;
import com.example.quizeme.databinding.FragmentWalletBinding;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileFragment extends Fragment {



    public ProfileFragment() {

    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }
    FirebaseFirestore database;
    FirebaseUser user;
    SignupActivity signupActivity;
    TextView email,pass,name;
    EditText password;
    boolean i;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view =  inflater.inflate(R.layout.fragment_profile, container, false);
        password = view.findViewById(R.id.passBox);
        email = view.findViewById(R.id.emailBox);
        name = view.findViewById(R.id.nameBox);
        pass = view.findViewById(R.id.passBox);
        Button b = view.findViewById(R.id.logoutBtn);




        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getContext(),
                        SignupActivity.class));
            }
        });

        password.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                final int Right=2;
                if(event.getAction()==MotionEvent.ACTION_UP){
                    if(event.getRawX()>=password.getRight()-password.getCompoundDrawables()[Right].getBounds().width());
                    {
                        int selection = password.getSelectionEnd();
                        if(i){
                            password.setCompoundDrawablesRelativeWithIntrinsicBounds(0,0,R.drawable.baseline_visibility_off_24, 0);

                            password.setTransformationMethod(PasswordTransformationMethod.getInstance());
                            i = false;
                        }else {
                            password.setCompoundDrawablesRelativeWithIntrinsicBounds(0,0,R.drawable.baseline_visibility_24, 0);

                            password.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                            i = true;

                        }
                        password.setSelection(selection);
                    }

                }
                return false;
            }
        });


        return view;
    }


    @Override
    public void onStart() {
        super.onStart();
    user = FirebaseAuth.getInstance().getCurrentUser();
    String currentid = user.getUid();
        database = FirebaseFirestore.getInstance();
        database.collection("users")
                .document(currentid)
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        if (task.getResult().exists())
                        {
                            String email1 = task.getResult().getString("email");
                            String name1 = task.getResult().getString("name");
                            String pass1 = task.getResult().getString("pass");

                            email.setText(email1);
                            name.setText(name1);
                            pass.setText(pass1);

                        }else
                        {
                            Intent intent = new Intent(getActivity(), SignupActivity.class);
                            startActivity(intent);
                        }
                    }
                });
    }

}