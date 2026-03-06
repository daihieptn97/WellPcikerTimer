package com.hieptran.demo02wellpciker;

public class DialogConfig {
    public String title = "Nhập giá trị";
    public String hint = "";
    public String positiveBtn = "OK";
    public String negativeBtn = "Huỷ";
    public int minValue = Integer.MIN_VALUE; // không giới hạn nếu MIN_VALUE
    public int maxValue = Integer.MAX_VALUE; // không giới hạn nếu MAX_VALUE
    public int maxLength = 10;                // giới hạn số ký tự
    public int prefill = Integer.MIN_VALUE; // giá trị điền sẵn (bỏ qua nếu MIN_VALUE)

    /**
     * Builder-style helpers để dùng linh hoạt
     */
    public DialogConfig title(String t) {
        this.title = t;
        return this;
    }

    public DialogConfig hint(String h) {
        this.hint = h;
        return this;
    }

    public DialogConfig range(int mn, int mx) {
        this.minValue = mn;
        this.maxValue = mx;
        return this;
    }

    public DialogConfig maxLength(int l) {
        this.maxLength = l;
        return this;
    }

    public DialogConfig prefill(int v) {
        this.prefill = v;
        return this;
    }

    public DialogConfig positiveBtn(String s) {
        this.positiveBtn = s;
        return this;
    }

    public DialogConfig negativeBtn(String s) {
        this.negativeBtn = s;
        return this;
    }
}
