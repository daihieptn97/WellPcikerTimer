package com.hieptran.demo02wellpciker;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private SingleWheelPicker agePicker;
    private SingleWheelPicker scorePicker;
    private TimeWheelPicker timePicker;
    private TextView tvResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvResult = findViewById(R.id.tvResult);
        agePicker = findViewById(R.id.agePicker);
        scorePicker = findViewById(R.id.scorePicker);
        timePicker = findViewById(R.id.timePicker);

        setupAgePicker();
        setupScorePicker();
        setupTimePicker();
//        setupWorkTimePicker();
    }

    private void setupAgePicker() {
        agePicker.setRange(1, 100);
        agePicker.setSelectedValue(25); // Chọn sẵn 25

        agePicker.setOnValueSelectedListener(value ->
                tvResult.setText("Tuổi: " + value)
        );
    }

    private void setupScorePicker() {
        scorePicker.setRange(0, 3600);
        scorePicker.setSelectedValue(7);

        scorePicker.setItemTextColor(Color.GREEN);
        scorePicker.setItemTextSize(80); // sp
        scorePicker.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);


        DialogConfig cfg = new DialogConfig()
                .title("Nhập điểm (0 - 3600)")
                .hint("0 - 3600")
                .range(0, 3600)
                .maxLength(4)
                .prefill(scorePicker.getSelectedValue());

        scorePicker.setDialogConfig(cfg);


        scorePicker.setOnValueSelectedListener(value ->
                tvResult.setText("Điểm: " + value)
        );
    }


    //    /** Picker giờ:phút tự do (không giới hạn) */
    private void setupTimePicker() {
        timePicker.setTime(8, 30); // Mặc định 08:30

        // Lắng nghe thay đổi
        timePicker.setOnTimeSelectedListener((hour, minute) -> {
            Log.d("TIME", "Chọn: " + hour + ":" + minute);
            // hoặc dùng timePicker.getTimeString() → "08:30"
        });
    }

//    /** Picker giờ làm việc: chỉ từ 08:00 → 17:30 */
//    private void setupWorkTimePicker() {
//        workTimePicker.setTimeLimit(8, 0, 17, 30);
//        workTimePicker.setTime(9, 0);
//
//        workTimePicker.setOnTimeSelectedListener(new TimeWheelPicker.OnTimeSelectedListener() {
//            @Override
//            public void onTimeSelected(int hour, int minute, String formattedTime) {
//                tvResult.setText("Giờ làm việc: " + formattedTime);
//            }
//
//            @Override
//            public void onInvalidTime(String message) {
//                tvResult.setText("⚠️ " + message);
//            }
//        });
//    }
}