package com.hieptran.demo02wellpciker;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.LinearLayout;
import android.widget.TextView;


import com.hieptran.demo02wellpciker.wheelpicker.WheelPicker;

import java.util.ArrayList;
import java.util.List;

/**
 * Picker giờ:phút - validate giờ 0-23, phút 0-59
 * Nếu có setMinTime/setMaxTime thì block giờ/phút ngoài khoảng
 */
public class TimeWheelPicker extends LinearLayout {

    private WheelPicker hourPicker;
    private WheelPicker minutePicker;
    private TextView tvColon;

    private int selectedHour = 0;
    private int selectedMinute = 0;

    // Giới hạn thời gian (tuỳ chọn)
    private int minHour = 0, minMinute = 0;
    private int maxHour = 23, maxMinute = 59;
    private boolean hasTimeLimit = false;

    private OnTimeSelectedListener onTimeSelectedListener;

    public interface OnTimeSelectedListener {
        void onTimeSelected(int hour, int minute, String formattedTime);
        void onInvalidTime(String message);
    }

    public TimeWheelPicker(Context context) {
        super(context);
        init(context);
    }

    public TimeWheelPicker(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        setOrientation(HORIZONTAL);
        setGravity(android.view.Gravity.CENTER);

        // Tạo Hour Picker
        hourPicker = new WheelPicker(context);
        LinearLayout.LayoutParams hourParams = new LinearLayout.LayoutParams(
                dpToPx(context, 80),
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        hourPicker.setLayoutParams(hourParams);

        // Dấu ":"
        tvColon = new TextView(context);
        tvColon.setText(":");
        tvColon.setTextSize(28);
        tvColon.setTextColor(0xFF333333);
        tvColon.setPadding(8, 0, 8, 0);

        // Tạo Minute Picker
        minutePicker = new WheelPicker(context);
        LinearLayout.LayoutParams minuteParams = new LinearLayout.LayoutParams(
                dpToPx(context, 80),
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        minutePicker.setLayoutParams(minuteParams);

        // Config chung
        configPicker(hourPicker);
        configPicker(minutePicker);

        // Set dữ liệu mặc định
        hourPicker.setData(generateHourList(0, 23));
        minutePicker.setData(generateMinuteList());

        addView(hourPicker);
        addView(tvColon);
        addView(minutePicker);

        // Lắng nghe giờ
        hourPicker.setOnItemSelectedListener((picker, data, position) -> {
            selectedHour = position; // 0-23
            // Nếu giờ đang ở ranh giới min/max thì cập nhật lại danh sách phút
            if (hasTimeLimit) {
                updateMinuteRange();
            }
            notifyTimeChanged();
        });

        // Lắng nghe phút
        minutePicker.setOnItemSelectedListener((picker, data, position) -> {
            if (hasTimeLimit) {
                selectedMinute = getActualMinute(position);
            } else {
                selectedMinute = position;
            }
            notifyTimeChanged();
        });
    }

    private void configPicker(WheelPicker picker) {
        picker.setCurved(true);
        picker.setAtmospheric(true);
        picker.setVisibleItemCount(5);
        picker.setCyclic(true);
        picker.setIndicator(true);
        picker.setIndicatorColor(0xFFFF5722);
        picker.setCurtain(true);
        picker.setCurtainColor(0x22FF5722);
        picker.setSelectedItemTextColor(0xFFFF5722);
        picker.setItemTextColor(0xFF999999);
    }

    /**
     * Set giới hạn thời gian, VD: setTimeLimit(8,0,17,30) → chỉ cho chọn 08:00 - 17:30
     */
    public void setTimeLimit(int minHour, int minMinute, int maxHour, int maxMinute) {
        if (!isValidTime(minHour, minMinute) || !isValidTime(maxHour, maxMinute)) {
            throw new IllegalArgumentException("Thời gian giới hạn không hợp lệ");
        }
        if (minHour * 60 + minMinute >= maxHour * 60 + maxMinute) {
            throw new IllegalArgumentException("minTime phải nhỏ hơn maxTime");
        }

        this.minHour = minHour;
        this.minMinute = minMinute;
        this.maxHour = maxHour;
        this.maxMinute = maxMinute;
        this.hasTimeLimit = true;

        // Cập nhật danh sách giờ theo giới hạn
        hourPicker.setData(generateHourList(minHour, maxHour));
        selectedHour = minHour;
        selectedMinute = minMinute;

        updateMinuteRange();
    }

    /**
     * Cập nhật danh sách phút khi giờ thay đổi (trong chế độ có giới hạn)
     */
    private void updateMinuteRange() {
        int currentHour = minHour + hourPicker.getCurrentItemPosition();
        int mStart = (currentHour == minHour) ? minMinute : 0;
        int mEnd   = (currentHour == maxHour) ? maxMinute : 59;

        List<String> minuteList = new ArrayList<>();
        for (int m = mStart; m <= mEnd; m++) {
            minuteList.add(String.format("%02d", m));
        }
        minutePicker.setData(minuteList);
        selectedMinute = mStart;
    }

    private int getActualMinute(int position) {
        int currentHour = minHour + hourPicker.getCurrentItemPosition();
        int mStart = (currentHour == minHour) ? minMinute : 0;
        return mStart + position;
    }

    /**
     * Validate hợp lệ và callback
     */
    private void notifyTimeChanged() {
        if (onTimeSelectedListener == null) return;

        String formatted = String.format("%02d:%02d", selectedHour, selectedMinute);

        // Kiểm tra giờ hợp lệ 0-23, phút 0-59
        if (!isValidTime(selectedHour, selectedMinute)) {
            onTimeSelectedListener.onInvalidTime("Thời gian không hợp lệ: " + formatted);
            return;
        }

        // Kiểm tra trong khoảng giới hạn nếu có set
        if (hasTimeLimit) {
            int totalMinutes = selectedHour * 60 + selectedMinute;
            int minTotal = minHour * 60 + minMinute;
            int maxTotal = maxHour * 60 + maxMinute;

            if (totalMinutes < minTotal || totalMinutes > maxTotal) {
                onTimeSelectedListener.onInvalidTime(
                    String.format("Thời gian %s ngoài khoảng %02d:%02d - %02d:%02d",
                        formatted, minHour, minMinute, maxHour, maxMinute)
                );
                return;
            }
        }

        onTimeSelectedListener.onTimeSelected(selectedHour, selectedMinute, formatted);
    }

    /**
     * Set thời gian mặc định
     */
    public void setTime(int hour, int minute) {
        if (!isValidTime(hour, minute)) return;
        selectedHour = hour;
        selectedMinute = minute;

        if (hasTimeLimit) {
            hourPicker.setSelectedItemPosition(hour - minHour);
            updateMinuteRange();
        } else {
            hourPicker.setSelectedItemPosition(hour);
            minutePicker.setSelectedItemPosition(minute);
        }
    }

    public int getSelectedHour() { return selectedHour; }
    public int getSelectedMinute() { return selectedMinute; }
    public String getFormattedTime() {
        return String.format("%02d:%02d", selectedHour, selectedMinute);
    }

    public void setOnTimeSelectedListener(OnTimeSelectedListener listener) {
        this.onTimeSelectedListener = listener;
    }

    // ---- Helpers ----

    private boolean isValidTime(int hour, int minute) {
        return hour >= 0 && hour <= 23 && minute >= 0 && minute <= 59;
    }

    private List<String> generateHourList(int from, int to) {
        List<String> list = new ArrayList<>();
        for (int h = from; h <= to; h++) {
            list.add(String.format("%02d", h));
        }
        return list;
    }

    private List<String> generateMinuteList() {
        List<String> list = new ArrayList<>();
        for (int m = 0; m <= 59; m++) {
            list.add(String.format("%02d", m));
        }
        return list;
    }

    private int dpToPx(Context context, int dp) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}