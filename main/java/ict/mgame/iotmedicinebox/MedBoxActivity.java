package ict.mgame.iotmedicinebox;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MedBoxActivity extends Activity implements BluetoothService.BluetoothListener {
    private static final String TAG = "MedBoxActivity";

    private BluetoothService bluetoothService;
    private boolean isBound = false;
    private boolean isConnected = false;
    private TextView connectionStatus;

    // Service connection
    private ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName className, IBinder service) {
            BluetoothService.LocalBinder binder = (BluetoothService.LocalBinder) service;
            bluetoothService = binder.getService();
            bluetoothService.setListener(MedBoxActivity.this);
            isBound = true;

            Log.d(TAG, "Bluetooth service connected");
        }

        @Override
        public void onServiceDisconnected(ComponentName arg0) {
            isBound = false;
            bluetoothService = null;
            Log.d(TAG, "Bluetooth service disconnected");
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medbox);

        setupUI();
    }

    private void setupUI() {
        // 由于XML中没有ID，我们需要通过其他方式找到视图

        // 找到连接状态TextView（通过文本内容）
        connectionStatus = findTextViewByText("Device Connected");

        // 绑定蓝牙服务
        Intent intent = new Intent(this, BluetoothService.class);
        bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);

        // 设置返回按钮点击监听器
        setupBackButton();

        // 设置MedBox Logo点击监听器
        setupMedBoxLogo();

        // 设置卡片点击监听器
        setupCardClickListeners();

        updateConnectionStatus();
    }

    private void setupBackButton() {
        // 通过遍历找到返回按钮
        ViewGroup topBar = findViewById(R.id.topBar);
        if (topBar != null) {
            for (int i = 0; i < topBar.getChildCount(); i++) {
                View child = topBar.getChildAt(i);
                if (child instanceof android.widget.ImageView) {
                    // 假设第一个ImageView是返回按钮
                    child.setOnClickListener(v -> finish());
                    break;
                }
            }
        }
    }

    private void setupMedBoxLogo() {
        // 找到MedBox Logo RelativeLayout（通过结构定位）
        ViewGroup mainContent = (ViewGroup) ((ViewGroup) findViewById(android.R.id.content)).getChildAt(0);
        if (mainContent != null) {
            // 找到第二个LinearLayout（主要内容区域）
            ViewGroup contentLayout = null;
            for (int i = 0; i < mainContent.getChildCount(); i++) {
                View child = mainContent.getChildAt(i);
                if (child instanceof LinearLayout && child.getId() != R.id.topBar) {
                    contentLayout = (ViewGroup) child;
                    break;
                }
            }

            if (contentLayout != null) {
                // 在内容区域中找到RelativeLayout（MedBox Logo）
                for (int i = 0; i < contentLayout.getChildCount(); i++) {
                    View child = contentLayout.getChildAt(i);
                    if (child instanceof RelativeLayout) {
                        child.setClickable(true);
                        child.setOnClickListener(v -> connectBluetooth());
                        break;
                    }
                }
            }
        }
    }

    private void setupCardClickListeners() {
        // 找到GridLayout
        GridLayout gridLayout = findGridLayout();
        if (gridLayout != null) {
            // 按顺序设置卡片点击监听器
            for (int i = 0; i < gridLayout.getChildCount(); i++) {
                final int position = i;
                View card = gridLayout.getChildAt(i);
                card.setClickable(true);

                switch (position) {
                    case 0: // Light Up
                        card.setOnClickListener(v -> showLedSelectionDialog());
                        break;
                    case 1: // Open Box
                        card.setOnClickListener(v -> showBoxSelectionDialog());
                        break;
                    case 2: // Find Device
                        card.setOnClickListener(v -> {
                            Toast.makeText(this, "Find Device feature coming soon", Toast.LENGTH_SHORT).show();
                        });
                        break;
                    case 3: // Disconnect
                        card.setOnClickListener(v -> disconnectBluetooth());
                        break;
                }
            }
        }
    }

    private GridLayout findGridLayout() {
        ViewGroup mainContent = (ViewGroup) ((ViewGroup) findViewById(android.R.id.content)).getChildAt(0);
        if (mainContent != null) {
            // 找到第二个LinearLayout（主要内容区域）
            ViewGroup contentLayout = null;
            for (int i = 0; i < mainContent.getChildCount(); i++) {
                View child = mainContent.getChildAt(i);
                if (child instanceof LinearLayout && child.getId() != R.id.topBar) {
                    contentLayout = (ViewGroup) child;
                    break;
                }
            }

            if (contentLayout != null) {
                // 在内容区域中找到GridLayout
                for (int i = 0; i < contentLayout.getChildCount(); i++) {
                    View child = contentLayout.getChildAt(i);
                    if (child instanceof GridLayout) {
                        return (GridLayout) child;
                    }
                }
            }
        }
        return null;
    }

    private TextView findTextViewByText(String targetText) {
        ViewGroup mainContent = (ViewGroup) ((ViewGroup) findViewById(android.R.id.content)).getChildAt(0);
        if (mainContent != null) {
            // 找到第二个LinearLayout（主要内容区域）
            ViewGroup contentLayout = null;
            for (int i = 0; i < mainContent.getChildCount(); i++) {
                View child = mainContent.getChildAt(i);
                if (child instanceof LinearLayout && child.getId() != R.id.topBar) {
                    contentLayout = (ViewGroup) child;
                    break;
                }
            }

            if (contentLayout != null) {
                // 在内容区域中查找TextView
                return findTextViewByTextRecursive(contentLayout, targetText);
            }
        }
        return null;
    }

    private TextView findTextViewByTextRecursive(ViewGroup parent, String targetText) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child instanceof TextView) {
                TextView textView = (TextView) child;
                if (targetText.equals(textView.getText().toString())) {
                    return textView;
                }
            } else if (child instanceof ViewGroup) {
                TextView found = findTextViewByTextRecursive((ViewGroup) child, targetText);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private void connectBluetooth() {
        if (bluetoothService != null && bluetoothService.connect()) {
            Log.d(TAG, "Bluetooth connection initiated");
            Toast.makeText(this, "Connecting to Medicine Box...", Toast.LENGTH_SHORT).show();
        } else {
            Log.e(TAG, "Failed to initiate Bluetooth connection");
            Toast.makeText(this, "Failed to connect to Bluetooth service", Toast.LENGTH_SHORT).show();
        }
    }

    private void disconnectBluetooth() {
        if (bluetoothService != null) {
            bluetoothService.disconnect();
        }
        isConnected = false;
        updateConnectionStatus();
        Log.d(TAG, "Bluetooth disconnected by user");
        Toast.makeText(this, "Disconnected from Medicine Box", Toast.LENGTH_SHORT).show();
    }

    private void showLedSelectionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Box to Light Up");

        String[] boxes = {"Box 1", "Box 2", "Box 3"};
        builder.setItems(boxes, (dialog, which) -> {
            switch (which) {
                case 0:
                    turnOnLed(1);
                    break;
                case 1:
                    turnOnLed(2);
                    break;
                case 2:
                    turnOnLed(3);
                    break;
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showBoxSelectionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Box to Open");

        String[] boxes = {"Box 1", "Box 2", "Box 3"};
        builder.setItems(boxes, (dialog, which) -> {
            switch (which) {
                case 0:
                    openBox(1);
                    break;
                case 1:
                    openBox(2);
                    break;
                case 2:
                    openBox(3);
                    break;
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void turnOnLed(int boxNumber) {
        if (!isConnected) {
            Toast.makeText(this, "Please connect to MedBox first", Toast.LENGTH_SHORT).show();
            return;
        }

        String command = "Box" + boxNumber + "_LED_ON";
        bluetoothService.sendCommand(command);
        Log.d(TAG, "LED ON command sent: " + command + " - Reminding to take medicine from Box " + boxNumber);
        Toast.makeText(this, "Lighting up Box " + boxNumber, Toast.LENGTH_SHORT).show();

        // Schedule automatic turn off after 3 seconds
        new android.os.Handler().postDelayed(() -> {
            if (isConnected && bluetoothService != null) {
                String offCommand = "Box" + boxNumber + "_LED_OFF";
                bluetoothService.sendCommand(offCommand);
                Log.d(TAG, "LED auto-off: " + offCommand);
            }
        }, 3000);
    }

    private void openBox(int boxNumber) {
        if (!isConnected) {
            Toast.makeText(this, "Please connect to MedBox first", Toast.LENGTH_SHORT).show();
            return;
        }

        String openCommand = "Box" + boxNumber + "_OPEN";
        bluetoothService.sendCommand(openCommand);
        Log.d(TAG, "Box OPEN command sent: " + openCommand + " - Confirming medicine taken from Box " + boxNumber);
        Toast.makeText(this, "Opening Box " + boxNumber, Toast.LENGTH_SHORT).show();

        // Schedule automatic close after 5 seconds
        new android.os.Handler().postDelayed(() -> {
            if (isConnected && bluetoothService != null) {
                String closeCommand = "Box" + boxNumber + "_CLOSE";
                bluetoothService.sendCommand(closeCommand);
                Log.d(TAG, "Box auto-close: " + closeCommand);
            }
        }, 5000);
    }

    private void updateConnectionStatus() {
        runOnUiThread(() -> {
            if (connectionStatus != null) {
                if (isConnected) {
                    connectionStatus.setText("Device Connected");
                    connectionStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                } else {
                    connectionStatus.setText("Device Disconnected");
                    connectionStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                }
            }
        });
    }

    // BluetoothService.BluetoothListener implementations
    @Override
    public void onBluetoothDataReceived(String data) {
        Log.d(TAG, "Bluetooth data received: " + data);
    }

    @Override
    public void onBluetoothStatusChanged(String status) {
        Log.d(TAG, "Bluetooth status: " + status);
        runOnUiThread(() -> {
            if (status.contains("Connected")) {
                isConnected = true;
            } else if (status.contains("Disconnected")) {
                isConnected = false;
            }
            updateConnectionStatus();
            Toast.makeText(this, status, Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public void onBluetoothError(String error) {
        Log.e(TAG, "Bluetooth error: " + error);
        runOnUiThread(() -> {
            isConnected = false;
            updateConnectionStatus();
            Toast.makeText(this, "Error: " + error, Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isBound) {
            unbindService(serviceConnection);
            isBound = false;
        }
    }
}