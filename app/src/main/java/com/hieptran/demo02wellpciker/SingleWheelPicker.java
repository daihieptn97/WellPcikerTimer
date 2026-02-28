package com.hieptran.demo02wellpciker;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;

import com.hieptran.demo02wellpciker.wheelpicker.WheelPicker;

import java.util.ArrayList;
import java.util.List;

/**
 * Picker đơn - truyền min/max để tự tạo danh sách số
 * Hoặc truyền List<String> tuỳ ý
 */
public class SingleWheelPicker extends WheelPicker {

    private static final String TAG = "DEBUGWWW";
    private int minValue = 0;
    private int maxValue = 100;
    private OnValueSelectedListener onValueSelectedListener;

    public interface OnValueSelectedListener {
        void onValueSelected(int value);
    }

    public SingleWheelPicker(Context context) {
        super(context);
        init();
    }

    public SingleWheelPicker(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        setCurved(true);
        setAtmospheric(true);
        setVisibleItemCount(5);
        setCyclic(false);
        setIndicator(true);



        // ✅ Fix snap ngay trong init của custom picker
        setOnItemSelectedListener((picker, data, position) -> {
            picker.setSelectedItemPosition(position); // snap về đúng ô
            int value = minValue + position;
            Log.d(TAG, "init: " + position + "/" + value);
            if (onValueSelectedListener != null) {
                 value = minValue + position;
                onValueSelectedListener.onValueSelected(value);
            }
        });

//        setOnItemSelectedListener((picker, data, position) -> {
//            if (onValueSelectedListener != null) {
//                int value = minValue + position;
//                onValueSelectedListener.onValueSelected(value);
//            }
//        });
    }

    /**
     * Set khoảng giá trị min → max, tự sinh danh sách
     */
    public void setRange(int min, int max) {
        if (min > max) throw new IllegalArgumentException("min không được lớn hơn max");
        this.minValue = min;
        this.maxValue = max;

        List<String> data = new ArrayList<>();
        for (int i = min; i <= max; i++) {
            data.add(String.valueOf(i));
        }
        setData(data);
        setSelectedItemPosition(0);
    }

    /**
     * Set giá trị được chọn
     */
    public void setSelectedValue(int value) {
        if (value < minValue || value > maxValue) return;
        setSelectedItemPosition(value - minValue);
    }

    /**
     * Lấy giá trị hiện tại
     */
    public int getSelectedValue() {
        return minValue + getCurrentItemPosition();
    }

    public void setOnValueSelectedListener(OnValueSelectedListener listener) {
        this.onValueSelectedListener = listener;
    }

    /**
     * Dùng khi muốn truyền danh sách String tuỳ ý (không phải số)
     */
    public void setStringData(List<String> items) {
        setData(items);
        setSelectedItemPosition(0);
    }
}