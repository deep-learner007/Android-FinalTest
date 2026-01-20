package com.example.invictus_shubham;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.Map;

public abstract class BaseActivity extends AppCompatActivity {

    private static final String TAG = "BaseActivity";

    private LinearLayout navPublish, navHome, navMyPublish, navMessages, navProfile;
    private ImageView navPublishIcon, navHomeIcon, navMyPublishIcon, navMessagesIcon, navProfileIcon;
    private TextView navPublishText, navHomeText, navMyPublishText, navMessagesText, navProfileText;

    protected int currentNavItem = -1;

    private static final int NAV_HOME = 0;
    private static final int NAV_MY_PUBLISH = 1;
    private static final int NAV_PUBLISH = 2;
    private static final int NAV_MESSAGES = 3;
    private static final int NAV_PROFILE = 4;

    private static final String COLOR_SELECTED = "#4CAF50";
    private static final String COLOR_UNSELECTED = "#666666";

    private static final Map<Integer, NavItem> NAV_ITEMS = new HashMap<>();

    static {
        NAV_ITEMS.put(NAV_HOME, new NavItem(Dashboard.class, R.id.nav_home, R.id.nav_home_icon, R.id.nav_home_text));
        NAV_ITEMS.put(NAV_MY_PUBLISH, new NavItem(MyPublishActivity.class, R.id.nav_my_publish, R.id.nav_my_publish_icon, R.id.nav_my_publish_text));
        NAV_ITEMS.put(NAV_PUBLISH, new NavItem(SellerPage.class, R.id.nav_publish, R.id.nav_publish_icon, R.id.nav_publish_text));
        NAV_ITEMS.put(NAV_MESSAGES, new NavItem(MessageCenterActivity.class, R.id.nav_messages, R.id.nav_messages_icon, R.id.nav_messages_text));
        NAV_ITEMS.put(NAV_PROFILE, new NavItem(ProfilePage.class, R.id.nav_profile, R.id.nav_profile_icon, R.id.nav_profile_text));
    }

    private static class NavItem {
        final Class<?> activityClass;
        final int layoutId;
        final int iconId;
        final int textId;

        NavItem(Class<?> activityClass, int layoutId, int iconId, int textId) {
            this.activityClass = activityClass;
            this.layoutId = layoutId;
            this.iconId = iconId;
            this.textId = textId;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 隐藏系统默认的顶部栏
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        initBottomNavigation();
        if (currentNavItem >= 0) {
            updateNavSelection(currentNavItem);
        }
    }

    protected void setCurrentNavItem(int navItem) {
        this.currentNavItem = navItem;
    }

    protected int getCurrentNavItem() {
        return currentNavItem;
    }

    protected void navigateTo(int navIndex) {
        NavItem navItem = NAV_ITEMS.get(navIndex);
        if (navItem == null) return;

        currentNavItem = navIndex;

        if (this.getClass().equals(navItem.activityClass)) {
            updateNavSelection(navIndex);
            return;
        }

        Intent intent = new Intent(this, navItem.activityClass);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
    }

    protected void initBottomNavigation() {
        if (navHome != null) return;

        navHome = findViewById(R.id.nav_home);
        // 检查是否存在底部导航栏组件，如果不存在则直接返回
        if (navHome == null) return;

        navMyPublish = findViewById(R.id.nav_my_publish);
        navPublish = findViewById(R.id.nav_publish);
        navMessages = findViewById(R.id.nav_messages);
        navProfile = findViewById(R.id.nav_profile);

        navHomeIcon = findViewById(R.id.nav_home_icon);
        navMyPublishIcon = findViewById(R.id.nav_my_publish_icon);
        navPublishIcon = findViewById(R.id.nav_publish_icon);
        navMessagesIcon = findViewById(R.id.nav_messages_icon);
        navProfileIcon = findViewById(R.id.nav_profile_icon);

        navHomeText = findViewById(R.id.nav_home_text);
        navMyPublishText = findViewById(R.id.nav_my_publish_text);
        navPublishText = findViewById(R.id.nav_publish_text);
        navMessagesText = findViewById(R.id.nav_messages_text);
        navProfileText = findViewById(R.id.nav_profile_text);

        navHome.setOnClickListener(v -> navigateTo(NAV_HOME));
        navMyPublish.setOnClickListener(v -> navigateTo(NAV_MY_PUBLISH));
        navPublish.setOnClickListener(v -> navigateTo(NAV_PUBLISH));
        navMessages.setOnClickListener(v -> navigateTo(NAV_MESSAGES));
        navProfile.setOnClickListener(v -> navigateTo(NAV_PROFILE));
    }

    protected void updateNavSelection(int selectedIndex) {
        currentNavItem = selectedIndex;

        // 检查是否存在底部导航栏组件，如果不存在则直接返回
        if (navHome == null) return;

        resetAllNavItems();

        NavItem selectedNav = NAV_ITEMS.get(selectedIndex);
        if (selectedNav == null) return;

        switch (selectedIndex) {
            case NAV_HOME:
                applyNavSelection(navHomeIcon, navHomeText, true);
                break;
            case NAV_MY_PUBLISH:
                applyNavSelection(navMyPublishIcon, navMyPublishText, true);
                break;
            case NAV_PUBLISH:
                navPublishIcon.setColorFilter(Color.parseColor("#FFFFFF"));
                navPublishText.setTextColor(Color.parseColor("#FFFFFF"));
                navPublish.setBackgroundResource(R.drawable.bg_home_button_selected);
                break;
            case NAV_MESSAGES:
                applyNavSelection(navMessagesIcon, navMessagesText, true);
                break;
            case NAV_PROFILE:
                applyNavSelection(navProfileIcon, navProfileText, true);
                break;
        }
    }

    private void resetAllNavItems() {
        // 检查是否存在底部导航栏组件，如果不存在则直接返回
        if (navHome == null) return;

        navHomeIcon.setColorFilter(Color.parseColor(COLOR_UNSELECTED));
        navMyPublishIcon.setColorFilter(Color.parseColor(COLOR_UNSELECTED));
        navPublishIcon.setColorFilter(Color.parseColor(COLOR_UNSELECTED));
        navMessagesIcon.setColorFilter(Color.parseColor(COLOR_UNSELECTED));
        navProfileIcon.setColorFilter(Color.parseColor(COLOR_UNSELECTED));

        navHomeText.setTextColor(Color.parseColor(COLOR_UNSELECTED));
        navMyPublishText.setTextColor(Color.parseColor(COLOR_UNSELECTED));
        navPublishText.setTextColor(Color.parseColor(COLOR_UNSELECTED));
        navMessagesText.setTextColor(Color.parseColor(COLOR_UNSELECTED));
        navProfileText.setTextColor(Color.parseColor(COLOR_UNSELECTED));

        navPublish.setBackgroundResource(R.drawable.bg_home_button);
    }

    private void applyNavSelection(ImageView icon, TextView text, boolean isSelected) {
        String color = isSelected ? COLOR_SELECTED : COLOR_UNSELECTED;
        icon.setColorFilter(Color.parseColor(color));
        text.setTextColor(Color.parseColor(color));
    }
}
