package com.mano.tasbeeh;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#06161A"), CARD = Color.parseColor("#102A2E"), ACC = Color.parseColor("#2DD4BF"),
            TXT = Color.parseColor("#EDFBF9"), SUB = Color.parseColor("#8DB5B0"), GRN = Color.parseColor("#4ADE80"), AMB = Color.parseColor("#FBBF24"), DEEP = Color.parseColor("#0E4440");
    static final String[] ZK = {"سبحان الله", "الحمد لله", "الله أكبر", "لا إله إلا الله", "أستغفر الله", "سبحان الله وبحمده", "اللهم صل على محمد"};
    SharedPreferences sp; LinearLayout body; int sel, target;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    String day() { return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()); }
    int cnt(int i) { return sp.getInt("c" + i, 0); }
    int today() { return sp.getString("day", "").equals(day()) ? sp.getInt("today", 0) : 0; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0); sel = sp.getInt("sel", 0); target = sp.getInt("t", 33);
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("📿 مسبحتي", 30, ACC, true));
        c.addView(tv("عدّاد تسبيح بدون إنترنت، يحفظ عدّك ويحسب يومك", 14, SUB, false));
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); c.addView(body, lp(14));
        setContentView(sv); render();
    }

    void tap() {
        int c = cnt(sel) + 1; int tdy = today() + 1;
        sp.edit().putInt("c" + sel, c).putString("day", day()).putInt("today", tdy).putInt("total", sp.getInt("total", 0) + 1).apply();
        if (target > 0 && c == target) { try { ((android.os.Vibrator) getSystemService(VIBRATOR_SERVICE)).vibrate(300); } catch (Exception e) {} Toast.makeText(this, "ما شاء الله، أتممت " + target, Toast.LENGTH_SHORT).show(); }
        render();
    }

    void render() {
        body.removeAllViews();
        int c = cnt(sel);
        LinearLayout s = new LinearLayout(this); s.setOrientation(LinearLayout.VERTICAL); s.setGravity(Gravity.CENTER); s.setPadding(dp(16), dp(18), dp(16), dp(18)); s.setBackground(bg(DEEP, 24));
        s.addView(tv(ZK[sel], 22, TXT, true));
        s.addView(tv(String.valueOf(c), 64, ACC, true), lp(4));
        if (target > 0) { ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal); pb.setMax(target); pb.setProgress(Math.min(c, target)); s.addView(pb, lp(4)); s.addView(tv("الهدف " + target + (c >= target ? "  ✅ تم" : "   •   باقي " + (target - c)), 13, c >= target ? GRN : SUB, true), lp(4)); }
        body.addView(s);
        TextView tap = tv("اضغط للتسبيح", 22, Color.BLACK, true); tap.setGravity(Gravity.CENTER); tap.setPadding(dp(14), dp(46), dp(14), dp(46)); tap.setBackground(bg(ACC, 28)); tap.setOnClickListener(v -> tap()); body.addView(tap, lp(14));
        LinearLayout r = new LinearLayout(this);
        TextView rs = tv("↺ صفّر العدّاد", 14, TXT, true), tg = tv("🎯 الهدف", 14, TXT, true);
        for (TextView t : new TextView[]{rs, tg}) { t.setGravity(Gravity.CENTER); t.setPadding(dp(8), dp(12), dp(8), dp(12)); t.setBackground(bg(CARD, 14)); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.setMarginEnd(dp(6)); r.addView(t, p); }
        rs.setOnClickListener(v -> { sp.edit().putInt("c" + sel, 0).apply(); render(); });
        tg.setOnClickListener(v -> setTarget());
        body.addView(r, lp(10));
        body.addView(tv("اختار الذكر", 15, TXT, true), lp(16));
        for (int i = 0; i < ZK.length; i++) { final int k = i; TextView z = tv((i == sel ? "● " : "○ ") + ZK[i] + "   (" + cnt(i) + ")", 15, i == sel ? ACC : TXT, i == sel); z.setPadding(dp(14), dp(11), dp(14), dp(11)); z.setBackground(bg(CARD, 12)); z.setOnClickListener(v -> { sel = k; sp.edit().putInt("sel", k).apply(); render(); }); body.addView(z, lp(6)); }
        LinearLayout st = new LinearLayout(this); st.setOrientation(LinearLayout.VERTICAL); st.setPadding(dp(16), dp(14), dp(16), dp(14)); st.setBackground(bg(CARD, 16));
        st.addView(tv("النهارده: " + today() + "   •   الإجمالي: " + sp.getInt("total", 0), 15, AMB, true));
        body.addView(st, lp(14));
        body.addView(tv("كل ذكر له عدّاد منفصل يتحفظ. الاهتزاز عند الهدف قد لا يعمل على بعض الأجهزة.", 12, SUB, false), lp(12));
    }

    void setTarget() {
        final EditText e = new EditText(this); e.setHint("الهدف (مثال 33، 0 = بدون)"); e.setInputType(InputType.TYPE_CLASS_NUMBER); e.setSingleLine(true);
        LinearLayout f = new LinearLayout(this); f.setPadding(dp(20), dp(10), dp(20), 0); f.addView(e, new LinearLayout.LayoutParams(-1, -2));
        new AlertDialog.Builder(this).setTitle("هدف التسبيح").setView(f).setPositiveButton("حفظ", (x, w) -> { try { target = Math.max(0, Integer.parseInt(e.getText().toString().trim())); } catch (Exception ex) { return; } sp.edit().putInt("t", target).apply(); render(); }).setNegativeButton("إلغاء", null).show();
    }
}
