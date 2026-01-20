package com.example.invictus_shubham;

import android.os.Bundle;

public class Sem2 extends BaseSemesterActivity {

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_sem2;
    }

    @Override
    protected String getDefaultSemesterName() {
        return "第二学期";
    }

    @Override
    protected int getListViewId() {
        return R.id.lv2;
    }

    @Override
    protected int getBranchTextId() {
        return R.id.selected_branch_text;
    }

    @Override
    protected String getSemesterTitle() {
        return "第二学期课程";
    }
}
