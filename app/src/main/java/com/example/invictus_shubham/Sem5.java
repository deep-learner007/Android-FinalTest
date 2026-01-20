package com.example.invictus_shubham;

import android.os.Bundle;

public class Sem5 extends BaseSemesterActivity {

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_sem5;
    }

    @Override
    protected String getDefaultSemesterName() {
        return "第五学期";
    }

    @Override
    protected int getListViewId() {
        return R.id.lv5;
    }

    @Override
    protected int getBranchTextId() {
        return R.id.selected_branch_text;
    }

    @Override
    protected String getSemesterTitle() {
        return "第五学期课程";
    }
}
