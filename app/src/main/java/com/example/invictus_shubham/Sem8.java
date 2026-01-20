package com.example.invictus_shubham;

import android.os.Bundle;

public class Sem8 extends BaseSemesterActivity {

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_sem8;
    }

    @Override
    protected String getDefaultSemesterName() {
        return "第八学期";
    }

    @Override
    protected int getListViewId() {
        return R.id.lv8;
    }

    @Override
    protected int getBranchTextId() {
        return R.id.selected_branch_text;
    }

    @Override
    protected String getSemesterTitle() {
        return "第八学期课程";
    }
}
