package com.hieptran.demo02wellpciker;

import android.content.Context;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

public class TimeWheelPicker extends LinearLayout {

    private SingleWheelPicker hourPicker;
    private SingleWheelPicker minutePicker;
    private OnTimeSelectedListener onTimeSelectedListener;

    private int selectedHour = 0;
    private int selectedMinute = 0;

    public interface OnTimeSelectedListener {
        void onTimeSelected(int hour, int minute);
    }

    public TimeWheelPicker(Context context) {
        super(context);
        init(context);
    }

    public TimeWheelPicker(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public TimeWheelPicker(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER);

        // --- Hour Picker ---
        hourPicker = new SingleWheelPicker(context);
        hourPicker.setRange(0, 23);
        LayoutParams hourParams = new LayoutParams(0, LayoutParams.MATCH_PARENT, 1f);
        hourPicker.setLayoutParams(hourParams);

        // --- Dấu ":" ở giữa ---
        TextView colon = new TextView(context);
        colon.setText(":");
        colon.setTextSize(28f);
        colon.setGravity(Gravity.CENTER);
        LayoutParams colonParams = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        colonParams.setMargins(8, 0, 8, 0);
        colon.setLayoutParams(colonParams);

        // --- Minute Picker ---
        minutePicker = new SingleWheelPicker(context);
        minutePicker.setRange(0, 59);
        LayoutParams minuteParams = new LayoutParams(0, LayoutParams.MATCH_PARENT, 1f);
        minutePicker.setLayoutParams(minuteParams);

        addView(hourPicker);
        addView(colon);
        addView(minutePicker);

        // --- Lắng nghe thay đổi ---
        hourPicker.setOnValueSelectedListener(value -> {
            selectedHour = value;
            notifyListener();
        });

        minutePicker.setOnValueSelectedListener(value -> {
            selectedMinute = value;
            notifyListener();
        });
    }

    private void notifyListener() {
        if (onTimeSelectedListener != null) {
            onTimeSelectedListener.onTimeSelected(selectedHour, selectedMinute);
        }
    }

    // --- Public API ---

    public void setTime(int hour, int minute) {
        selectedHour = hour;
        selectedMinute = minute;
        hourPicker.setSelectedValue(hour);
        minutePicker.setSelectedValue(minute);
    }

    public int getSelectedHour() { return selectedHour; }
    public int getSelectedMinute() { return selectedMinute; }

    public String getTimeString() {
        return String.format("%02d:%02d", selectedHour, selectedMinute);
    }

    public void setOnTimeSelectedListener(OnTimeSelectedListener listener) {
        this.onTimeSelectedListener = listener;
    }
}