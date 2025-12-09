package com.android.attendance.activity;

import java.util.ArrayList;

import com.android.attendance.bean.AttendanceBean;
import com.android.attendance.db.DBAdapter;
import com.example.androidattendancesystem.R;

import android.os.Bundle;
import android.app.Activity;
import android.view.Menu;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Toast;

public class OverallStatisticsActivity extends Activity {

    Button submit;
    ListView listView;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.overall_statistics);
        
        submit=(Button)findViewById(R.id.submitOverallStatistics);
        listView=(ListView)findViewById(R.id.listViewOverallStatistics);
        
        submit.setOnClickListener(new View.OnClickListener() {
            
            @Override
            public void onClick(View arg0) {
                // Get overall attendance statistics
                DBAdapter dbAdapter = new DBAdapter(OverallStatisticsActivity.this);
                ArrayList<AttendanceBean> statisticsList = dbAdapter.getOverallAttendanceStatistics();
                
                if(statisticsList.size() <= 0) {
                    Toast.makeText(OverallStatisticsActivity.this, "No attendance records found", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                // Prepare data for list view
                String[] from = {"name", "total", "present", "percentage"};
                int[] to = {R.id.textViewStudentName, R.id.textViewTotalClasses, R.id.textViewPresentClasses, R.id.textViewPercentage};
                
                ArrayList<java.util.HashMap<String, String>> listData = new ArrayList<java.util.HashMap<String, String>>();
                for(AttendanceBean bean : statisticsList) {
                    java.util.HashMap<String, String> map = new java.util.HashMap<String, String>();
                    
                    // Parse the student name and present count from attendance_status
                    String[] parts = bean.getAttendance_status().split("\\|");
                    String studentName = parts[0];
                    int presentCount = Integer.parseInt(parts[1]);
                    
                    map.put("name", "Student: " + studentName);
                    map.put("total", "Total Classes: " + bean.getAttendance_session_id());
                    map.put("present", "Classes Present: " + presentCount);
                    
                    // Calculate percentage
                    int total = bean.getAttendance_session_id();
                    double percentage = (total > 0) ? (presentCount * 100.0) / total : 0;
                    map.put("percentage", "Attendance: " + String.format("%.2f", percentage) + "%");
                    
                    listData.add(map);
                }
                
                SimpleAdapter adapter = new SimpleAdapter(OverallStatisticsActivity.this, listData, R.layout.overall_statistics_list_item, from, to);
                listView.setAdapter(adapter);
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

}