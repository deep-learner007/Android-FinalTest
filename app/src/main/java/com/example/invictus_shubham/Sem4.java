package com.example.invictus_shubham;

import android.os.Bundle;

public class Sem4 extends BaseSemesterActivity {

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_sem4;
    }

    @Override
    protected String getDefaultSemesterName() {
        return "第四学期";
    }

    @Override
    protected int getListViewId() {
        return R.id.lv4;
    }

    @Override
    protected int getBranchTextId() {
        return R.id.selected_branch_text;
    }

    @Override
    protected String getSemesterTitle() {
        return "第四学期课程";
    }
}
