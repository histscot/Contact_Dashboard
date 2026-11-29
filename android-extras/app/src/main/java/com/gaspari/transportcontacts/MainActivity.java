package com.gaspari.transportcontacts;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    // Refresh the home-screen widget whenever you leave the app, so its
    // "recent carriers" list matches what you just looked at.
    @Override
    public void onPause() {
        super.onPause();
        try {
            GimmickWidget.refreshAll(this);
        } catch (Exception ignored) {
        }
    }
}
