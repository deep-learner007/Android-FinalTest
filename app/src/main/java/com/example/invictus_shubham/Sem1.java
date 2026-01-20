package com.example.invictus_shubham;

import android.os.Bundle;

public class Sem1 extends BaseSemesterActivity {

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_sem1;
    }

    @Override
    protected String getDefaultSemesterName() {
        return "第一学期";
    }

    @Override
    protected int getListViewId() {
        return R.id.lv1;
    }

    @Override
    protected int getBranchTextId() {
        return R.id.selected_branch_text;
    }

    @Override
    protected String getSemesterTitle() {
        return "第一学期课程";
    }
}
