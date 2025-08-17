    package com.Final.entc_dept_app_student_final;

    import android.os.Bundle;
    import android.util.Log;
    import android.widget.ImageView;
    import android.widget.TextView;
    import android.widget.Toast;

    import androidx.appcompat.app.AppCompatActivity;

    import com.google.firebase.auth.FirebaseAuth;
    import com.google.firebase.auth.FirebaseUser;
    import com.google.firebase.firestore.DocumentReference;
    import com.google.firebase.firestore.DocumentSnapshot;
    import com.google.firebase.firestore.FirebaseFirestore;

    public class ViewProfile extends AppCompatActivity {

        private TextView fullNameTextView, emailTextView, phoneNumberTextView, EN_DSE_NumberTextView, yearStudyTextView;
        private ImageView profileImageView;
        private FirebaseFirestore firestore;
        private FirebaseAuth auth;
        private FirebaseUser currentUser;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.viewprofile_activity);

            // Initialize Views
            fullNameTextView = findViewById(R.id.fullNameTextView);
            phoneNumberTextView = findViewById(R.id.phoneNumberTextView);
            EN_DSE_NumberTextView = findViewById(R.id.EN_DSE_Number);
            yearStudyTextView = findViewById(R.id.year_study);
            profileImageView = findViewById(R.id.profileImage);

            // Initialize Firebase instances
            firestore = FirebaseFirestore.getInstance();
            auth = FirebaseAuth.getInstance();
            currentUser = auth.getCurrentUser();

            // Fetch and display user data
            if (currentUser != null) {
                String userId = currentUser.getUid();
                fetchUserProfileData(userId);
            }
        }

        // Fetch user data from Firestore
        private void fetchUserProfileData(String userId) {
            // Fetch document reference from Firestore using UID
            DocumentReference userRef = firestore.collection("students_info").document(userId);

            // Log the user ID for debugging purposes
            Log.d("USER_ID", "Fetching profile for User ID: " + userId);

            // Fetch data from Firestore
            userRef.get().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    DocumentSnapshot document = task.getResult();
                    if (document.exists()) {
                        Log.d("FIRESTORE", "Document exists for User ID: " + userId);

                        // Fetching data fields from Firestore
                        String EN_DSE_Number = document.getString("enDseNumber");
                        String Full_Name = document.getString("fullName");
                        String Mobile_Number = document.getString("mobileNumber");
                        String Year_Study = document.getString("yearOfStudy"); // Assuming this is the field name for the year of study

                        // Set the fetched data to the corresponding TextViews
                        EN_DSE_NumberTextView.setText(EN_DSE_Number); // Set EN/DSE Number
                        fullNameTextView.setText(Full_Name); // Set Full Name
                        phoneNumberTextView.setText(Mobile_Number); // Set Mobile Number
                        yearStudyTextView.setText(Year_Study); // Set Year of Study
                    } else {
                        Log.e("FIRESTORE", "No document found for User ID: " + userId);
                        Toast.makeText(ViewProfile.this, "No such user profile exists.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Log.e("FIRESTORE", "Failed to load profile data: ", task.getException());
                    Toast.makeText(ViewProfile.this, "Failed to load profile data.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
