package com.example.invictus_shubham;

import android.os.Bundle;

public class Sem3 extends BaseSemesterActivity {

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_sem3;
    }

    @Override
    protected String getDefaultSemesterName() {
        return "第三学期";
    }

    @Override
    protected int getListViewId() {
        return R.id.lv3;
    }

    @Override
    protected int getBranchTextId() {
        return R.id.selected_branch_text;
    }

    @Override
    protected String getSemesterTitle() {
        return "第三学期课程";
    }
}
