package com.example.uollabfaultdesk;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private Button btnReportFault;

    private ArrayList<FaultReport> faultList;
    private FaultAdapter adapter;

    private DatabaseReference databaseReference;
    private ValueEventListener valueEventListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        btnReportFault = findViewById(R.id.btnReportFault);

        faultList = new ArrayList<>();

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new FaultAdapter(faultList, report -> {

            databaseReference.child(report.getId())
                    .child("status")
                    .setValue("Fixed")
                    .addOnFailureListener(e ->
                            Toast.makeText(this,
                                    "Update failed: " + e.getMessage(),
                                    Toast.LENGTH_SHORT).show()
                    );
        });

        recyclerView.setAdapter(adapter);

        databaseReference = FirebaseDatabase.getInstance()
                .getReference("LabFaults");

        btnReportFault.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this,
                    ReportFaultActivity.class);
            startActivity(intent);
        });

        loadFaultReports();
    }

    private void loadFaultReports() {

        valueEventListener = new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                faultList.clear();

                for (DataSnapshot child : snapshot.getChildren()) {

                    FaultReport report =
                            child.getValue(FaultReport.class);

                    if (report != null) {
                        faultList.add(report);
                    }
                }

                // Newest reports first
                Collections.reverse(faultList);

                adapter.notifyDataSetChanged();

                progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(DatabaseError error) {

                progressBar.setVisibility(View.GONE);

                Toast.makeText(MainActivity.this,
                        "Database error: " + error.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        };

        databaseReference.addValueEventListener(valueEventListener);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (databaseReference != null && valueEventListener != null) {
            databaseReference.removeEventListener(valueEventListener);
        }
    }
}
