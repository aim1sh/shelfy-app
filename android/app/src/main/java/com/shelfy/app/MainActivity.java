package com.shelfy.app;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.splashscreen.SplashScreen;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import com.shelfy.app.ui.CommentsSheet;
import com.shelfy.app.ui.ShelfSheet;
import com.shelfy.app.ui.ShelfyViewModel;
import com.shelfy.app.ui.designsystem.ShelfyTabBar;
import com.shelfy.app.ui.designsystem.ToastHost;
import com.shelfy.app.util.UiUtils;

public class MainActivity extends AppCompatActivity {

    private ShelfyViewModel vm;
    private NavController navController;
    private ShelfyTabBar tabBar;
    private ToastHost toastHost;
    private TextView offlineBanner;
    private String appliedTheme = "Parchment";
    private ConnectivityManager.NetworkCallback networkCallback;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);

        String savedTheme = getSharedPreferences("shelfy_app_prefs", Context.MODE_PRIVATE)
                .getString("theme_name", "Parchment");
        appliedTheme = savedTheme;
        applyShelfyTheme(savedTheme);

        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_main);

        boolean isDark = "Lamplight".equals(savedTheme);
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(!isDark);
        controller.setAppearanceLightNavigationBars(!isDark);

        vm = new ViewModelProvider(this).get(ShelfyViewModel.class);
        vm.getTheme().observe(this, t -> {
            if (t != null && !t.equals(appliedTheme)) {
                recreate();
            }
        });

        View root = findViewById(R.id.main_root);
        tabBar = findViewById(R.id.shelfy_tab_bar);
        toastHost = findViewById(R.id.toast_host);
        offlineBanner = findViewById(R.id.offline_banner);

        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets sys = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            int bottomPad = Math.max(sys.bottom, ime.bottom);
            v.setPadding(sys.left, sys.top, sys.right, bottomPad);
            return WindowInsetsCompat.CONSUMED;
        });

        NavHostFragment host = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        if (host != null) {
            navController = host.getNavController();
            setupNavigation();
        }

        setupConnectivityMonitor();
        handleDeepLinkIntent(getIntent());
    }

    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        handleDeepLinkIntent(intent);
    }

    private void applyShelfyTheme(String name) {
        if ("Lamplight".equals(name)) {
            setTheme(R.style.Theme_Shelfy_Lamplight);
        } else if ("Antique".equals(name)) {
            setTheme(R.style.Theme_Shelfy_Antique);
        } else {
            setTheme(R.style.Theme_Shelfy);
        }
    }

    private void setupNavigation() {
        navController.addOnDestinationChangedListener((controller, dest, args) -> {
            boolean showTabs = isTopLevelDestination(dest, args);
            tabBar.setVisibility(showTabs ? View.VISIBLE : View.GONE);
            if (showTabs) {
                tabBar.setActiveTab(tabForDestination(dest.getId()), true);
            }
        });

        tabBar.setOnTabSelectListener(tab -> {
            int targetId = destinationForTab(tab);
            NavDestination cur = navController.getCurrentDestination();
            if (cur != null && cur.getId() == targetId && isTopLevelDestination(cur, null)) {
                return;
            }
            NavOptions.Builder opts = new NavOptions.Builder()
                    .setPopUpTo(R.id.homeFragment, false)
                    .setLaunchSingleTop(true);
            if (UiUtils.animationsEnabled(this)) {
                opts.setEnterAnim(R.animator.fade_in).setExitAnim(R.animator.fade_out);
            }
            navController.navigate(targetId, null, opts.build());
        });
    }

    private boolean isTopLevelDestination(NavDestination dest, @Nullable Bundle args) {
        int id = dest.getId();
        if (id == R.id.homeFragment || id == R.id.shelfFragment || id == R.id.journalFragment) {
            return true;
        }
        if (id == R.id.discoverFragment) {
            return args == null || args.getString("genre") == null;
        }
        if (id == R.id.profileFragment) {
            return args == null || args.getString("readerId") == null;
        }
        return false;
    }

    private ShelfyTabBar.Tab tabForDestination(int destId) {
        if (destId == R.id.discoverFragment) return ShelfyTabBar.Tab.DISCOVER;
        if (destId == R.id.shelfFragment) return ShelfyTabBar.Tab.SHELF;
        if (destId == R.id.journalFragment) return ShelfyTabBar.Tab.JOURNAL;
        if (destId == R.id.profileFragment) return ShelfyTabBar.Tab.PROFILE;
        return ShelfyTabBar.Tab.HOME;
    }

    private int destinationForTab(ShelfyTabBar.Tab tab) {
        switch (tab) {
            case DISCOVER: return R.id.discoverFragment;
            case SHELF: return R.id.shelfFragment;
            case JOURNAL: return R.id.journalFragment;
            case PROFILE: return R.id.profileFragment;
            default: return R.id.homeFragment;
        }
    }

    private void handleDeepLinkIntent(@Nullable Intent intent) {
        if (intent == null || navController == null) return;
        String route = intent.getStringExtra("route");
        String bookId = intent.getStringExtra("bookId");
        if ("book".equals(route) && bookId != null && !bookId.isEmpty() && vm.authRepo.getCurrentUser() != null) {
            Bundle b = new Bundle();
            b.putString("bookId", bookId);
            navController.navigate(R.id.bookDetailsFragment, b, pageTurnOptions());
        } else if ("notifications".equals(route) && vm.authRepo.getCurrentUser() != null) {
            navController.navigate(R.id.notificationsFragment, null, pageTurnOptions());
        }
    }

    public NavOptions pageTurnOptions() {
        NavOptions.Builder b = new NavOptions.Builder();
        if (UiUtils.animationsEnabled(this)) {
            b.setEnterAnim(R.animator.page_in)
                    .setExitAnim(R.animator.fade_out)
                    .setPopEnterAnim(R.animator.page_back)
                    .setPopExitAnim(R.animator.fade_out);
        }
        return b.build();
    }

    public void showToast(String message) {
        if (toastHost != null) toastHost.show(message);
    }

    public void showErrorToast(String message) {
        if (toastHost != null) toastHost.showError(message);
    }

    public void openShelfSheet(String bookId) {
        ShelfSheet.newInstance(bookId).show(getSupportFragmentManager(), "shelf_sheet");
    }

    public void openCommentsSheet(String collection, String docId, String title, @Nullable String ownerUid, @Nullable String bookId) {
        CommentsSheet.newInstance(collection, docId, title, ownerUid, bookId).show(getSupportFragmentManager(), "comments_sheet");
    }

    private void setupConnectivityMonitor() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return;
        updateOfflineBanner(isConnected(cm));
        networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(@NonNull Network network) {
                runOnUiThread(() -> updateOfflineBanner(true));
            }

            @Override
            public void onLost(@NonNull Network network) {
                runOnUiThread(() -> updateOfflineBanner(false));
            }
        };
        cm.registerNetworkCallback(new NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build(), networkCallback);
    }

    private boolean isConnected(ConnectivityManager cm) {
        Network active = cm.getActiveNetwork();
        if (active == null) return false;
        NetworkCapabilities caps = cm.getNetworkCapabilities(active);
        return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    private void updateOfflineBanner(boolean online) {
        if (offlineBanner != null) {
            offlineBanner.setVisibility(online ? View.GONE : View.VISIBLE);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (networkCallback != null) {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm != null) {
                cm.unregisterNetworkCallback(networkCallback);
            }
        }
    }
}
