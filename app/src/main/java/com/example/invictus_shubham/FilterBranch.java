package com.example.invictus_shubham;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ExpandableListAdapter;
import android.widget.ExpandableListView;
import android.widget.ImageView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FilterBranch extends BaseActivity {

    List<String> groupList;
    List<String> childList;
    Map<String, List<String>> branchCollection;
    ExpandableListView expandableListView;
    ExpandableListAdapter expandableListAdapter;
    private ImageView backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_filter_branch);

        currentNavItem = 0;

        createGroupList();
        createCollection();
        expandableListView = findViewById(R.id.elvBranches);
        expandableListAdapter = new MyExpandableListAdapter(this, groupList, branchCollection);
        expandableListView.setAdapter(expandableListAdapter);
        
        backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(FilterBranch.this, Dashboard.class));
                finish();
            }
        });

        expandableListView.setOnGroupExpandListener(groupPosition -> {
        });

        expandableListView.setOnGroupCollapseListener(groupPosition -> {
        });

        expandableListView.setOnChildClickListener((parent, v, groupPosition, childPosition, id) -> {
            String selectedBranch = expandableListAdapter.getChild(groupPosition, childPosition).toString();
            Toast.makeText(getApplicationContext(), "已选择: " + selectedBranch, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(FilterBranch.this, FilterSemester.class);
            intent.putExtra("selectedBranch", selectedBranch);
            startActivity(intent);
            return true;
        });
    }

    private void createCollection() {
        String[] branchModels = getResources().getStringArray(R.array.branches);
        branchCollection = new HashMap<>();
        for(String group: groupList){
            if(group.equals(getString(R.string.select_branch) + ": ")){
                loadChild(branchModels);
            }
            branchCollection.put(group, childList);
        }
    }

    private void loadChild(String[] branchModels) {
        childList = new ArrayList<>();
        for(String model : branchModels){
            childList.add(model);
        }
    }

    private void createGroupList() {
        groupList = new ArrayList<>();
        groupList.add(getString(R.string.select_branch) + ": ");
    }

    @Override
    protected void onResume() {
        super.onResume();
        currentNavItem = 0; // 浏览
        updateNavSelection(0);
    }
}
