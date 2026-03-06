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


    private DialogConfig customDialogConfig = null;


    public void setDialogConfig(DialogConfig config) {
        this.customDialogConfig = config;
    }


    public interface OnValueSelectedListener {
        void onValueSelected(int value);
    }


    public interface OnDialogValueConfirmedListener {
        void onConfirmed(int value);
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
                if (state != SCROLL_STATE_IDLE) {
                    isScrolling = true;
                } else {
                    setTimeout(() -> isScrolling = false, 500);
                }
            }
        });

        setOnItemSelectedListener((picker, data, position) -> {
            picker.setSelectedItemPosition(position);
            int value = minValue + position;
            Log.d(TAG, "init: " + position + "/" + value);
            if (onValueSelectedListener != null) {
                onValueSelectedListener.onValueSelected(value);
            }
        });

        this.setOnTouchListener((view, event) -> {
            Log.d(TAG, "onClick: hehe");
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    touchStartY = event.getY();
                    break;
                case MotionEvent.ACTION_UP:
                    super.performClick();
                    float dy = Math.abs(event.getY() - touchStartY);
                    if (dy < TAP_SLOP && !isScrolling) {

                        if (isTapOnSelectedItem(view, event.getY())) {
                            // Dùng config mặc định theo range của picker hiện tại
                            if (customDialogConfig == null) {
                                customDialogConfig = new DialogConfig()
                                        .title("Nhập giá trị (" + minValue + " - " + maxValue + ")")
                                        .hint(minValue + " - " + maxValue)
                                        .range(minValue, maxValue)
                                        .maxLength(String.valueOf(maxValue).length())
                                        .prefill(getSelectedValue());
                            }


                            showKeyboardDialog(customDialogConfig, value -> setSelectedValue(value));
                            return true;
                        }
                    }
                    break;
            }
            return false;
        });

        this.setOnClickListener(view -> {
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

    private boolean isTapOnSelectedItem(View pickerView, float tapY) {
        int height = pickerView.getHeight();
        if (height == 0) return false;
        int visibleCount = 5;
        float itemHeight = (float) height / visibleCount;
        float centerTop = itemHeight * (visibleCount / 2);
        float centerBottom = centerTop + itemHeight;
        return tapY >= centerTop && tapY <= centerBottom;
    }

    private int dpToPx(Context context, int dp) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    // ── Dialog ───────────────────────────────────────────────────────────────────

    /**
     * Hiện AlertDialog nhập số với config tuỳ chỉnh.
     *
     * @param config   Cấu hình tiêu đề, hint, giới hạn min/max, maxLength, prefill, v.v.
     * @param listener Callback trả về giá trị hợp lệ khi người dùng nhấn OK.
     *                 <p>
     *                 Ví dụ sử dụng:
     *                 <pre>
     *                                                   DialogConfig cfg = new DialogConfig()
     *                                                       .title("Nhập tuổi")
     *                                                       .hint("1 - 120")
     *                                                       .range(1, 120)
     *                                                       .maxLength(3)
     *                                                       .prefill(picker.getSelectedValue());
     *
     *                                                   picker.showKeyboardDialog(cfg, value -> picker.setSelectedValue(value));
     *                                                 </pre>
     */
    public void showKeyboardDialog(DialogConfig config, OnDialogValueConfirmedListener listener) {
        Context context = getContext();

        // ── EditText ──────────────────────────────────────────────────────────
        EditText editText = new EditText(context);
        editText.setInputType(InputType.TYPE_CLASS_NUMBER);
        editText.setGravity(Gravity.CENTER);
        editText.setTextSize(32f);

        if (config.hint != null && !config.hint.isEmpty()) {
            editText.setHint(config.hint);
        }

        editText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(config.maxLength)});

        if (config.prefill != Integer.MIN_VALUE) {
            editText.setText(String.valueOf(config.prefill));
            editText.selectAll();
        }

        int pad = dpToPx(context, 20);
        editText.setPadding(pad, pad, pad, pad);

        // ── AlertDialog ───────────────────────────────────────────────────────
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(config.title)
                .setView(editText)
                .setPositiveButton(config.positiveBtn, null) // set null để tự xử lý đóng
                .setNegativeButton(config.negativeBtn, null)
                .create();

        dialog.setOnShowListener(d -> {
            // Override nút OK để validate TRƯỚC khi đóng dialog
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String input = editText.getText().toString().trim();
                if (input.isEmpty()) {
                    editText.setError("Vui lòng nhập giá trị");
                    return;
                }

                int value;
                try {
                    value = Integer.parseInt(input);
                } catch (NumberFormatException e) {
                    Log.w(TAG, "showKeyboardDialog: giá trị không hợp lệ – " + input);
                    editText.setError("Giá trị không hợp lệ");
                    return;
                }

                // Kiểm tra giới hạn min
                if (config.minValue != Integer.MIN_VALUE && value < config.minValue) {
                    editText.setError("Giá trị tối thiểu là " + config.minValue);
                    return;
                }
                // Kiểm tra giới hạn max
                if (config.maxValue != Integer.MAX_VALUE && value > config.maxValue) {
                    editText.setError("Giá trị tối đa là " + config.maxValue);
                    return;
                }

                Log.d(TAG, "showKeyboardDialog confirmed: " + value);
                if (listener != null) listener.onConfirmed(value);
                dialog.dismiss();
            });
        });

        dialog.show();

        // Tự mở bàn phím
        editText.postDelayed(() -> {
            android.view.inputmethod.InputMethodManager imm =
                    (android.view.inputmethod.InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null)
                imm.showSoftInput(editText, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
        }, 100);
    }

    // ── Public API ───────────────────────────────────────────────────────────────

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