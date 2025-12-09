package com.android.attendance.activity;

import java.util.ArrayList;

import com.android.attendance.bean.AttendanceBean;
import com.android.attendance.bean.StudentBean;
import com.android.attendance.db.DBAdapter;
import com.example.androidattendancesystem.R;

import android.os.Bundle;
import android.app.Activity;
import android.view.Menu;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;
import android.widget.Toast;

public class StudentStatisticsActivity extends Activity {

    Button submit;
    ListView listView;
    TextView textViewStudentName;
    StudentBean studentBean;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.student_statistics);
        
        textViewStudentName = (TextView)findViewById(R.id.textViewStudentName);
        submit=(Button)findViewById(R.id.submitStatistics);
        listView=(ListView)findViewById(R.id.listViewStatistics);
        
        // Get student bean from intent
        studentBean = (StudentBean)getIntent().getSerializableExtra("studentBean");
        if(studentBean != null) {
            textViewStudentName.setText("Statistics for: " + studentBean.getStudent_firstname() + " " + studentBean.getStudent_lastname());
        }
        
        submit.setOnClickListener(new View.OnClickListener() {
            
            @Override
            public void onClick(View arg0) {
                if(studentBean == null) {
                    Toast.makeText(StudentStatisticsActivity.this, "No student selected", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                // Get attendance statistics for this student
                DBAdapter dbAdapter = new DBAdapter(StudentStatisticsActivity.this);
                ArrayList<AttendanceBean> statisticsList = dbAdapter.getAttendanceStatisticsByStudent(studentBean.getStudent_id());
                
                if(statisticsList.size() <= 0) {
                    Toast.makeText(StudentStatisticsActivity.this, "No attendance records found", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                // Prepare data for list view
                String[] from = {"session", "total", "present", "percentage"};
                int[] to = {R.id.textViewSession, R.id.textViewTotal, R.id.textViewPresent, R.id.textViewPercentage};
                
                ArrayList<java.util.HashMap<String, String>> listData = new ArrayList<java.util.HashMap<String, String>>();
                for(AttendanceBean bean : statisticsList) {
                    java.util.HashMap<String, String> map = new java.util.HashMap<String, String>();
                    map.put("session", "Session ID: " + bean.getAttendance_session_id());
                    map.put("total", "Total Classes: " + bean.getAttendance_student_id());
                    map.put("present", "Classes Present: " + bean.getAttendance_status());
                    
                    // Calculate percentage
                    int total = bean.getAttendance_student_id();
                    int present = Integer.parseInt(bean.getAttendance_status());
                    double percentage = (total > 0) ? (present * 100.0) / total : 0;
                    map.put("percentage", "Attendance: " + String.format("%.2f", percentage) + "%");
                    
                    listData.add(map);
                }
                
                SimpleAdapter adapter = new SimpleAdapter(StudentStatisticsActivity.this, listData, R.layout.statistics_list_item, from, to);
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