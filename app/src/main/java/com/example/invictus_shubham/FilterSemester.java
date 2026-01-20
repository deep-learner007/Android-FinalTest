package com.example.invictus_shubham;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

public class FilterSemester extends BaseActivity {

    String selectedBranch;
    private ListView lvSemesters;
    private String[] semesters = {
        "第一学期",
        "第二学期",
        "第三学期",
        "第四学期",
        "第五学期",
        "第六学期",
        "第七学期",
        "第八学期"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_filter_semester);

        currentNavItem = 0;

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("selectedBranch")) {
            selectedBranch = intent.getStringExtra("selectedBranch");
            TextView selectedBranchText = findViewById(R.id.selected_branch_text);
            if (selectedBranchText != null) {
                selectedBranchText.setText("已选择: " + selectedBranch);
            }
        }

        // 初始化ListView
        lvSemesters = findViewById(R.id.lvSemesters);
        
        // 创建适配器
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, semesters);
        
        // 设置适配器
        lvSemesters.setAdapter(adapter);
        
        // 设置点击事件
        lvSemesters.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String selectedSemester = semesters[position];
                Toast.makeText(FilterSemester.this, "已选择: " + selectedSemester, Toast.LENGTH_SHORT).show();
                Intent i = new Intent(FilterSemester.this, ListingActivity.class);
                i.putExtra(BaseSemesterActivity.EXTRA_SELECTED_BRANCH, selectedBranch);
                i.putExtra(BaseSemesterActivity.EXTRA_SELECTED_SEMESTER, selectedSemester);
                startActivity(i);
            }
        });

        // 返回按钮
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        currentNavItem = 0; // 浏览
        updateNavSelection(0);
    }
}