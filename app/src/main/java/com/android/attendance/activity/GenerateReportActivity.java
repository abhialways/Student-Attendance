package com.android.attendance.activity;

import java.util.ArrayList;

import com.android.attendance.bean.AttendanceBean;
import com.android.attendance.bean.AttendanceSessionBean;
import com.android.attendance.bean.FacultyBean;
import com.android.attendance.context.ApplicationContext;
import com.android.attendance.db.DBAdapter;
import com.example.androidattendancesystem.R;

import android.os.Bundle;
import android.app.Activity;
import android.view.Menu;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;
import android.widget.Toast;

public class GenerateReportActivity extends Activity {

	Button submit;
	ListView listView;
	String[] branches = {"CSE", "ECE", "EEE", "MECH", "CIVIL", "IT", "AUTOMOBILE"};
	String[] years = {"I", "II", "III", "IV"};
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.generate_report);
		
		submit=(Button)findViewById(R.id.submitReport);
		listView=(ListView)findViewById(R.id.listViewReport);
		
		submit.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View arg0) {
				// Get faculty bean from application context
				FacultyBean facultyBean = ((ApplicationContext)GenerateReportActivity.this.getApplicationContext()).getFacultyBean();
				
				// Get all attendance sessions for this faculty
				DBAdapter dbAdapter = new DBAdapter(GenerateReportActivity.this);
				ArrayList<AttendanceSessionBean> attendanceSessionBeans = dbAdapter.getAllAttendanceSession();
				
				// Filter sessions for this faculty
				ArrayList<AttendanceSessionBean> facultySessions = new ArrayList<AttendanceSessionBean>();
				for(AttendanceSessionBean session : attendanceSessionBeans) {
					if(session.getAttendance_session_faculty_id() == facultyBean.getFaculty_id()) {
						facultySessions.add(session);
					}
				}
				
				if(facultySessions.size() <= 0) {
					Toast.makeText(GenerateReportActivity.this, "No attendance sessions found", Toast.LENGTH_SHORT).show();
					return;
				}
				
				// Prepare data for list view
				ArrayList<AttendanceBean> reportData = new ArrayList<AttendanceBean>();
				for(AttendanceSessionBean session : facultySessions) {
					ArrayList<AttendanceBean> sessionAttendance = dbAdapter.getTotalAttendanceBySessionID(session);
					reportData.addAll(sessionAttendance);
				}
				
				// Display data in list view
				String[] from = {"date", "count"};
				int[] to = {R.id.textViewDate, R.id.textViewCount};
				
				ArrayList<java.util.HashMap<String, String>> listData = new ArrayList<java.util.HashMap<String, String>>();
				for(AttendanceBean bean : reportData) {
					java.util.HashMap<String, String> map = new java.util.HashMap<String, String>();
					map.put("date", bean.getAttendance_status());
					map.put("count", "Students Present: " + bean.getAttendance_session_id());
					listData.add(map);
				}
				
				SimpleAdapter adapter = new SimpleAdapter(GenerateReportActivity.this, listData, R.layout.report_list_item, from, to);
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