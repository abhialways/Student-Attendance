package com.android.attendance.activity;

import java.util.ArrayList;

import com.android.attendance.bean.AttendanceBean;
import com.android.attendance.bean.FacultyBean;
import com.android.attendance.bean.StudentBean;
import com.android.attendance.context.ApplicationContext;
import com.android.attendance.db.DBAdapter;
import com.example.androidattendancesystem.R;

import android.os.Bundle;
import android.app.Activity;
import android.content.Intent;
import android.view.Menu;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;

public class DashboardActivity extends Activity {

    private TextView totalStudentsText;
    private TextView totalFacultyText;
    private TextView totalAttendanceSessionsText;
    private TextView avgAttendanceRateText;
    private Button refreshButton;
    private Button backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dashboard);

        initViews();
        setupClickListeners();
        loadDashboardData();
    }

    private void initViews() {
        totalStudentsText = (TextView) findViewById(R.id.totalStudentsText);
        totalFacultyText = (TextView) findViewById(R.id.totalFacultyText);
        totalAttendanceSessionsText = (TextView) findViewById(R.id.totalAttendanceSessionsText);
        avgAttendanceRateText = (TextView) findViewById(R.id.avgAttendanceRateText);
        refreshButton = (Button) findViewById(R.id.refreshButton);
        backButton = (Button) findViewById(R.id.backButton);
    }

    private void setupClickListeners() {
        refreshButton.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                loadDashboardData();
            }
        });

        backButton.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void loadDashboardData() {
        DBAdapter dbAdapter = new DBAdapter(this);

        // Get total students
        ArrayList<StudentBean> students = dbAdapter.getAllStudent();
        totalStudentsText.setText(String.valueOf(students.size()));

        // Get total faculty
        ArrayList<FacultyBean> faculty = dbAdapter.getAllFaculty();
        totalFacultyText.setText(String.valueOf(faculty.size()));

        // Get total attendance sessions
        ArrayList<AttendanceBean> attendanceSessions = dbAdapter.getAllAttendanceByStudent();
        totalAttendanceSessionsText.setText(String.valueOf(attendanceSessions.size()));

        // Calculate average attendance rate
        calculateAverageAttendanceRate(dbAdapter);
    }

    private void calculateAverageAttendanceRate(DBAdapter dbAdapter) {
        // Get overall statistics
        ArrayList<AttendanceBean> stats = dbAdapter.getOverallAttendanceStatistics();
        
        if (stats.size() > 0) {
            int totalClasses = 0;
            int totalPresent = 0;
            
            for (AttendanceBean stat : stats) {
                totalClasses += stat.getAttendance_session_id();
                
                // Parse present count from the stored format
                String[] parts = stat.getAttendance_status().split("\\|");
                if (parts.length > 1) {
                    totalPresent += Integer.parseInt(parts[1]);
                }
            }
            
            double avgRate = (totalClasses > 0) ? (totalPresent * 100.0) / totalClasses : 0.0;
            avgAttendanceRateText.setText(String.format("%.2f%%", avgRate));
        } else {
            avgAttendanceRateText.setText("0.00%");
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }
}