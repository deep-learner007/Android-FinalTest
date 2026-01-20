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

import java.util.ArrayList;
import java.util.List;

public abstract class BaseSemesterActivity extends BaseActivity {

    protected static final String EXTRA_SELECTED_BRANCH = "selectedBranch";
    protected static final String EXTRA_SELECTED_SEMESTER = "selectedSemester";
    protected static final String EXTRA_SELECTED_COURSE = "selectedCourse";

    protected String selectedBranch;
    protected String selectedSemester;
    private com.example.invictus_shubham.data.repository.CourseRepository courseRepository;
    protected ListView listView;
    protected TextView branchText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(getLayoutResourceId());

        currentNavItem = 0;
        courseRepository = new com.example.invictus_shubham.data.repository.CourseRepository();

        Intent intent = getIntent();
        if (intent != null) {
            selectedBranch = intent.getStringExtra(EXTRA_SELECTED_BRANCH);
            String semester = intent.getStringExtra(EXTRA_SELECTED_SEMESTER);
            selectedSemester = semester != null ? semester : getDefaultSemesterName();
        }

        initializeViews();
        setupBackButton();
        loadCourses();
    }

    protected abstract int getLayoutResourceId();

    protected abstract String getDefaultSemesterName();

    protected abstract int getListViewId();

    protected abstract int getBranchTextId();

    protected abstract String getSemesterTitle();

    private void initializeViews() {
        listView = findViewById(getListViewId());
        branchText = findViewById(getBranchTextId());

        if (branchText != null && selectedBranch != null) {
            branchText.setText("专业: " + selectedBranch + " | 学期: " + selectedSemester);
        }
    }

    private void setupBackButton() {
        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    private void loadCourses() {
        List<String> courseList = new ArrayList<>();

        if (selectedBranch != null) {
            List<String> branchCourses = courseRepository.getCoursesForBranchAndSemester(selectedBranch, selectedSemester);
            if (!branchCourses.isEmpty()) {
                courseList.addAll(branchCourses);
            }
        }

        if (courseList.isEmpty()) {
            courseList = getDefaultCourses();
        }

        setupCourseList(courseList);
    }

    protected List<String> getDefaultCourses() {
        List<String> defaultCourses = new ArrayList<>();
        defaultCourses.add("高等数学-1");
        defaultCourses.add("基础电工学");
        defaultCourses.add("力学");
        defaultCourses.add("物理学");
        defaultCourses.add("化学");
        return defaultCourses;
    }

    private void setupCourseList(List<String> courseList) {
        final List<String> finalCourseList = new ArrayList<>(courseList);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                finalCourseList
        );
        listView.setAdapter(adapter);

        final String finalBranch = selectedBranch;
        final String finalSemester = selectedSemester;

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String selectedCourse = finalCourseList.get(position);
                Toast.makeText(BaseSemesterActivity.this, "已选择: " + selectedCourse, Toast.LENGTH_SHORT).show();

                android.util.Log.d("BaseSemesterActivity", "点击课程: " + selectedCourse + ", 准备跳转到 ListingActivity");

                Intent intentObj = new Intent(BaseSemesterActivity.this, ListingActivity.class);
                intentObj.putExtra(EXTRA_SELECTED_COURSE, selectedCourse);
                intentObj.putExtra(EXTRA_SELECTED_BRANCH, finalBranch);
                intentObj.putExtra(EXTRA_SELECTED_SEMESTER, finalSemester);
                startActivity(intentObj);
            }
        });
    }
}
