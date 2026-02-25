package com.hieptran.demo02wellpciker;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.aigestudio.wheelpicker.WheelPicker;

import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private WheelPicker wheelPicker;
    private TextView tvResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        wheelPicker = findViewById(R.id.wheelPicker);
        tvResult = findViewById(R.id.tvResult);

        // Dữ liệu hiển thị
        List<String> data = Arrays.asList(
                "Monday", "Tuesday", "Wednesday",
                "Thursday", "Friday", "Saturday", "Sunday"
        );

        wheelPicker.setData(data);

        // Cấu hình WheelPicker
        wheelPicker.setCyclic(true);         // Cuộn vô hạn
        wheelPicker.setCurved(true);         // Hiệu ứng cong 3D
        wheelPicker.setAtmospheric(true);    // Hiệu ứng mờ dần 2 đầu
        wheelPicker.setVisibleItemCount(5);  // Hiển thị 5 item
        wheelPicker.setSelectedItemPosition(0); // Mặc định chọn item đầu tiên

        // Lắng nghe sự kiện chọn item
        wheelPicker.setOnItemSelectedListener((picker, data1, position) -> {
            String selected = data1.toString();
            tvResult.setText("Đã chọn: " + selected);
            Toast.makeText(this, "Selected: " + selected, Toast.LENGTH_SHORT).show();
            System.out.println("Selected: " + selected + " | Position: " + position);
        });
    }
}