package com.orjinaladam.katarcuzdani;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(EzanPlugin.class);
        super.onCreate(savedInstanceState);
    }
}
