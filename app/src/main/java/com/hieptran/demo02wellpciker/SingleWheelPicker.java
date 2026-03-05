package com.hieptran.demo02wellpciker;

import android.app.AlertDialog;
import android.content.Context;
import android.text.InputFilter;
import android.text.InputType;
import android.util.AttributeSet;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;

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
    private boolean isScrolling = false;

    private float touchStartY = 0;
    private static final float TAP_SLOP = 10f; // px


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

        setOnWheelChangeListener(new OnWheelChangeListener() {
            @Override
            public void onWheelScrolled(int offset) {

            }

            @Override
            public void onWheelSelected(int position) {
                Log.d(TAG, "onWheelSelected: " + position);
            }

            @Override
            public void onWheelScrollStateChanged(int state) {
                Log.d(TAG, "onWheelScrollStateChanged: " + state);
//                isScrolling = state != SCROLL_STATE_IDLE;
                if (state != SCROLL_STATE_IDLE) {
                    isScrolling = true;
                } else {
                    setTimeout(() -> isScrolling = false, 500);
                }
            }
        });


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

        this.setOnTouchListener(new OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent event) {
                Log.d(TAG, "onClick: hehe");
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        touchStartY = event.getY();
                        break;
                    case MotionEvent.ACTION_UP:
                        float dy = Math.abs(event.getY() - touchStartY);
                        if (dy < TAP_SLOP & !isScrolling) {
                            if (isTapOnSelectedItem(view, event.getY())) {
                                showKeyboardDialog(false);
                                return true; // consume event
                            }
                        }
                        break;
                }

                return false;
            }
        });

        this.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        });
    }

    public void setTimeout(Runnable runnable, long delayMillis) {
        new android.os.Handler(android.os.Looper.getMainLooper())
                .postDelayed(runnable, delayMillis);
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }


    /**
     * Item đang chọn nằm ở giữa picker.
     * Ước tính chiều cao mỗi item = chiều cao picker / visibleItemCount (mặc định 5).
     */
    private boolean isTapOnSelectedItem(View pickerView, float tapY) {
        int height = pickerView.getHeight();
        if (height == 0) return false;
        int visibleCount = 5; // khớp với setVisibleItemCount(5)
        float itemHeight = (float) height / visibleCount;
        float centerTop = itemHeight * (visibleCount / 2);       // item giữa bắt đầu
        float centerBottom = centerTop + itemHeight;              // item giữa kết thúc
        return tapY >= centerTop && tapY <= centerBottom;
    }


    private int dpToPx(Context context, int dp) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }


    private void showKeyboardDialog(boolean isHour) {
        Context context = getContext();
        EditText editText = new EditText(context);
        editText.setInputType(InputType.TYPE_CLASS_NUMBER);
        editText.setGravity(Gravity.CENTER);
        editText.setTextSize(32f);
        editText.setHint(isHour ? "00 - 23" : "00 - 59");

        // Giới hạn 2 ký tự
        editText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(2)});

        // Điền giá trị hiện tại
//        editText.setText(String.format("%02d", isHour ? selectedHour : selectedMinute));
        editText.selectAll();

        // Padding cho EditText trong dialog
        int pad = dpToPx(context, 20);
        editText.setPadding(pad, pad, pad, pad);

        new AlertDialog.Builder(context)
                .setTitle(isHour ? "Nhập giờ (0 - 23)" : "Nhập phút (0 - 59)")
                .setView(editText)
                .setPositiveButton("OK", (dialog, which) -> {
                    String input = editText.getText().toString().trim();
                    if (input.isEmpty()) return;
                    int value = Integer.parseInt(input);
                    Log.d(TAG, "showKeyboardDialog: " + value);
                })
                .setNegativeButton("Huỷ", null)
                .show();

        // Tự mở bàn phím
        editText.postDelayed(() -> {
            android.view.inputmethod.InputMethodManager imm =
                    (android.view.inputmethod.InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null)
                imm.showSoftInput(editText, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
        }, 100);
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