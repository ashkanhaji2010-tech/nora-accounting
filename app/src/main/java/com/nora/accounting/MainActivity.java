package com.nora.accounting;

import android.Manifest;
import android.app.AlarmManager;
import android.app.Dialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.BroadcastReceiver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;
import java.io.File;
import java.io.FileOutputStream;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends FragmentActivity {

    int NAVY = 0xFF132340, NAVY2 = 0xFF1E3A5F, TEAL = 0xFFC69C3A, TEAL2 = 0xFFE5C76B, SAVE = 0xFFB8860B;
    int BLUE = 0xFF2563EB, GREEN = 0xFF16A34A, RED = 0xFFDC2626;
    int BG = 0xFFF3F4F6, TEXT = 0xFF0F172A, MUTED = 0xFF64748B, LINE = 0xFFE2E8F0;
    int CARD_BG = 0xFFFFFFFF, FIELD_BG = 0xFFF8FAFC;
    final int WHITE = 0xFFFFFFFF, MATCH = ViewGroup.LayoutParams.MATCH_PARENT, WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    boolean isDarkMode = false, isAuthenticated = false;
    int currentTheme = 0;

    SQLiteDatabase db;
    SharedPreferences pf;
    FrameLayout content, frame;
    LinearLayout root, body, tbl;
    TextView totTv;
    LinearLayout[] navItem = new LinearLayout[5];
    IconView[] navIc = new IconView[5];
    TextView[] navLb = new TextView[5];
    ArrayList<String> stack = new ArrayList<String>();
    int tab = 0;
    DecimalFormat df = new DecimalFormat("#,###", new DecimalFormatSymbols(Locale.US));

    String invFilter = "all", payTab = "receive", prodTab = "prod", custFilter = "all", chqFilter = "0", invType = "sale";
    String[] fv = {"0", "0", "0"};
    ArrayList<String[]> items = new ArrayList<String[]>();
    ArrayList<String[]> tempCheques = new ArrayList<String[]>();
    Handler clockHandler = new Handler();
    Runnable clockRunnable;
    int currentStaffIdForTask = 0;
    String tasksFilterStaff = null;
    String pendingAttachUri = "";
    EditText pendingAttachTarget = null;
    int PICK_FILE_REQ = 8520;
    int BACKUP_FILE_REQ = 8521;
    int LOGO_FILE_REQ = 8522;
    int CONTACT_PICK_REQ = 8523;static class DB extends SQLiteOpenHelper {
    DB(Context c) { super(c, "nora_db_v40", null, 1); }
    @Override public void onCreate(SQLiteDatabase d) {
        d.execSQL("CREATE TABLE party(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT,phone TEXT,email TEXT,addr TEXT,debit0 REAL,credit0 REAL,title TEXT,kind INTEGER,due_date TEXT)");
        d.execSQL("CREATE TABLE warehouse(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT,shop_id INTEGER)");
        d.execSQL("CREATE TABLE unit(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT)");
        d.execSQL("INSERT INTO unit(name) VALUES('عدد'),('کیلوگرم'),('متر'),('بسته')");
        d.execSQL("CREATE TABLE product(id INTEGER PRIMARY KEY AUTOINCREMENT,code TEXT,name TEXT,kind INTEGER,unit TEXT,warehouse_id INTEGER,stock0 REAL,price REAL,buy_price REAL)");
        d.execSQL("CREATE TABLE bank(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT,no TEXT,card TEXT,sheba TEXT,owner TEXT,bal0 REAL,color TEXT,account_type TEXT,branch TEXT)");
        d.execSQL("CREATE TABLE inv(id INTEGER PRIMARY KEY AUTOINCREMENT,type TEXT,num INTEGER,date TEXT,party INTEGER,note TEXT,total REAL,pay_method TEXT,due_date TEXT,settled INTEGER DEFAULT 0,shop_id INTEGER DEFAULT 0)");
        d.execSQL("CREATE TABLE item(id INTEGER PRIMARY KEY AUTOINCREMENT,inv INTEGER,prod INTEGER,name TEXT,qty REAL,price REAL,descr TEXT)");
        d.execSQL("CREATE TABLE pay(id INTEGER PRIMARY KEY AUTOINCREMENT,type TEXT,date TEXT,party INTEGER,amount REAL,bank INTEGER,note TEXT,method TEXT,chq TEXT,due TEXT,status INTEGER,shop_id INTEGER DEFAULT 0)");
        d.execSQL("CREATE TABLE doc(id INTEGER PRIMARY KEY AUTOINCREMENT,kind TEXT,date TEXT,party INTEGER,descr TEXT,debit REAL,credit REAL,category TEXT)");
        d.execSQL("CREATE TABLE reminder(id INTEGER PRIMARY KEY AUTOINCREMENT,title TEXT,date TEXT,time TEXT,level INTEGER)");
        d.execSQL("CREATE TABLE staff(id INTEGER PRIMARY KEY AUTOINCREMENT,fname TEXT,lname TEXT,age INTEGER,role TEXT,field TEXT,phone TEXT,nid TEXT,address TEXT,salary REAL,due_date TEXT,active INTEGER DEFAULT 1)");
        d.execSQL("CREATE TABLE tasks(id INTEGER PRIMARY KEY AUTOINCREMENT,staff_id INTEGER,title TEXT,descr TEXT,status INTEGER,date TEXT,attach_uri TEXT)");
        d.execSQL("CREATE TABLE salary_pay(id INTEGER PRIMARY KEY AUTOINCREMENT,staff_id INTEGER,date TEXT,amount REAL,descr TEXT)");
        d.execSQL("CREATE TABLE cheques(id INTEGER PRIMARY KEY AUTOINCREMENT,pay_id INTEGER,chq_no TEXT,bank TEXT,branch TEXT,serial TEXT,sayad TEXT,amount REAL,due_date TEXT,status INTEGER,cleared_date TEXT,cleared_note TEXT)");
        d.execSQL("CREATE TABLE logs(id INTEGER PRIMARY KEY AUTOINCREMENT,ts TEXT,kind TEXT,descr TEXT,extra TEXT)");
        d.execSQL("CREATE TABLE shops(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT,logo TEXT)");
        d.execSQL("INSERT INTO shops(name) VALUES('فروشگاه اصلی')");
        d.execSQL("CREATE TABLE transfers(id INTEGER PRIMARY KEY AUTOINCREMENT,date TEXT,from_bank INTEGER,to_bank INTEGER,amount REAL,note TEXT)");
    }
    @Override public void onUpgrade(SQLiteDatabase d, int a, int b) { }
    }class IconView extends View {
    String name; int color;
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    IconView(Context c, String n, int col) { super(c); name = n; color = col; }
    void setColor(int c) { color = c; invalidate(); }
    void ln(Canvas c, float x1, float y1, float x2, float y2) { c.drawLine(x1, y1, x2, y2, p); }
    void dot(Canvas c, float x, float y, float r) { p.setStyle(Paint.Style.FILL); c.drawCircle(x, y, r, p); p.setStyle(Paint.Style.STROKE); }
    Path poly(float... v) { Path a = new Path(); a.moveTo(v[0], v[1]); for (int i = 2; i + 1 < v.length; i += 2) a.lineTo(v[i], v[i + 1]); return a; }
    @Override protected void onDraw(Canvas c) {
        float s = Math.min(getWidth(), getHeight()) / 24f;
        c.save(); c.scale(s, s);
        p.setColor(color); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(1.9f);
        p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND);
        String n = name;
        if (n.equals("home")) { c.drawPath(poly(3,11,12,3,21,11),p); c.drawPath(poly(5.5f,9.5f,5.5f,20,18.5f,20,18.5f,9.5f),p); c.drawPath(poly(10,20,10,14,14,14,14,20),p); }
        else if (n.equals("receipt") || n.equals("doc")) { Path a=poly(6,3,18,3,18,21,15,19,12,21,9,19,6,21); a.close(); c.drawPath(a,p); ln(c,9,8,15,8); ln(c,9,12,15,12); }
        else if (n.equals("swap")) { ln(c,4,8,19,8); c.drawPath(poly(15,4,19,8,15,12),p); ln(c,20,16,5,16); c.drawPath(poly(9,12,5,16,9,20),p); }
        else if (n.equals("box")) { Path a=poly(12,3,20,7.5f,20,16.5f,12,21,4,16.5f,4,7.5f); a.close(); c.drawPath(a,p); c.drawPath(poly(4,7.5f,12,12,20,7.5f),p); ln(c,12,12,12,21); }
        else if (n.equals("more")) { dot(c,5,12,2); dot(c,12,12,2); dot(c,19,12,2); }
        else if (n.equals("tag")) { Path a=poly(3,12,12,3,21,3,21,12,12,21); a.close(); c.drawPath(a,p); dot(c,16.5f,7.5f,1.6f); }
        else if (n.equals("cart")) { c.drawPath(poly(2.5f,4,5.5f,4,8,15,18,15,20.5f,7,6,7),p); dot(c,9.5f,19.5f,1.7f); dot(c,17,19.5f,1.7f); }
        else if (n.equals("users")) { c.drawCircle(9,8,3.3f,p); c.drawArc(new RectF(3,14,15,26),180,180,false,p); c.drawCircle(17.5f,9,2.5f,p); c.drawArc(new RectF(14.5f,14.5f,22,23),200,140,false,p); }
        else if (n.equals("undo")) { c.drawPath(poly(8,4.5f,4,9,8,13.5f),p); Path a=new Path(); a.moveTo(4,9); a.lineTo(14,9); a.quadTo(20,9,20,14.5f); a.quadTo(20,19.5f,14,19.5f); a.lineTo(9,19.5f); c.drawPath(a,p); }
        else if (n.equals("redo")) { c.drawPath(poly(16,4.5f,20,9,16,13.5f),p); Path a=new Path(); a.moveTo(20,9); a.lineTo(10,9); a.quadTo(4,9,4,14.5f); a.quadTo(4,19.5f,10,19.5f); a.lineTo(15,19.5f); c.drawPath(a,p); }
        else if (n.equals("chart")) { ln(c,6,20,6,14); ln(c,12,20,12,12); ln(c,18,20,18,10); c.drawPath(poly(3,9,8,6,12,8,20,3),p); c.drawPath(poly(16,3,20,3,20,7),p); }
        else if (n.equals("down")) { ln(c,12,3.5f,12,14.5f); c.drawPath(poly(7.5f,10.5f,12,15,16.5f,10.5f),p); c.drawPath(poly(4,15.5f,4,20,20,20,20,15.5f),p); }
        else if (n.equals("up")) { ln(c,12,15,12,4); c.drawPath(poly(7.5f,8.5f,12,4,16.5f,8.5f),p); c.drawPath(poly(4,15.5f,4,20,20,20,20,15.5f),p); }
        else if (n.equals("cheque")) { c.drawRoundRect(new RectF(3,5,18,19),2.5f,2.5f,p); ln(c,6,10,11,10); ln(c,6,14,10,14); Path a=poly(20.5f,4,22.5f,6,15,14,12,15,13,12); a.close(); c.drawPath(a,p); }
        else if (n.equals("folder")) { Path a=poly(3,6,10,6,12,8.5f,21,8.5f,21,19,3,19); a.close(); c.drawPath(a,p); }
        else if (n.equals("scale")) { ln(c,12,4,12,20); ln(c,7.5f,20.5f,16.5f,20.5f); ln(c,4,7.5f,20,7.5f); ln(c,4,7.5f,1.8f,14); ln(c,4,7.5f,6.2f,14); c.drawArc(new RectF(1.8f,11.8f,6.2f,16.2f),0,180,false,p); ln(c,20,7.5f,17.8f,14); ln(c,20,7.5f,22.2f,14); c.drawArc(new RectF(17.8f,11.8f,22.2f,16.2f),0,180,false,p); }
        else if (n.equals("bank")) { Path a=poly(3,9,12,3,21,9); a.close(); c.drawPath(a,p); ln(c,6,12,6,17); ln(c,10,12,10,17); ln(c,14,12,14,17); ln(c,18,12,18,17); ln(c,3,20,21,20); }
        else if (n.equals("gear")) { c.drawCircle(12,12,3,p); c.drawCircle(12,12,6.8f,p); for (int i=0;i<8;i++){ double an=i*Math.PI/4; float cs=(float)Math.cos(an), sn=(float)Math.sin(an); ln(c,12+cs*6.8f,12+sn*6.8f,12+cs*9.5f,12+sn*9.5f); } }
        else if (n.equals("bell")) { Path a=poly(5,18,7,16,7,11); a.quadTo(7,5.5f,12,5.5f); a.quadTo(17,5.5f,17,11); a.lineTo(17,16); a.lineTo(19,18); a.close(); c.drawPath(a,p); ln(c,12,3,12,5.5f); dot(c,12,20.8f,1.6f); }
        else if (n.equals("eye")) { c.drawPath(poly(2,12,6,7,12,6,18,7,22,12),p); c.drawPath(poly(2,12,6,17,12,18,18,17,22,12),p); c.drawCircle(12,12,3,p); }
        else if (n.equals("eye_off")) { c.drawPath(poly(2,12,6,7,12,6,18,7,22,12),p); c.drawPath(poly(2,12,6,17,12,18,18,17,22,12),p); c.drawCircle(12,12,3,p); ln(c,3,21,21,3); }        else if (n.equals("sun")) { c.drawCircle(12,12,5,p); for (int i=0;i<8;i++){ double an=i*Math.PI/4; float cs=(float)Math.cos(an), sn=(float)Math.sin(an); ln(c,12+cs*7.5f,12+sn*7.5f,12+cs*10,12+sn*10); } }
        else if (n.equals("moon")) { p.setStyle(Paint.Style.FILL); Path m=new Path(); m.moveTo(15.5f,3f); m.quadTo(10f,4.5f,9f,10.5f); m.quadTo(8.5f,16.5f,14.5f,20f); m.quadTo(19f,22f,22f,18.5f); m.quadTo(18.5f,18f,16.5f,15f); m.quadTo(14.5f,12f,15.5f,8.5f); m.quadTo(16.5f,5.5f,19.5f,4.5f); m.quadTo(17.5f,3f,15.5f,3f); m.close(); c.drawPath(m,p); p.setStyle(Paint.Style.STROKE); }
        else if (n.equals("lock")) { c.drawRoundRect(new RectF(5,11,19,21),3,3,p); ln(c,8,11,8,8); c.drawArc(new RectF(8,4,16,12),180,180,false,p); }
        else if (n.equals("print")) { c.drawPath(poly(6,9,6,3,18,3,18,9),p); c.drawRoundRect(new RectF(3,9,21,17),2,2,p); c.drawRect(7,15,17,21,p); }
        else if (n.equals("factory")) { Path a=poly(3,20,21,20,21,10,15,15,15,10,9,15,9,10,3,15); a.close(); c.drawPath(a,p); c.drawRect(6,4,18,8,p); }
        else if (n.equals("smile")) { c.drawCircle(12,12,9,p); dot(c,9,10,1.2f); dot(c,15,10,1.2f); c.drawArc(new RectF(7,8,17,18),20,140,false,p); }
        else if (n.equals("sad")) { c.drawCircle(12,12,9,p); dot(c,9,10,1.2f); dot(c,15,10,1.2f); c.drawArc(new RectF(7,14,17,24),200,140,false,p); }
        else if (n.equals("neutral")) { c.drawCircle(12,12,9,p); dot(c,9,10,1.2f); dot(c,15,10,1.2f); ln(c,8,16,16,16); }
        else if (n.equals("clock")) { c.drawCircle(12,12,9,p); ln(c,12,7,12,12); ln(c,12,12,16,14); }
        else if (n.equals("search")) { c.drawCircle(10,10,7,p); ln(c,15,15,21,21); }
        else if (n.equals("share")) { dot(c,18,5,2.5f); dot(c,6,12,2.5f); dot(c,18,19,2.5f); ln(c,8,11,16,6); ln(c,8,13,16,18); }
        else if (n.equals("copy")) { c.drawRect(8,8,20,20,p); c.drawRect(4,4,16,16,p); }
        else if (n.equals("chev_down")) { c.drawPath(poly(6,9,12,15,18,9),p); }
        else if (n.equals("phone")) { Path a=poly(4,3,7,3,9,8,7.5f,9.5f,12.5f,14.5f,14,13,19,15,19,18,17,20,14,20,4,10,4,7); a.close(); c.drawPath(a,p); }
        else if (n.equals("plus")) { ln(c,12,4,12,20); ln(c,4,12,20,12); }
        else if (n.equals("star")) { Path a=poly(12,3,14.6f,9.2f,21,9.9f,16.2f,14.2f,17.5f,20.5f,12,17.2f,6.5f,20.5f,7.8f,14.2f,3,9.9f,9.4f,9.2f); a.close(); c.drawPath(a,p); }
        else if (n.equals("calendar")) { c.drawRoundRect(new RectF(3,5,21,21),3,3,p); ln(c,3,10,21,10); ln(c,8,3,8,7); ln(c,16,3,16,7); }
        else if (n.equals("location")) { Path a=poly(12,2,19,12,14,21,12,18,10,21,5,12); a.close(); c.drawPath(a,p); c.drawCircle(12,11,2.5f,p); }
        else if (n.equals("pencil")) { Path a=poly(4,20,4,16,16,4,20,8,8,20); a.close(); c.drawPath(a,p); }
        else if (n.equals("wallet")) { c.drawRoundRect(new RectF(3,6,21,19),3,3,p); c.drawRoundRect(new RectF(14,11,21,15),2,2,p); dot(c,16.8f,13,0.9f); ln(c,6,6,15,3.5f); }
        else if (n.equals("contact")) { c.drawCircle(12,8,4,p); c.drawArc(new RectF(5,13,19,25),180,180,false,p); }
        else if (n.equals("shop")) { Path a=poly(3,9,5,4,19,4,21,9); a.close(); c.drawPath(a,p); c.drawRect(5,9,19,20,p); ln(c,9,14,15,14); ln(c,9,17,15,17); }
        else if (n.equals("switch_acc")) { ln(c,4,8,20,8); ln(c,4,16,20,16); c.drawPath(poly(16,5,20,8,16,11),p); c.drawPath(poly(8,13,4,16,8,19),p); }
        else if (n.equals("list")) { ln(c,7,6,21,6); ln(c,7,12,21,12); ln(c,7,18,21,18); dot(c,4,6,1.1f); dot(c,4,12,1.1f); dot(c,4,18,1.1f); }
        else if (n.equals("archive")) { c.drawRoundRect(new RectF(3,4,21,8),2,2,p); c.drawRect(5,8,19,20,p); ln(c,10,12,14,12); }
        else { c.drawCircle(12,12,8,p); }
        c.restore();
    }
}class BankLogoView extends View {
    String bankName; int haloColor;
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    BankLogoView(Context c, String name, int halo) { super(c); bankName = name == null ? "" : name; haloColor = halo; }
    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        float cx = w / 2f, cy = h / 2f, r = Math.min(w, h) / 2f;
        p.setStyle(Paint.Style.FILL);
        p.setColor(haloColor); c.drawCircle(cx, cy, r, p);
        p.setColor(0x33FFFFFF); c.drawCircle(cx, cy, r * 0.78f, p);
        String n = bankName;
        p.setStyle(Paint.Style.FILL);

        if (n.contains("ملی")) {
            p.setColor(0xFFFFD700); c.drawCircle(cx, cy, r * 0.55f, p);
            p.setColor(0xFFDC2626); c.drawCircle(cx, cy, r * 0.40f, p);
            p.setColor(0xFFFFFFFF);
            Path a = new Path();
            a.moveTo(cx, cy - r * 0.25f); a.lineTo(cx + r * 0.15f, cy + r * 0.25f); a.lineTo(cx - r * 0.15f, cy + r * 0.25f); a.close(); c.drawPath(a, p);
        } else if (n.contains("صادرات")) {
            p.setColor(0xFF1E3A8A);
            c.drawRoundRect(new RectF(cx - r * 0.42f, cy - r * 0.45f, cx - r * 0.15f, cy + r * 0.45f), 6, 6, p);
            c.drawRoundRect(new RectF(cx + r * 0.15f, cy - r * 0.45f, cx + r * 0.42f, cy + r * 0.45f), 6, 6, p);
            c.drawCircle(cx, cy, r * 0.17f, p);
        } else if (n.contains("شهر")) {
            p.setColor(0xFFDC2626);
            c.drawCircle(cx - r * 0.26f, cy - r * 0.32f, r * 0.11f, p);
            c.drawCircle(cx, cy - r * 0.42f, r * 0.11f, p);
            c.drawCircle(cx + r * 0.26f, cy - r * 0.32f, r * 0.11f, p);
            Path a = new Path();
            a.moveTo(cx + r * 0.32f, cy - r * 0.12f); a.quadTo(cx - r * 0.1f, cy, cx - r * 0.22f, cy + r * 0.24f);
            a.quadTo(cx + r * 0.1f, cy + r * 0.24f, cx + r * 0.32f, cy + r * 0.1f); a.close(); c.drawPath(a, p);
        } else if (n.contains("تجارت")) {
            p.setColor(0xFF1D4ED8); c.drawCircle(cx, cy, r * 0.42f, p);
            p.setColor(0xFF93C5FD); c.drawCircle(cx, cy, r * 0.2f, p);
            p.setColor(0xFFFFFFFF); p.setStrokeWidth(4f); p.setStyle(Paint.Style.STROKE);
            for (int i = 0; i < 8; i++) {
                double an = i * Math.PI / 4;
                c.drawLine(cx + (float) Math.cos(an) * r * 0.34f, cy + (float) Math.sin(an) * r * 0.34f,
                        cx + (float) Math.cos(an) * r * 0.58f, cy + (float) Math.sin(an) * r * 0.58f, p);
            }
            p.setStyle(Paint.Style.FILL);
        } else if (n.contains("پارسیان")) {
            p.setColor(0xFF111827);
            c.drawOval(new RectF(cx - r * 0.34f, cy - r * 0.42f, cx - r * 0.05f, cy + r * 0.08f), p);
            c.drawOval(new RectF(cx + r * 0.05f, cy - r * 0.42f, cx + r * 0.34f, cy + r * 0.08f), p);
            p.setColor(0xFFDC2626);
            c.drawOval(new RectF(cx - r * 0.24f, cy - r * 0.04f, cx - r * 0.02f, cy + r * 0.38f), p);
            c.drawOval(new RectF(cx + r * 0.02f, cy - r * 0.04f, cx + r * 0.24f, cy + r * 0.38f), p);
        } else if (n.contains("مسکن")) {
            p.setColor(0xFFEA580C);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(6f);
            c.drawRect(new RectF(cx - r * 0.4f, cy - r * 0.4f, cx + r * 0.4f, cy + r * 0.4f), p);
            p.setStyle(Paint.Style.FILL);
            Path a = new Path();
            a.moveTo(cx - r * 0.28f, cy + r * 0.1f); a.lineTo(cx, cy - r * 0.14f);
            a.lineTo(cx + r * 0.28f, cy + r * 0.1f); a.lineTo(cx + r * 0.28f, cy + r * 0.24f);
            a.lineTo(cx, cy); a.lineTo(cx - r * 0.28f, cy + r * 0.24f); a.close(); c.drawPath(a, p);
        } else if (n.contains("سامان")) {
            p.setColor(0xFF38BDF8);
            for (int i = 0; i < 6; i++) { c.save(); c.rotate(i * 60f, cx, cy); c.drawOval(new RectF(cx - r * 0.14f, cy - r * 0.5f, cx + r * 0.14f, cy - r * 0.1f), p); c.restore(); }
            p.setColor(0xFFFFFFFF); c.drawCircle(cx, cy, r * 0.14f, p);
        } else if (n.contains("ملت")) {
            p.setColor(0xFFDC2626);
            Path a = new Path();
            a.moveTo(cx, cy - r * 0.42f); a.lineTo(cx + r * 0.38f, cy - r * 0.1f);
            a.lineTo(cx + r * 0.24f, cy + r * 0.38f); a.lineTo(cx, cy + r * 0.18f);
            a.lineTo(cx - r * 0.24f, cy + r * 0.38f); a.lineTo(cx - r * 0.38f, cy - r * 0.1f); a.close(); c.drawPath(a, p);
            p.setColor(0xFFFBBF24); c.drawCircle(cx, cy, r * 0.14f, p);
        } else if (n.contains("کشاورزی")) {
            p.setColor(0xFF15803D);
            c.drawRoundRect(new RectF(cx - r * 0.34f, cy - r * 0.42f, cx + r * 0.34f, cy + r * 0.24f), 6, 6, p);
            p.setColor(0xFFFBBF24);
            c.drawRect(new RectF(cx - r * 0.07f, cy - r * 0.52f, cx + r * 0.07f, cy + r * 0.42f), p);
            c.drawRect(new RectF(cx - r * 0.34f, cy - r * 0.07f, cx + r * 0.34f, cy + r * 0.07f), p);
        } else if (n.contains("ایران زمین") || n.contains("ایران‌زمین")) {
            p.setColor(0xFF7C3AED);
            for (int i = 0; i < 3; i++) { c.save(); c.rotate(i * 60f, cx, cy); c.drawArc(new RectF(cx - r * 0.5f, cy - r * 0.5f, cx + r * 0.5f, cy + r * 0.5f), 0, 120, true, p); c.restore(); }
            p.setColor(0xFFFF1493); c.drawCircle(cx, cy, r * 0.18f, p);
        } else if (n.contains("اقتصاد")) {
            p.setColor(0xFF7C3AED);
            c.drawRoundRect(new RectF(cx - r * 0.18f, cy - r * 0.45f, cx + r * 0.18f, cy + r * 0.2f), 4, 4, p);
            c.drawCircle(cx + r * 0.45f, cy + r * 0.2f, r * 0.12f, p);
            c.drawCircle(cx - r * 0.35f, cy - r * 0.1f, r * 0.08f, p);
        } else if (n.contains("پاسارگاد")) {
            p.setColor(0xFFF59E0B);
            Path a = new Path();
            a.moveTo(cx - r * 0.3f, cy + r * 0.4f); a.lineTo(cx - r * 0.3f, cy - r * 0.4f);
            a.lineTo(cx + r * 0.3f, cy - r * 0.4f); a.lineTo(cx + r * 0.3f, cy + r * 0.4f); a.close(); c.drawPath(a, p);
            p.setColor(0xFFFFFFFF); c.drawCircle(cx, cy, r * 0.14f, p);
        } else if (n.contains("توسعه") && n.contains("تعاون")) {
            p.setColor(0xFF06B6D4);
            for (int i = 0; i < 6; i++) { c.save(); c.rotate(i * 60f, cx, cy); c.drawRoundRect(new RectF(cx - r * 0.12f, cy - r * 0.55f, cx + r * 0.12f, cy - r * 0.1f), 8, 8, p); c.restore(); }
            p.setColor(0xFF64748B); c.drawCircle(cx, cy, r * 0.18f, p);
        } else if (n.contains("دی")) {
            p.setColor(0xFF0891B2);
            c.drawArc(new RectF(cx - r * 0.45f, cy - r * 0.2f, cx + r * 0.05f, cy + r * 0.3f), 0, 360, false, p);
            c.drawArc(new RectF(cx - r * 0.05f, cy - r * 0.2f, cx + r * 0.45f, cy + r * 0.3f), 0, 360, false, p);
        } else if (n.contains("رفاه")) {
            p.setColor(0xFF1D4ED8);
            c.drawOval(new RectF(cx - r * 0.35f, cy - r * 0.45f, cx + r * 0.15f, cy), p);
            p.setColor(0xFFE11D74);
            c.drawOval(new RectF(cx - r * 0.15f, cy - r * 0.05f, cx + r * 0.3f, cy + r * 0.42f), p);
            p.setColor(0xFFFFFFFF); c.drawCircle(cx + r * 0.32f, cy + r * 0.35f, r * 0.08f, p);
        } else if (n.contains("سپه")) {
            p.setColor(0xFF64748B);
            c.drawCircle(cx, cy, r * 0.42f, p);
            p.setColor(0xFFEA580C);
            c.drawCircle(cx, cy, r * 0.5f, p);
            p.setColor(0xFF64748B);
            c.drawCircle(cx, cy, r * 0.44f, p);
            p.setColor(0xFFE5E7EB);
            c.drawCircle(cx, cy, r * 0.22f, p);
        } else if (n.contains("پست")) {
            p.setColor(0xFF16A34A);
            c.drawCircle(cx, cy, r * 0.5f, p);
            p.setColor(0xFFFFFFFF);
            for (int i = 0; i < 3; i++) {
                c.drawRoundRect(new RectF(cx - r * 0.35f + i * r * 0.18f, cy - r * 0.3f, cx - r * 0.2f + i * r * 0.18f, cy + r * 0.3f), 4, 4, p);
            }
        } else if (n.contains("بلو")) {
            p.setColor(0xFF3B82F6);
            c.drawRoundRect(new RectF(cx - r * 0.5f, cy - r * 0.35f, cx - r * 0.05f, cy + r * 0.35f), 12, 12, p);
            c.drawRect(new RectF(cx + r * 0.05f, cy - r * 0.35f, cx + r * 0.25f, cy + r * 0.35f), p);
            c.drawRoundRect(new RectF(cx + r * 0.3f, cy - r * 0.35f, cx + r * 0.55f, cy + r * 0.35f), 12, 12, p);
            p.setColor(0xFF000000); c.drawCircle(cx - r * 0.25f, cy - r * 0.55f, r * 0.07f, p);
        } else if (n.contains("سینا")) {
            p.setColor(0xFFF97316);
            c.drawCircle(cx, cy, r * 0.42f, p);
            p.setColor(0xFFFFFFFF);
            c.drawCircle(cx, cy, r * 0.22f, p);
            p.setColor(0xFFF97316);
            c.drawCircle(cx, cy, r * 0.1f, p);
        } else if (n.contains("سرمایه")) {
            p.setColor(0xFF16A34A);
            Path a = new Path();
            a.moveTo(cx, cy - r * 0.45f);
            a.lineTo(cx + r * 0.4f, cy);
            a.lineTo(cx, cy + r * 0.45f);
            a.lineTo(cx - r * 0.4f, cy);
            a.close();
            c.drawPath(a, p);
            p.setColor(0xFFFFFFFF);
            c.drawCircle(cx, cy, r * 0.14f, p);
        } else if (n.contains("رسالت")) {
            p.setColor(0xFF059669);
            c.drawRoundRect(new RectF(cx - r * 0.4f, cy - r * 0.4f, cx + r * 0.4f, cy + r * 0.4f), 12, 12, p);
            p.setColor(0xFFFFFFFF);
            c.drawRect(new RectF(cx - r * 0.2f, cy - r * 0.15f, cx + r * 0.2f, cy + r * 0.15f), p);
        } else if (n.contains("صنعت")) {
            p.setColor(0xFF0D9488);
            c.drawRect(new RectF(cx - r * 0.4f, cy - r * 0.4f, cx + r * 0.4f, cy + r * 0.4f), p);
            p.setColor(0xFFFBBF24);
            c.drawRect(new RectF(cx - r * 0.1f, cy - r * 0.45f, cx + r * 0.1f, cy + r * 0.45f), p);
        } else if (n.contains("کارآفرین")) {
            p.setColor(0xFF7C3AED);
            c.drawCircle(cx, cy, r * 0.45f, p);
            p.setColor(0xFFFFFFFF);
            c.drawCircle(cx, cy, r * 0.25f, p);
            p.setColor(0xFF7C3AED);
            c.drawCircle(cx, cy, r * 0.1f, p);
        } else if (n.contains("مهر")) {
            p.setColor(0xFFC2410C);
            c.drawCircle(cx, cy, r * 0.45f, p);
            p.setColor(0xFFFFFFFF);
            Path a = new Path();
            a.moveTo(cx - r * 0.2f, cy);
            a.lineTo(cx + r * 0.2f, cy);
            a.lineTo(cx, cy - r * 0.25f);
            a.close();
            c.drawPath(a, p);
        } else if (n.contains("گردشگری")) {
            p.setColor(0xFF0891B2);
            c.drawCircle(cx, cy, r * 0.45f, p);
            p.setColor(0xFFFFFFFF);
            c.drawCircle(cx, cy, r * 0.18f, p);
        } else if (n.contains("آینده")) {
            p.setColor(0xFF1E40AF);
            c.drawRoundRect(new RectF(cx - r * 0.35f, cy - r * 0.35f, cx + r * 0.35f, cy + r * 0.35f), 10, 10, p);
            p.setColor(0xFFFFFFFF);
            c.drawRect(new RectF(cx - r * 0.18f, cy - r * 0.18f, cx + r * 0.18f, cy + r * 0.18f), p);
        } else {
            p.setColor(0xFFFFFFFF);
            Path a = new Path();
            a.moveTo(cx - r * 0.42f, cy - r * 0.08f); a.lineTo(cx, cy - r * 0.42f); a.lineTo(cx + r * 0.42f, cy - r * 0.08f); a.close(); c.drawPath(a, p);
            c.drawRect(new RectF(cx - r * 0.3f, cy - r * 0.04f, cx + r * 0.3f, cy + r * 0.34f), p);
        }
    }
}

int getBankLogoRes(String name) {
    if (name == null) return 0;
    if (name.contains("پاسارگاد")) return R.drawable.b1;
    if (name.contains("دی")) return R.drawable.b2;
    if (name.contains("ملی")) return R.drawable.b3;
    if (name.contains("صادرات")) return R.drawable.b4;
    if (name.contains("سامان")) return R.drawable.b5;
    if (name.contains("شهر")) return R.drawable.b6;
    if (name.contains("تجارت")) return R.drawable.b7;
    if (name.contains("مسکن")) return R.drawable.b8;
    if (name.contains("ملت")) return R.drawable.b9;
    if (name.contains("پارسیان")) return R.drawable.b10;
    if (name.contains("آینده")) return R.drawable.b11;
    if (name.contains("گردشگری")) return R.drawable.b12;
    if (name.contains("ایران زمین")) return R.drawable.b13;
    if (name.contains("مهر")) return R.drawable.b14;
    if (name.contains("رفاه")) return R.drawable.b15;
    if (name.contains("رسالت")) return R.drawable.b16;
    if (name.contains("سرمایه")) return R.drawable.b17;
    if (name.contains("سپه")) return R.drawable.b18;
    if (name.contains("سینا")) return R.drawable.b19;
    if (name.contains("صنعت")) return R.drawable.b20;
    if (name.contains("پست")) return R.drawable.b21;
    if (name.contains("کارآفرین")) return R.drawable.b22;
    if (name.contains("اقتصاد")) return R.drawable.b23;
    if (name.contains("بلو")) return R.drawable.b24;
    if (name.contains("کشاورزی")) return R.drawable.b25;
    if (name.contains("توسعه")) return R.drawable.b26;
    return 0;
}

View makeBankLogoView(String bankName, int sizeDp, int haloColor) {
    FrameLayout wrap = new FrameLayout(this);
    GradientDrawable haloBg = new GradientDrawable();
    haloBg.setShape(GradientDrawable.OVAL);
    haloBg.setColor(lighten(haloColor, 0.78f));
    wrap.setBackground(haloBg);
    int res = getBankLogoRes(bankName);
    if (res != 0) {
        ImageView iv = new ImageView(this);
        iv.setImageResource(res);
        iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int pad = dp((int) (sizeDp * 0.12f));
        iv.setPadding(pad, pad, pad, pad);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(sizeDp), dp(sizeDp));
        lp.gravity = Gravity.CENTER;
        wrap.addView(iv, lp);
    } else {
        BankLogoView lv = new BankLogoView(this, bankName, haloColor);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp((int) (sizeDp * 0.8f)), dp((int) (sizeDp * 0.8f)));
        lp.gravity = Gravity.CENTER;
        wrap.addView(lv, lp);
    }
    wrap.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
    return wrap;
}String detectBankName(String input) {
    if (input == null) return "";
    String s = input.trim();
    if (s.length() == 0) return "";
    String[] known = {
            "بانک ملی","بانک صادرات","بانک شهر","بانک تجارت","بانک پارسیان",
            "بانک مسکن","بانک سامان","بانک ملت","بانک کشاورزی","بانک ایران زمین",
            "بانک اقتصاد نوین","بانک پاسارگاد","بانک توسعه تعاون","بانک دی",
            "بانک رفاه کارگران","بانک سپه","پست بانک ایران","بلوبانک",
            "بانک سینا","بانک سرمایه","بانک قرض الحسنه رسالت","بانک صنعت و معدن",
            "بانک کارآفرین","بانک قرض الحسنه مهر ایران","بانک گردشگری","بانک آینده"
    };
    String[] keys = {
            "ملی","صادرات","شهر","تجارت","پارسیان",
            "مسکن","سامان","ملت","کشاورزی","ایران زمین",
            "اقتصاد","پاسارگاد","توسعه","دی",
            "رفاه","سپه","پست","بلو",
            "سینا","سرمایه","رسالت","صنعت",
            "کارآفرین","مهر","گردشگری","آینده"
    };
    for (int i = 0; i < keys.length; i++) {
        if (s.contains(keys[i])) return known[i];
    }
    return input.trim();
}

int bankHaloColor(String name) {
    if (name == null) name = "";
    if (name.contains("ملی")) return 0xFF1E3A8A;
    if (name.contains("صادرات")) return 0xFF1D4ED8;
    if (name.contains("شهر")) return 0xFFEF4444;
    if (name.contains("تجارت")) return 0xFF2563EB;
    if (name.contains("پارسیان")) return 0xFFB91C1C;
    if (name.contains("مسکن")) return 0xFFF97316;
    if (name.contains("سامان")) return 0xFF0284C7;
    if (name.contains("ملت")) return 0xFFDC2626;
    if (name.contains("کشاورزی")) return 0xFF16A34A;
    if (name.contains("ایران زمین")) return 0xFF7C3AED;
    if (name.contains("اقتصاد")) return 0xFF7C3AED;
    if (name.contains("پاسارگاد")) return 0xFFD97706;
    if (name.contains("توسعه")) return 0xFF06B6D4;
    if (name.contains("دی")) return 0xFF0891B2;
    if (name.contains("رفاه")) return 0xFF1D4ED8;
    if (name.contains("سپه")) return 0xFFEA580C;
    if (name.contains("پست")) return 0xFF16A34A;
    if (name.contains("بلو")) return 0xFF3B82F6;
    if (name.contains("سینا")) return 0xFFF97316;
    if (name.contains("سرمایه")) return 0xFF16A34A;
    if (name.contains("رسالت")) return 0xFF059669;
    if (name.contains("صنعت")) return 0xFF0D9488;
    if (name.contains("کارآفرین")) return 0xFF7C3AED;
    if (name.contains("مهر")) return 0xFFC2410C;
    if (name.contains("گردشگری")) return 0xFF0891B2;
    if (name.contains("آینده")) return 0xFF1E40AF;
    return 0xFF16A34A;
}

String bankDisplayName(String name) {
    if (name == null) return "";
    if (name.contains("ایران زمین")) return "بانک ایران زمین";
    if (name.contains("اقتصاد")) return "بانک اقتصاد نوین";
    if (name.contains("توسعه")) return "بانک توسعه تعاون";
    if (name.contains("رفاه")) return "بانک رفاه کارگران";
    if (name.contains("پست")) return "پست بانک ایران";
    if (name.contains("بلو")) return "بلوبانک";
    if (name.contains("سینا")) return "بانک سینا";
    if (name.contains("سرمایه")) return "بانک سرمایه";
    if (name.contains("رسالت")) return "بانک قرض الحسنه رسالت";
    if (name.contains("صنعت")) return "بانک صنعت و معدن";
    if (name.contains("کارآفرین")) return "بانک کارآفرین";
    if (name.contains("مهر")) return "بانک قرض الحسنه مهر ایران";
    if (name.contains("گردشگری")) return "بانک گردشگری";
    if (name.contains("آینده")) return "بانک آینده";
    return name;
}

Typeface bankFont(String name) {
    if (name == null) name = "";
    if (name.contains("ایران زمین") || name.contains("اقتصاد")) return Typeface.create("serif", Typeface.BOLD);
    if (name.contains("پارسیان") || name.contains("ملی")) return Typeface.create("serif", Typeface.ITALIC);
    if (name.contains("بلو")) return Typeface.create("sans-serif-condensed", Typeface.BOLD);
    if (name.contains("پست")) return Typeface.create("cursive", Typeface.BOLD);
    return Typeface.DEFAULT_BOLD;
}class ToggleSwitch extends View {
    boolean checked; Runnable onChange;
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    ToggleSwitch(Context c, boolean init) { super(c); checked = init; }
    void setOnChange(Runnable r) { onChange = r; }
    @Override protected void onMeasure(int wSpec, int hSpec) { setMeasuredDimension(dp(48), dp(26)); }
    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), r = h / 2f;
        p.setStyle(Paint.Style.FILL);
        p.setColor(checked ? TEAL : (isDarkMode ? 0xFF475569 : 0xFFCBD5E1));
        c.drawRoundRect(new RectF(0, 0, w, h), r, r, p);
        float cx = checked ? (w - r) : r;
        p.setColor(0xFFFFFFFF);
        c.drawCircle(cx, r, r - dp(2), p);
    }
    @Override public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_UP) { checked = !checked; invalidate(); if (onChange != null) onChange.run(); return true; }
        return true;
    }
}

class BarChartView extends View {
    double[] values = new double[0]; String[] labels = new String[0];
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    BarChartView(Context c) { super(c); }
    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        if (values == null || values.length == 0) return;
        float w = getWidth(), h = getHeight();
        float padL = dp(12), padR = dp(12), padT = dp(14), padB = dp(28);
        float chartW = w - padL - padR, chartH = h - padT - padB;
        double max = 0; for (double v : values) if (v > max) max = v;
        if (max == 0) max = 1;
        p.setColor(LINE); p.setStrokeWidth(1f); p.setStyle(Paint.Style.STROKE);
        for (int i = 0; i <= 4; i++) { float y = padT + chartH * i / 4f; c.drawLine(padL, y, w - padR, y, p); }
        int n = values.length; float slot = chartW / n, barW = slot * 0.45f;
        int[] cols = {GREEN, RED, 0xFFF59E0B, TEAL};
        p.setTextSize(dp(10)); p.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < n; i++) {
            float cx = padL + slot * i + slot / 2f;
            float valH = (float) (values[i] / max) * chartH;
            float left = cx - barW / 2f, right = cx + barW / 2f;
            float top = padT + chartH - valH, bottom = padT + chartH;
            p.setStyle(Paint.Style.FILL); p.setColor(cols[i % cols.length]);
            c.drawRoundRect(new RectF(left, top, right, bottom), 8, 8, p);
            p.setColor(MUTED);
            if (labels.length > i) c.drawText(labels[i], cx, h - dp(8), p);
        }
    }
}

// ---------- طرح کارت بانکی ----------
String bankCardCode(String name) {
    if (name == null) return "";
    if (name.contains("پاسارگاد")) return "pasargad";
    if (name.contains("دی")) return "day";
    if (name.contains("ملی")) return "melli";
    if (name.contains("صادرات")) return "saderat";
    if (name.contains("سامان")) return "saman";
    if (name.contains("شهر")) return "shahr";
    if (name.contains("تجارت")) return "tejarat";
    if (name.contains("مسکن")) return "maskan";
    if (name.contains("ملت")) return "mellat";
    if (name.contains("پارسیان")) return "parsian";
    if (name.contains("آینده")) return "ayandeh";
    if (name.contains("گردشگری")) return "gardeshgari";
    if (name.contains("ایران زمین")) return "iranzamin";
    if (name.contains("مهر")) return "mehr";
    if (name.contains("رفاه")) return "refah";
    if (name.contains("رسالت")) return "resalat";
    if (name.contains("سرمایه")) return "sarmayeh";
    if (name.contains("سپه")) return "sepeh";
    if (name.contains("سینا")) return "sina";
    if (name.contains("صنعت")) return "sanat";
    if (name.contains("پست")) return "post";
    if (name.contains("کارآفرین")) return "karafarin";
    if (name.contains("اقتصاد")) return "eghtesad";
    if (name.contains("بلو")) return "blu";
    if (name.contains("کشاورزی")) return "keshavarzi";
    if (name.contains("توسعه")) return "tosee";
    return "";
}

// اگر تصویری با نام cardbg_<code> در res/drawable بگذارید، همان روی کارت استفاده می‌شود
int getBankCardBgRes(String name) {
    String code = bankCardCode(name);
    if (code.length() == 0) return 0;
    try {
        return getResources().getIdentifier("cardbg_" + code, "drawable", getPackageName());
    } catch (Exception e) { return 0; }
}

LinearLayout cardField(String label, String value, int vsp) {
    LinearLayout f = new LinearLayout(this);
    f.setOrientation(LinearLayout.VERTICAL);
    f.addView(tv(label, 10, 0xB3FFFFFF, false));
    TextView v = tv(value, vsp, 0xFFFFFFFF, true);
    v.setSingleLine(true);
    v.setEllipsize(android.text.TextUtils.TruncateAt.END);
    v.setPadding(0, dp(2), 0, 0);
    f.addView(v);
    return f;
}

class ChipView extends View {
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    ChipView(Context c) { super(c); }
    @Override protected void onDraw(Canvas cv) {
        float w = getWidth(), h = getHeight();
        p.setStyle(Paint.Style.FILL);
        p.setShader(new android.graphics.LinearGradient(0, 0, w, h, new int[]{0xFFF7E9B4, 0xFFC9A227}, null, android.graphics.Shader.TileMode.CLAMP));
        cv.drawRoundRect(new RectF(dp(1), dp(1), w - dp(1), h - dp(1)), dp(7), dp(7), p);
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(dp(1));
        p.setColor(0x66000000);
        cv.drawLine(w * 0.32f, dp(3), w * 0.32f, h - dp(3), p);
        cv.drawLine(w * 0.68f, dp(3), w * 0.68f, h - dp(3), p);
        cv.drawLine(dp(3), h * 0.5f, w - dp(3), h * 0.5f, p);
        cv.drawRoundRect(new RectF(w * 0.30f, h * 0.30f, w * 0.70f, h * 0.70f), dp(4), dp(4), p);
    }
}

class CardArtView extends View {
    String bank;
    int c1, c2, kind;
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    CardArtView(Context ctx, String bankName, int base, int light) {
        super(ctx);
        bank = bankName == null ? "" : bankName;
        c1 = base; c2 = light;
        if (bank.contains("ملی")) kind = 0;
        else if (bank.contains("ملت") || bank.contains("سامان")) kind = 1;
        else if (bank.contains("صادرات") || bank.contains("پارسارگاد")) kind = 2;
        else if (bank.contains("تجارت") || bank.contains("پاسارگاد")) kind = 3;
        else kind = Math.abs(bank.hashCode()) % 4;
    }
    @Override protected void onDraw(Canvas cv) {
        float w = getWidth(), h = getHeight();
        p.setStyle(Paint.Style.FILL);
        p.setShader(new android.graphics.LinearGradient(0, 0, w, h,
                new int[]{c2, c1}, new float[]{0f, 1f}, android.graphics.Shader.TileMode.CLAMP));
        cv.drawRect(0, 0, w, h, p);
        p.setShader(null);
        if (kind == 0) drawMountains(cv, w, h);
        else if (kind == 1) drawWaves(cv, w, h);
        else if (kind == 2) drawRings(cv, w, h);
        else drawBands(cv, w, h);

        // قوس طلایی پایین کارت
        Path g = new Path();
        g.moveTo(0, h);
        g.lineTo(0, h - h * 0.20f);
        g.quadTo(w * 0.30f, h - h * 0.02f, w * 0.64f, h - h * 0.10f);
        g.quadTo(w * 0.86f, h - h * 0.15f, w, h - h * 0.04f);
        g.lineTo(w, h);
        g.close();
        p.setStyle(Paint.Style.FILL);
        p.setColor(0x40FFD98A);
        cv.drawPath(g, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(dp(1));
        p.setColor(0x66FFE7B0);
        cv.drawPath(g, p);
    }
    void drawMountains(Canvas cv, float w, float h) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(0x26FFFFFF);
        cv.drawCircle(w * 0.20f, h * 0.30f, h * 0.15f, p);

        Path m2 = new Path();
        m2.moveTo(w * 0.40f, h * 0.90f); m2.lineTo(w * 0.72f, h * 0.46f); m2.lineTo(w * 1.04f, h * 0.90f); m2.close();
        p.setColor(0x33FFFFFF);
        cv.drawPath(m2, p);

        Path m1 = new Path();
        m1.moveTo(w * 0.12f, h * 0.90f); m1.lineTo(w * 0.48f, h * 0.32f); m1.lineTo(w * 0.84f, h * 0.90f); m1.close();
        p.setColor(0x55FFFFFF);
        cv.drawPath(m1, p);

        Path s = new Path();
        s.moveTo(w * 0.48f, h * 0.32f);
        s.lineTo(w * 0.555f, h * 0.455f);
        s.lineTo(w * 0.48f, h * 0.415f);
        s.lineTo(w * 0.42f, h * 0.47f);
        s.close();
        p.setColor(0xAAFFFFFF);
        cv.drawPath(s, p);
    }
    void drawWaves(Canvas cv, float w, float h) {
        p.setStyle(Paint.Style.FILL);
        for (int i = 3; i >= 0; i--) {
            float y = h * (0.42f + 0.13f * i);
            Path a = new Path();
            a.moveTo(0, y);
            a.quadTo(w * 0.26f, y - h * 0.10f, w * 0.52f, y);
            a.quadTo(w * 0.78f, y + h * 0.10f, w, y - h * 0.05f);
            a.lineTo(w, h);
            a.lineTo(0, h);
            a.close();
            p.setColor(i % 2 == 0 ? 0x22FFFFFF : 0x14000000);
            cv.drawPath(a, p);
        }
    }
    void drawRings(Canvas cv, float w, float h) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(dp(2));
        for (int i = 0; i < 6; i++) {
            p.setColor(0x1FFFFFFF);
            cv.drawCircle(w * 0.82f, h * 0.22f, h * (0.18f + i * 0.14f), p);
        }
    }
    void drawBands(Canvas cv, float w, float h) {
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 5; i++) {
            Path a = new Path();
            float x = w * (0.45f + i * 0.16f);
            a.moveTo(x, h);
            a.lineTo(x + w * 0.14f, 0);
            a.lineTo(x + w * 0.24f, 0);
            a.lineTo(x + w * 0.10f, h);
            a.close();
            p.setColor(i % 2 == 0 ? 0x1FFFFFFF : 0x0FFFFFFF);
            cv.drawPath(a, p);
        }
    }
}

void applyTheme(int theme, boolean dark) {
    currentTheme = theme; isDarkMode = dark;
    GREEN = 0xFF16A34A; RED = 0xFFDC2626; BLUE = 0xFF2563EB;
    int[][] themes = {
            {0xFF132340, 0xFF1E3A5F, 0xFFC69C3A, 0xFFE5C76B, 0xFFB8860B},
            {0xFF0B3B2D, 0xFF145A44, 0xFF17B978, 0xFF34D399, 0xFF059669},
            {0xFF0D3B5C, 0xFF155E75, 0xFF1ECBE1, 0xFF67E8F9, 0xFF0891B2},
            {0xFF4A6182, 0xFF5B7394, 0xFFB2D4FF, 0xFFDBEAFE, 0xFF3B82F6},
            {0xFF2D1454, 0xFF3B1C6B, 0xFFA855F7, 0xFFC084FC, 0xFF9333EA},
            {0xFF262B30, 0xFF343B42, 0xFF9CA3AF, 0xFFD1D5DB, 0xFF6B7280},
            {0xFF4A2E1B, 0xFF6B4226, 0xFFC47B46, 0xFFE0A370, 0xFFB45309},
            {0xFF64748B, 0xFF94A3B8, 0xFF3B82F6, 0xFF60A5FA, 0xFF2563EB},
            {0xFF7C2D12, 0xFF9A3412, 0xFFFB923C, 0xFFFDBA74, 0xFFEA580C},
            {0xFF0F766E, 0xFF115E59, 0xFF2DD4BF, 0xFF5EEAD4, 0xFF14B8A6},
            {0xFF4C1D95, 0xFF5B21B6, 0xFF8B5CF6, 0xFFA78BFA, 0xFF7C3AED},
            {0xFF1E1B4B, 0xFF312E81, 0xFF6366F1, 0xFF818CF8, 0xFF4F46E5}
    };
    int[] t = themes[theme % themes.length];
    NAVY = t[0]; NAVY2 = t[1]; TEAL = t[2]; TEAL2 = t[3]; SAVE = t[4];
    if (dark) {
        BG = 0xFF0B1220; TEXT = 0xFFF8FAFC; MUTED = 0xFF94A3B8; LINE = 0xFF2E3A4F; CARD_BG = 0xFF1A2436; FIELD_BG = 0xFF223047;
    } else {
        BG = 0xFFF3F4F6; TEXT = 0xFF0F172A; MUTED = 0xFF64748B; LINE = 0xFFE2E8F0; CARD_BG = 0xFFFFFFFF; FIELD_BG = 0xFFF8FAFC;
    }
}

int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }
GradientDrawable rd(int color, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(color); g.setCornerRadius(dp(r)); return g; }
GradientDrawable rd(int color, int r, int stroke) { GradientDrawable g = rd(color, r); g.setStroke(dp(1), stroke); return g; }
int lighten(int c, float f) { return Color.rgb((int)(Color.red(c)+(255-Color.red(c))*f), (int)(Color.green(c)+(255-Color.green(c))*f), (int)(Color.blue(c)+(255-Color.blue(c))*f)); }
String toHex(int c) { return String.format("#%06X", 0xFFFFFF & c); }

View iconBox(String name, int color, int box, int ic, int radius) {
    FrameLayout f = new FrameLayout(this);
    GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{lighten(color, 0.38f), color});
    g.setCornerRadius(dp(radius)); f.setBackground(g); f.setElevation(dp(2));
    FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(ic), dp(ic)); lp.gravity = Gravity.CENTER;
    f.addView(new IconView(this, name, WHITE), lp);
    f.setLayoutParams(new LinearLayout.LayoutParams(dp(box), dp(box)));
    return f;
}

void animateIn(View v) {
    v.setAlpha(0f);
    v.setTranslationY(dp(16));
    v.animate().alpha(1f).translationY(0f).setDuration(220).start();
}@Override protected void onCreate(Bundle s) {
    super.onCreate(s);
    pf = getSharedPreferences("nora", MODE_PRIVATE);
    currentTheme = pf.getInt("theme", 0);
    isDarkMode = pf.getBoolean("dark_mode", false);
    applyTheme(currentTheme, isDarkMode);

    db = new DB(this).getWritableDatabase();
    getWindow().setStatusBarColor(NAVY);
    getWindow().setNavigationBarColor(NAVY);
    getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

    boolean hasCompany = pf.getString("company", "").length() > 0;
if (!hasCompany) {
    pf.edit().putString("company", "فروشگاه من").putBoolean("tour_done", true).apply();
    isAuthenticated = true;
    try { initMain(); } catch (Exception e) { toast("خطا: " + e.toString()); }
} else if (!isAuthenticated && pf.getString("pin", "").length() > 0) {
    showLockScreen();
} else {
    try { initMain(); } catch (Exception e) { toast("خطا: " + e.toString()); }
  }
}

@Override protected void onPause() {
    super.onPause();
    if (pf != null && pf.getString("pin", "").length() > 0) pf.edit().putLong("last_bg", System.currentTimeMillis()).apply();
    if (clockRunnable != null) clockHandler.removeCallbacks(clockRunnable);
}

@Override protected void onResume() {
    super.onResume();
    if (isAuthenticated && pf.getString("pin", "").length() > 0) {
        int timeout = pf.getInt("lock_timeout", 5);
        long last = pf.getLong("last_bg", 0);
        if (timeout > 0 && last > 0) {
            long diff = System.currentTimeMillis() - last;
            if (diff > (long) timeout * 60L * 1000L) { isAuthenticated = false; showLockScreen(); }
        }
    }
    checkAutoBackupAndNotifications();
}

void initMain() {
    LinearLayout main = col();
    main.setBackgroundColor(BG);
    main.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    content = new FrameLayout(this);
    main.addView(content, new LinearLayout.LayoutParams(MATCH, 0, 1f));

    final String[] ic = {"home", "box", "chart", "switch_acc"};
    final String[] lb = {"خانه", "کالاها", "گزارش‌ها", "صندوق"};
    final String[] keys = {"home", "prod", "pl", "bank", "more"};
    FrameLayout bottomWrap = new FrameLayout(this);
    bottomWrap.setPadding(dp(12), dp(6), dp(12), dp(10));

    LinearLayout nv = new LinearLayout(this);
    nv.setOrientation(LinearLayout.HORIZONTAL);
    GradientDrawable nvg = glassNavBg();
    nv.setBackground(nvg);
    nv.setPadding(dp(6), dp(8), dp(6), dp(8));
    nv.setElevation(dp(10));

    navItem = new LinearLayout[5];
    navIc = new IconView[5];
    navLb = new TextView[5];

    for (int i = 0; i < 4; i++) {
        final String key = keys[i];
        LinearLayout it = col();
        it.setGravity(Gravity.CENTER);
        it.setPadding(0, dp(7), 0, dp(7));
        navIc[i] = new IconView(this, ic[i], MUTED);
        navLb[i] = ctr(tv(lb[i], 10, MUTED, true));
        navLb[i].setSingleLine(true);
        it.addView(navIc[i], new LinearLayout.LayoutParams(dp(24), dp(24)));
        it.addView(navLb[i]);
        click(it, new Runnable() { public void run() { show(key); } });
        navItem[i] = it;
        nv.addView(it, new LinearLayout.LayoutParams(0, WRAP, 1f));
    }

    LinearLayout midSpace = col();
    midSpace.setGravity(Gravity.CENTER);
    TextView fab = ctr(tv("+", 30, 0xFFFFFFFF, true));
    GradientDrawable fbg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{lighten(TEAL, 30f / 100f), TEAL});
    fbg.setShape(GradientDrawable.OVAL);
    fbg.setStroke(dp(3), TEAL2);
    fab.setBackground(fbg);
    fab.setElevation(dp(8));
    click(fab, new Runnable() {
        public void run() { showQuickAddMenu(); }
    });
    FrameLayout.LayoutParams fabLp = new FrameLayout.LayoutParams(dp(58), dp(58));
    fabLp.gravity = Gravity.CENTER;
    bottomWrap.addView(fab, fabLp);
    midSpace.setLayoutParams(new LinearLayout.LayoutParams(dp(64), WRAP));
    nv.addView(midSpace);

    for (int i = 4; i < 5; i++) {
        final String key = keys[i];
        LinearLayout it = col();
        it.setGravity(Gravity.CENTER);
        it.setPadding(0, dp(7), 0, dp(7));
        navIc[i] = new IconView(this, "list", MUTED);
        navLb[i] = ctr(tv("بیشتر", 10, MUTED, true));
        navLb[i].setSingleLine(true);
        it.addView(navIc[i], new LinearLayout.LayoutParams(dp(24), dp(24)));
        it.addView(navLb[i]);
        click(it, new Runnable() { public void run() { show("more"); } });
        navItem[i] = it;
        nv.addView(it, new LinearLayout.LayoutParams(0, WRAP, 1f));
    }

    bottomWrap.addView(nv, new FrameLayout.LayoutParams(MATCH, WRAP));
    main.addView(bottomWrap, new LinearLayout.LayoutParams(MATCH, WRAP));

    setContentView(main);
    show("home");
}

void showQuickAddMenu() {
    LinearLayout mb = col();
    final Dialog md = sheet("ثبت سریع", mb);
    mb.addView(btn("فاکتور فروش", SAVE, new Runnable() { public void run() { md.dismiss(); newInvoice("sale"); } }), mp(8));
    mb.addView(btn("فاکتور خرید", SAVE, new Runnable() { public void run() { md.dismiss(); newInvoice("purchase"); } }), mp(8));
    mb.addView(btn("دریافت", GREEN, new Runnable() { public void run() { md.dismiss(); payTab = "receive"; show("pay"); newPay("receive"); } }), mp(8));
    mb.addView(btn("پرداخت", RED, new Runnable() { public void run() { md.dismiss(); payTab = "pay"; show("pay"); newPay("pay"); } }), mp(8));
    mb.addView(btn("مشتری جدید", BLUE, new Runnable() { public void run() { md.dismiss(); newParty(); } }), mp(8));
    mb.addView(btn("کالای جدید", TEAL, new Runnable() { public void run() { md.dismiss(); newProduct(); } }), mp(8));
    mb.addView(btn("شارژ / انتقال حساب", NAVY2, new Runnable() { public void run() { md.dismiss(); transferDialog(); } }), mp(8));
}void showRegisterScreen() {
    ScrollView sv = new ScrollView(this);
    LinearLayout root = col();
    root.setBackgroundColor(0xFF0B1220);
    root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    root.setGravity(Gravity.CENTER_HORIZONTAL);
    root.setPadding(dp(24), dp(60), dp(24), dp(40));

    FrameLayout logoWrap = new FrameLayout(this);
    GradientDrawable lg = new GradientDrawable();
    lg.setShape(GradientDrawable.OVAL);
    lg.setColor(0xFF1E3A5F);
    logoWrap.setBackground(lg);
    FrameLayout.LayoutParams llp = new FrameLayout.LayoutParams(dp(96), dp(96));
    llp.gravity = Gravity.CENTER;
    logoWrap.addView(new IconView(this, "factory", TEAL2), llp);
    root.addView(logoWrap, new LinearLayout.LayoutParams(dp(96), dp(96)));

    TextView title = ctr(tv("حسابداری نورا", 24, 0xFFFFFFFF, true));
    title.setPadding(0, dp(20), 0, 0);
    root.addView(title);

    TextView sub = ctr(tv("به حسابداری نورا خوش آمدید", 14, 0xFFCBD5E1, false));
    sub.setPadding(0, dp(8), 0, dp(24));
    root.addView(sub);

    final EditText etName = field("نام مجموعه (اجباری)", false, "");
    final EditText etPhone = field("شماره تماس (اختیاری)", true, "");
    etPhone.setFilters(new InputFilter[]{new InputFilter.LengthFilter(11)});
    etPhone.setTag("ignore_grouping");

    root.addView(labeled("نام مجموعه", etName), mp(12));
    root.addView(labeled("شماره تماس", etPhone), mp(12));

    root.addView(btn("ثبت و ورود", SAVE, new Runnable() {
        public void run() {
            String name = val(etName);
            if (name.length() == 0) {
                toast("نام مجموعه را وارد کنید");
                return;
            }
            pf.edit()
                    .putString("company", name)
                    .putString("register_phone", val(etPhone))
                    .putBoolean("tour_done", true)
                    .apply();
            isAuthenticated = true;
            toast("به حسابداری نورا خوش آمدید");
            initMain();
        }    
    }), mp(24));

    sv.addView(root);
    setContentView(sv);
}

void showLockScreen() {
    ScrollView sv = new ScrollView(this);
    LinearLayout lockBox = col();
    lockBox.setBackgroundColor(0xFF0B1220);
    lockBox.setGravity(Gravity.CENTER_HORIZONTAL);
    lockBox.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    lockBox.setPadding(dp(20), dp(50), dp(20), dp(40));

    IconView lockIc = new IconView(this, "lock", 0xFFFFFFFF);
    lockBox.addView(lockIc, new LinearLayout.LayoutParams(dp(60), dp(60)));

    final TextView tvPin = ctr(tv("رمز عبور را وارد کنید", 16, 0xFFFFFFFF, true));
    tvPin.setGravity(Gravity.CENTER);
    lockBox.addView(tvPin, mp(18));

    final String pinCode = pf.getString("pin", "");
    final int pinLen = Math.max(4, pinCode.length());
    final LinearLayout dotsRow = row();
    dotsRow.setGravity(Gravity.CENTER);
    dotsRow.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
    final TextView[] dots = new TextView[pinLen];
    for (int i = 0; i < pinLen; i++) {
        dots[i] = new TextView(this);
        GradientDrawable dg = new GradientDrawable(); dg.setShape(GradientDrawable.OVAL);
        dg.setColor(Color.TRANSPARENT); dg.setStroke(dp(2), 0xFF3B82F6);
        dots[i].setBackground(dg);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(15), dp(15)); dlp.setMargins(dp(9), 0, dp(9), 0);
        dotsRow.addView(dots[i], dlp);
    }
    lockBox.addView(dotsRow, mp(18));

    final StringBuilder pinInput = new StringBuilder();
    final LinearLayout grid = col();
    final String[] keys = {"1","2","3","4","5","6","7","8","9","","0","حذف"};

    final Runnable refreshDots = new Runnable() {
        public void run() {
            for (int d = 0; d < dots.length; d++) {
                GradientDrawable dg = new GradientDrawable(); dg.setShape(GradientDrawable.OVAL);
                if (d < pinInput.length()) dg.setColor(0xFF3B82F6);
                else { dg.setColor(Color.TRANSPARENT); dg.setStroke(dp(2), 0xFF3B82F6); }
                dots[d].setBackground(dg);
            }
            tvPin.setText(pinInput.length() == 0 ? "رمز عبور را وارد کنید" : "");
            tvPin.setGravity(Gravity.CENTER);
        }
    };

    for (int i = 0; i < 12; i += 3) {
        LinearLayout rowK = row(); rowK.setGravity(Gravity.CENTER);
        for (int j = 0; j < 3; j++) {
            final String k = keys[i + j];
            TextView b = ctr(tv(k, k.length() > 2 ? 11 : 18, 0xFFFFFFFF, true)); b.setGravity(Gravity.CENTER);
            GradientDrawable g = new GradientDrawable(); g.setShape(GradientDrawable.OVAL); g.setColor(k.length() == 0 ? Color.TRANSPARENT : 0xFF1E293B); b.setBackground(g);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(68), dp(68)); lp.setMargins(dp(10), dp(10), dp(10), dp(10));
            if (k.length() > 0) {
                click(b, new Runnable() {
                    public void run() {
                        if (k.equals("حذف")) { if (pinInput.length() > 0) pinInput.deleteCharAt(pinInput.length() - 1); refreshDots.run(); }
                        else {
                            if (pinInput.length() < pinLen) { pinInput.append(k); refreshDots.run(); }
                            if (pinInput.length() == pinLen) {
                                if (pinInput.toString().equals(pinCode)) {
                                    isAuthenticated = true;
                                    pf.edit().putLong("last_bg", System.currentTimeMillis()).apply();
                                    initMain();
                                } else { toast("رمز اشتباه است"); pinInput.setLength(0); refreshDots.run(); }
                            }
                        }
                    }
                });
            }
            rowK.addView(b, lp);
        }
        grid.addView(rowK);
    }
    lockBox.addView(grid, mp(24));

    boolean bioEnabled = pf.getBoolean("fingerprint_enabled", false);
    if (bioEnabled) {
        LinearLayout bioRow = row();
        bioRow.setGravity(Gravity.CENTER);
        TextView bioTv = ctr(tv("ورود با اثر انگشت", 13, 0xFF60A5FA, true));
        bioTv.setPadding(dp(10), dp(8), dp(10), dp(8));
        click(bioTv, new Runnable() { public void run() { tryBiometricAuth(); } });
        bioRow.addView(bioTv);
        lockBox.addView(bioRow, mp(16));
        new Handler().postDelayed(new Runnable() { public void run() { tryBiometricAuth(); } }, 400);
    }

    sv.addView(lockBox);
    setContentView(sv);
}

void tryBiometricAuth() {
    try {
        BiometricManager bm = BiometricManager.from(this);
        int can = bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK);
        if (can != BiometricManager.BIOMETRIC_SUCCESS) {
            toast("اثر انگشت روی این دستگاه در دسترس نیست");
            return;
        }
        BiometricPrompt prompt = new BiometricPrompt(this,
                ContextCompat.getMainExecutor(this),
                new BiometricPrompt.AuthenticationCallback() {
                    @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                        super.onAuthenticationSucceeded(result);
                        isAuthenticated = true;
                        pf.edit().putLong("last_bg", System.currentTimeMillis()).apply();
                        initMain();
                    }
                    @Override public void onAuthenticationError(int errorCode, CharSequence errString) {
                        super.onAuthenticationError(errorCode, errString);
                    }
                });
        BiometricPrompt.PromptInfo info = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("ورود با اثر انگشت")
                .setSubtitle("برای ورود به حسابداری نورا اثر انگشت خود را قرار دهید")
                .setNegativeButtonText("استفاده از رمز")
                .build();
        prompt.authenticate(info);
    } catch (Exception e) {
        toast("اثر انگشت در دسترس نیست");
    }
}int onbIndex = 0;

void showOnboarding() {
    onbIndex = 0;
    LinearLayout root = col();
    root.setBackgroundColor(0xFF0B1220);
    root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    root.setGravity(Gravity.CENTER);
    root.setPadding(dp(24), dp(50), dp(24), dp(40));

    final LinearLayout contentBox = col();
    contentBox.setGravity(Gravity.CENTER);

    final FrameLayout iconHolder = new FrameLayout(this);
    final IconView icon = new IconView(this, "chart", TEAL2);
    FrameLayout.LayoutParams ilp = new FrameLayout.LayoutParams(dp(110), dp(110));
    ilp.gravity = Gravity.CENTER;
    iconHolder.addView(icon, ilp);
    contentBox.addView(iconHolder, new LinearLayout.LayoutParams(MATCH, dp(160)));

    final TextView title = ctr(tv("", 26, 0xFFFFFFFF, true));
    title.setGravity(Gravity.CENTER);
    contentBox.addView(title, mp(20));

    final TextView sub = ctr(tv("", 15, 0xFFCBD5E1, false));
    sub.setGravity(Gravity.CENTER);
    contentBox.addView(sub, mp(12));

    root.addView(contentBox, new LinearLayout.LayoutParams(MATCH, 0, 1f));

    final LinearLayout dots = row();
    dots.setGravity(Gravity.CENTER);
    dots.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
    dots.setPadding(0, 0, 0, dp(30));
    for (int i = 0; i < 4; i++) {
        TextView d = new TextView(this);
        GradientDrawable dg = new GradientDrawable();
        dg.setShape(GradientDrawable.OVAL);
        dg.setColor(i == 0 ? TEAL : 0xFF475569);
        d.setBackground(dg);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(9), dp(9));
        dlp.setMargins(dp(5), 0, dp(5), 0);
        dots.addView(d, dlp);
    }
    root.addView(dots);

    final Button[] nextBtnRef = new Button[1];
    nextBtnRef[0] = btn("بعدی", TEAL, new Runnable() {
        public void run() {
            if (onbIndex < 3) {
                onbIndex++;
                updateOnboardingSlide(contentBox, iconHolder, icon, title, sub, dots, nextBtnRef[0], true);
            } else {
                pf.edit().putBoolean("onboarding_done", true).apply();
                show("home");
            }
        }
    });
    root.addView(nextBtnRef[0], new LinearLayout.LayoutParams(MATCH, WRAP, 0f));

    final float[] dx = {0};
    root.setOnTouchListener(new View.OnTouchListener() {
        public boolean onTouch(View v, MotionEvent e) {
            if (e.getAction() == MotionEvent.ACTION_DOWN) { dx[0] = e.getX(); return true; }
            if (e.getAction() == MotionEvent.ACTION_UP) {
                float d = e.getX() - dx[0];
                if (d < -80 && onbIndex < 3) {
                    onbIndex++;
                    updateOnboardingSlide(contentBox, iconHolder, icon, title, sub, dots, nextBtnRef[0], true);
                } else if (d > 80 && onbIndex > 0) {
                    onbIndex--;
                    updateOnboardingSlide(contentBox, iconHolder, icon, title, sub, dots, nextBtnRef[0], true);
                }
                return true;
            }
            return true;
        }
    });

    setContentView(root);
    updateOnboardingSlide(contentBox, iconHolder, icon, title, sub, dots, nextBtnRef[0], false);
}

void updateOnboardingSlide(final LinearLayout contentBox, final FrameLayout iconHolder, final IconView icon,
                           final TextView title, final TextView sub, final LinearLayout dots, final Button nextBtn, boolean animate) {
    final String[] icons = {"chart", "wallet", "archive", "lock"};
    final String[] titles = {
            "کیف پول و پرداخت آسان",
            "پیگیری سریع تراکنش‌ها",
            "مدیریت انبار و فروشگاه",
            "امنیت و آرامش ذهن"
    };
    final String[] subs = {
            "مدیریت هوشمند فروش، خرید، انبار و پرسنل در یک برنامه",
            "وضعیت بدهی و طلب‌های خود را به‌سرعت مشاهده کنید",
            "با حسابداری نورا همه‌چیز را در یک نگاه ببینید",
            "با رمز عبور و اثر انگشت، اطلاعات مالی شما محفوظ است"
    };

    Runnable apply = new Runnable() {
        public void run() {
            icon.name = icons[onbIndex];
            icon.invalidate();
            title.setText(titles[onbIndex]);
            sub.setText(subs[onbIndex]);
            for (int i = 0; i < dots.getChildCount(); i++) {
                GradientDrawable dg = new GradientDrawable();
                dg.setShape(GradientDrawable.OVAL);
                dg.setColor(i == onbIndex ? TEAL : 0xFF475569);
                dots.getChildAt(i).setBackground(dg);
            }
            nextBtn.setText(onbIndex == 3 ? "شروع" : "بعدی");
            iconHolder.setScaleX(0.4f);
            iconHolder.setScaleY(0.4f);
            iconHolder.animate().scaleX(1f).scaleY(1f).setDuration(450).start();
            contentBox.setAlpha(0f);
            contentBox.setTranslationX(dp(60));
            contentBox.animate().alpha(1f).translationX(0f).setDuration(350).start();
        }
    };
    if (animate) {
        contentBox.animate().alpha(0f).translationX(-dp(60)).setDuration(200).withEndAction(apply).start();
    } else {
        apply.run();
    }
}

int tabOf(String k) {
    if (k.equals("home")) return 0;
    if (k.equals("prod")) return 1;
    if (k.equals("pl")) return 2;
    if (k.equals("bank")) return 3;
    if (k.equals("more")) return 4;
    return -1;
}

void show(String key) {
    int t = tabOf(key);
    if (t >= 0) { tab = t; stack.clear(); }
    stack.add(key);
    logAction("ورود به بخش " + key);
    render();
}

void back() {
    if (stack.size() > 1) { stack.remove(stack.size() - 1); render(); }
    else if (tab != 0) show("home");
    else finish();
}

void render() {
    if (navLb[0] == null) return;
    for (int i = 0; i < 5; i++) {
        if (navLb[i] == null) continue;
        boolean on = i == tab;
        navLb[i].setTextColor(on ? TEAL2 : 0xB3FFFFFF);
        if (navIc[i] != null) navIc[i].setColor(on ? TEAL2 : 0xB3FFFFFF);
        navItem[i].setBackground(on ? rd(0x1FFFFFFF, 18) : null);
    }
    if (stack.size() == 0) stack.add("home");
    String k = stack.get(stack.size() - 1);
    if (k.equals("home")) home();
    else if (k.equals("inv")) inv();
    else if (k.equals("invform")) invForm();
    else if (k.equals("pay")) pay();
    else if (k.equals("prod")) prod();
    else if (k.equals("more")) more();
    else if (k.equals("cust")) cust();
    else if (k.equals("bank")) bank();
    else if (k.equals("chq")) chqV2();
    else if (k.equals("stmt")) stmt();
    else if (k.equals("pl")) plV2();
    else if (k.equals("ranking")) custRanking();
    else if (k.equals("rasg")) rasg();
    else if (k.equals("settings")) settings();
    else if (k.equals("reminders")) reminders();
    else if (k.equals("staff")) staff();
    else if (k.equals("company")) company();
    else if (k.equals("themes")) themes();
    else if (k.equals("tasks")) showTasksList();
    else if (k.equals("logs")) showLogsV2();
}

void open(String key) {
    if (key.equals("sale") || key.equals("purchase") || key.equals("sale_return") || key.equals("purchase_return")) { invFilter = key; show("inv"); }
    else if (key.equals("receive")) { payTab = "receive"; show("pay"); }
    else if (key.equals("pay")) { payTab = "pay"; show("pay"); }
    else if (key.equals("doc")) { payTab = "doc"; show("pay"); }
    else if (key.equals("stock")) { prodTab = "prod"; show("prod"); }
    else show(key);
}@Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    if (requestCode == PICK_FILE_REQ && resultCode == RESULT_OK && data != null && data.getData() != null) {
        pendingAttachUri = data.getData().toString();
        if (pendingAttachTarget != null) pendingAttachTarget.setText("فایل انتخاب شد ✓");
    }
    if (requestCode == CONTACT_PICK_REQ && resultCode == RESULT_OK && data != null && data.getData() != null) {
        try {
            Uri contactUri = data.getData();
            Cursor c = getContentResolver().query(contactUri, new String[]{android.provider.ContactsContract.CommonDataKinds.Phone.NUMBER}, null, null, null);
            if (c != null && c.moveToFirst()) {
                String phoneNum = c.getString(0);
                c.close();
                if (pendingContactTarget != null && phoneNum != null) {
                    pendingContactTarget.setText(fa(phoneNum.replaceAll("\\s", "")));
                }
            }
        } catch (Exception e) { toast("خطا در خواندن مخاطب"); }
    }
    if (requestCode == BACKUP_FILE_REQ && resultCode == RESULT_OK && data != null && data.getData() != null) {
        try {
            java.io.InputStream in = getContentResolver().openInputStream(data.getData());
            java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[4096]; int n;
            while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
            in.close();
            String json = bo.toString("UTF-8");
            if (restoreBackupJson(json)) { toast("بکاپ با موفقیت بازگردانی شد"); render(); }
            else toast("فایل بکاپ نامعتبر است");
        } catch (Exception e) { toast("خطا در بازگردانی بکاپ"); }
    }
    if (requestCode == LOGO_FILE_REQ && resultCode == RESULT_OK && data != null && data.getData() != null) {
        try {
            java.io.InputStream in = getContentResolver().openInputStream(data.getData());
            File f = new File(getExternalFilesDir(null), "nora_logo.png");
            FileOutputStream fos = new FileOutputStream(f);
            byte[] buf = new byte[4096]; int n;
            while ((n = in.read(buf)) > 0) fos.write(buf, 0, n);
            in.close(); fos.close();
            pf.edit().putString("logo_path", f.getAbsolutePath()).apply();
            toast("لوگو ذخیره شد");
            logAction("تعویض لوگوی مجموعه");
            render();
        } catch (Exception e) { toast("خطا در ذخیره لوگو"); }
    }
}

EditText pendingContactTarget = null;

void pickContact(final EditText target) {
    try {
        pendingContactTarget = target;
        Intent i = new Intent(Intent.ACTION_PICK);
        i.setType(android.provider.ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE);
        startActivityForResult(i, CONTACT_PICK_REQ);
    } catch (Exception e) { toast("امکان انتخاب مخاطب نیست"); }
}

void logAction(String descr) {
    try {
        ContentValues cv = new ContentValues();
        cv.put("ts", today() + " " + new SimpleDateFormat("HH:mm", Locale.US).format(new Date()));
        cv.put("kind", "action");
        cv.put("descr", descr);
        cv.put("extra", "");
        db.insert("logs", null, cv);
    } catch (Exception ignored) {}
}

TextView tv(String s, int sp, int color, boolean bold) {
    TextView t = new TextView(this);
    t.setText(s == null ? "" : s);
    t.setTextSize(sp);
    t.setTextColor(color);
    t.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
    t.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
    if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
    return t;
}

TextView ctr(TextView t) { t.setGravity(Gravity.CENTER); t.setTextAlignment(View.TEXT_ALIGNMENT_CENTER); return t; }
void click(View v, final Runnable r) { v.setOnClickListener(new View.OnClickListener() { public void onClick(View x) { r.run(); } }); }
// (توست شیشه‌ای در بخش ۲ جایگزین شد)
LinearLayout col() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
LinearLayout row() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
LinearLayout.LayoutParams mp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(MATCH, WRAP); p.topMargin = dp(top); return p; }
LinearLayout.LayoutParams wt(float w, int l, int t, int r, int b) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, WRAP, w); p.setMargins(dp(l), dp(t), dp(r), dp(b)); return p; }

void showSnack(String msg) {
    final TextView sn = ctr(tv(msg, 13, 0xFFFFFFFF, true));
    sn.setBackground(rd(0xFFDC2626, 14));
    sn.setPadding(dp(16), dp(10), dp(16), dp(10));
    sn.setElevation(dp(10));
    FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(MATCH, WRAP);
    lp.setMargins(dp(16), dp(60), dp(16), dp(10));
    lp.gravity = Gravity.TOP;
    if (content != null) {
        content.addView(sn, lp);
        sn.setAlpha(0f);
        sn.animate().alpha(1f).setDuration(200).withEndAction(new Runnable() {
            public void run() {
                new Handler().postDelayed(new Runnable() {
                    public void run() {
                        sn.animate().alpha(0f).setDuration(300).withEndAction(new Runnable() {
                            public void run() {
                                if (sn.getParent() != null) ((ViewGroup) sn.getParent()).removeView(sn);
                            }
                        }).start();
                    }
                }, 2000);
            }
        }).start();
    } else {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}

Button btn(String t, int color, Runnable r) {
    Button b = new Button(this);
    b.setText(t); b.setTextColor(0xFFFFFFFF); b.setTextSize(14);
    b.setAllCaps(false); b.setTypeface(Typeface.DEFAULT_BOLD);
    b.setBackground(rd(color, 14));
    b.setPadding(dp(14), dp(10), dp(14), dp(10));
    click(b, r);
    return b;
}

EditText field(String hint, boolean numeric, String val) {
    EditText e = new EditText(this);
    e.setHint(hint); e.setText(val == null ? "" : val); e.setTextSize(14); e.setSingleLine(true);
    e.setHintTextColor(MUTED); e.setTextColor(TEXT);
    e.setBackground(rd(FIELD_BG, 12, LINE));
    e.setPadding(dp(12), dp(10), dp(12), dp(10));
    e.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    e.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
    e.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
    if (numeric) e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
    return e;
}

EditText dateField(String hint, String val) {
    EditText e = field(hint, false, val);
    e.setFocusable(false);
    final EditText target = e;
    e.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { showDatePicker(target); } });
    return e;
}LinearLayout labeled(String label, View v) {
    LinearLayout c = col();
    TextView l = tv(label, 12, MUTED, true);
    l.setPadding(dp(2), 0, dp(2), dp(4));
    c.addView(l);
    c.addView(v, new LinearLayout.LayoutParams(MATCH, WRAP));

    boolean isAmountLabel = label.contains("مبلغ") || label.contains("ریال")
            || label.contains("بدهکار") || label.contains("بستانکار")
            || label.contains("هزینه") || label.contains("حقوق")
            || label.contains("قیمت فروش") || label.contains("قیمت خرید")
            || label.contains("مانده بدهکاری") || label.contains("مانده بستانکاری")
            || label.contains("فی (ریال)") || label.contains("قیمت (ریال)")
            || label.contains("میزان حساب اول دوره") || label.contains("موجودی اولیه");

    if (v instanceof EditText && !"ignore_grouping".equals(v.getTag())) {
        EditText et = (EditText) v;
        if (isAmountLabel) {
            attachNumberGrouping(et);
        }
    }

    if (v instanceof EditText && isAmountLabel && !"ignore_grouping".equals(v.getTag())) {
        final EditText et = (EditText) v;
        final TextView amountWords = tv("", 12, TEAL, true);
        amountWords.setPadding(dp(4), dp(4), dp(4), dp(2));
        amountWords.setVisibility(View.GONE);
        c.addView(amountWords, new LinearLayout.LayoutParams(MATCH, WRAP));

        et.addTextChangedListener(new TextWatcher() {
            Handler h = new Handler();
            Runnable typeRunnable;
            String lastText = "";
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            public void onTextChanged(CharSequence s, int start, int before, int count) { }
            public void afterTextChanged(Editable editable) {
                String raw = editable.toString().trim();
                if (raw.length() == 0) { amountWords.setVisibility(View.GONE); amountWords.setText(""); lastText = ""; return; }
                double val = parseD(raw);
                if (val == 0) { amountWords.setVisibility(View.GONE); return; }
                final String words = numberToWords(val);
                if (words.equals(lastText)) return;
                lastText = words;
                if (typeRunnable != null) h.removeCallbacks(typeRunnable);
                amountWords.setVisibility(View.VISIBLE);
                amountWords.setText("");
                final int[] idx = {0};
                typeRunnable = new Runnable() {
                    public void run() {
                        if (idx[0] <= words.length()) {
                            amountWords.setText(words.substring(0, idx[0]));
                            idx[0]++;
                            h.postDelayed(this, 18);
                        }
                    }
                };
                h.post(typeRunnable);
            }
        });
    }
    return c;
}

LinearLayout row2(View a, View b) {
    LinearLayout r = new LinearLayout(this);
    r.setOrientation(LinearLayout.HORIZONTAL);
    r.addView(a, wt(1, 0, 0, 4, 0));
    r.addView(b, wt(1, 4, 0, 0, 0));
    return r;
}

LinearLayout switchRow(String title, String sub, boolean checked, final Runnable onToggle) {
    LinearLayout r = row();
    r.setPadding(dp(6), dp(8), dp(6), dp(8));
    LinearLayout texts = col();
    texts.addView(tv(title, 13, TEXT, true));
    if (sub != null && sub.length() > 0) texts.addView(tv(sub, 11, MUTED, false), mp(2));
    r.addView(texts, new LinearLayout.LayoutParams(0, WRAP, 1f));
    final ToggleSwitch sw = new ToggleSwitch(this, checked);
    sw.setOnChange(onToggle);
    LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(dp(48), dp(26));
    slp.setMargins(dp(8), 0, dp(4), 0);
    r.addView(sw, slp);
    return r;
}

ArrayAdapter<String> themeAdapter(ArrayList<String> list) {
    return new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, list) {
        @Override public View getView(int position, View convertView, ViewGroup parent) {
            LinearLayout row = new LinearLayout(MainActivity.this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            row.setPadding(dp(10), dp(8), dp(8), dp(8));
            TextView t = new TextView(MainActivity.this);
            t.setText(getItem(position)); t.setTextColor(TEXT); t.setTextSize(13); t.setTypeface(Typeface.DEFAULT_BOLD);
            t.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP, 1f));
            IconView chev = new IconView(MainActivity.this, "chev_down", MUTED);
            row.addView(t);
            row.addView(chev, new LinearLayout.LayoutParams(dp(18), dp(18)));
            return row;
        }
        @Override public View getDropDownView(int position, View convertView, ViewGroup parent) {
            TextView t = new TextView(MainActivity.this);
            t.setText(getItem(position)); t.setTextColor(TEXT); t.setTextSize(13);
            t.setBackgroundColor(CARD_BG); t.setPadding(dp(14), dp(12), dp(14), dp(12));
            t.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            return t;
        }
    };
}

Spinner styledSpinner(ArrayList<String> list, int selectedIndex) {
    Spinner s = new Spinner(this);
    s.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    s.setBackground(rd(FIELD_BG, 12, LINE));
    s.setPadding(dp(4), 0, dp(4), 0);
    s.setAdapter(themeAdapter(list));
    if (selectedIndex >= 0 && selectedIndex < list.size()) s.setSelection(selectedIndex);
    return s;
}

ArrayList<String> toList(String... arr) {
    ArrayList<String> l = new ArrayList<String>();
    for (String s : arr) l.add(s);
    return l;
}

class Opts {
    ArrayList<String> ids = new ArrayList<String>(), names = new ArrayList<String>(), ex = new ArrayList<String>();
    Opts(String id, String name) { add(id, name, ""); }
    void add(String i, String n, String e) { ids.add(i); names.add(n); ex.add(e); }
    void add(String i, String n) { add(i, n, ""); }
    Spinner spin(String sel) { int idx = ids.indexOf(sel); return styledSpinner(names, idx); }
    String get(Spinner s) { int i = s.getSelectedItemPosition(); return (i >= 0 && i < ids.size()) ? ids.get(i) : "0"; }
}// ---------- دیتابیس و محاسبات ----------
ArrayList<String[]> rows(String sql, String... a) {
    ArrayList<String[]> r = new ArrayList<String[]>();
    Cursor c = db.rawQuery(sql, a);
    while (c.moveToNext()) {
        String[] x = new String[c.getColumnCount()];
        for (int i = 0; i < x.length; i++) { String s = c.getString(i); x[i] = s == null ? "" : s; }
        r.add(x);
    }
    c.close();
    return r;
}

double num(String sql, String... a) {
    Cursor c = db.rawQuery(sql, a);
    double r = 0; if (c.moveToFirst()) r = c.getDouble(0);
    c.close(); return r;
}

void exec(String sql, Object... a) { db.execSQL(sql, a); }

String normalize(String s) {
    if (s == null) return "";
    StringBuilder b = new StringBuilder();
    for (int i = 0; i < s.length(); i++) {
        char c = s.charAt(i);
        if (c >= '۰' && c <= '۹') c = (char) ('0' + (c - '۰'));
        else if (c >= '٠' && c <= '٩') c = (char) ('0' + (c - '٠'));
        else if (c == '٬' || c == '،') c = ',';
        b.append(c);
    }
    return b.toString();
}

double parseD(String s) { try { return Double.parseDouble(normalize(s).trim().replace(",", "")); } catch (Exception e) { return 0; } }

String fa(String s) {
    if (s == null) return "";
    StringBuilder b = new StringBuilder();
    for (int i = 0; i < s.length(); i++) {
        char c = s.charAt(i);
        if (c >= '0' && c <= '9') b.append((char) ('۰' + (c - '0')));
        else if (c == ',') b.append('٬');
        else b.append(c);
    }
    return b.toString();
}

String money(double d) { return fa(df.format(Math.round(d))); }

String numStr(double d) {
    if (d == 0) return "";
    if (d == (long) d) return String.valueOf((long) d);
    return new java.math.BigDecimal(d).setScale(2, java.math.RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
}

String qtyStr(double d) { String s = numStr(d); return s.length() == 0 ? "0" : s; }
String val(EditText e) { return e.getText().toString().trim(); }

void attachNumberGrouping(final EditText edit) {
    edit.addTextChangedListener(new TextWatcher() {
        boolean changing = false;
        public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
        public void onTextChanged(CharSequence s, int start, int before, int count) { }
        public void afterTextChanged(Editable editable) {
            if (changing) return;
            if ("ignore_grouping".equals(edit.getTag())) return;
            String old = editable.toString();
            String formatted = groupedNumber(old);
            if (!formatted.equals(old)) {
                changing = true;
                int cursor = edit.getSelectionStart(); if (cursor < 0) cursor = old.length();
                edit.setText(formatted);
                int newCursor = Math.min(formatted.length(), Math.max(0, cursor + (formatted.length() - old.length())));
                edit.setSelection(newCursor);
                changing = false;
            }
        }
    });
}

String groupedNumber(String value) {
    String s = normalize(value).replace(",", "").trim();
    if (s.length() == 0) return "";
    boolean negative = s.startsWith("-");
    if (negative) s = s.substring(1);
    int dot = s.indexOf(".");
    String integer = dot >= 0 ? s.substring(0, dot) : s;
    String decimal = dot >= 0 ? s.substring(dot) : "";
    StringBuilder result = new StringBuilder();
    for (int i = 0; i < integer.length(); i++) {
        char c = integer.charAt(i);
        if (c < '0' || c > '9') continue;
        if (result.length() > 0 && (integer.length() - i) % 3 == 0) result.append(",");
        result.append(c);
    }
    if (negative) result.insert(0, "-");
    return result.toString() + decimal;
}String today() {
    Calendar c = Calendar.getInstance();
    int gy = c.get(Calendar.YEAR), gm = c.get(Calendar.MONTH) + 1, gd = c.get(Calendar.DAY_OF_MONTH);
    int[] gdm = {0,31,59,90,120,151,181,212,243,273,304,334};
    int gy2 = gm > 2 ? gy + 1 : gy;
    int days = 355666 + 365 * gy + (gy2 + 3) / 4 - (gy2 + 99) / 100 + (gy2 + 399) / 400 + gd + gdm[gm - 1];
    int jy = -1595 + 33 * (days / 12053);
    days %= 12053; jy += 4 * (days / 1461); days %= 1461;
    if (days > 365) { jy += (days - 1) / 365; days = (days - 1) % 365; }
    int jm, jd;
    if (days < 186) { jm = 1 + days / 31; jd = 1 + days % 31; } else { jm = 7 + (days - 186) / 30; jd = 1 + (days - 186) % 30; }
    return String.format(Locale.US, "%04d/%02d/%02d", jy, jm, jd);
}

int dayNum(String d) {
    try {
        String[] p = normalize(d).trim().split("/");
        return Integer.parseInt(p[0].trim()) * 372 + (Integer.parseInt(p[1].trim()) - 1) * 31 + Integer.parseInt(p[2].trim());
    } catch (Exception e) { return 0; }
}

String dayStr(int n) {
    int y = n / 372, r = n % 372;
    return String.format(Locale.US, "%04d/%02d/%02d", y, r / 31 + 1, r % 31 + 1);
}

String typeName(String t) {
    if (t.equals("sale")) return "فروش";
    if (t.equals("purchase")) return "خرید";
    if (t.equals("sale_return")) return "برگشت از فروش";
    return "برگشت از خرید";
}

String statusName(String s) {
    if (s.equals("1")) return "وصول شده";
    if (s.equals("2")) return "خرج شده";
    if (s.equals("3")) return "برگشتی";
    return "در جریان";
}

double invT(String type, String party) {
    if (party == null) return num("SELECT COALESCE(SUM(total),0) FROM inv WHERE type=?", type);
    return num("SELECT COALESCE(SUM(total),0) FROM inv WHERE type=? AND party=?", type, party);
}
double payT(String type, String party) { return num("SELECT COALESCE(SUM(amount),0) FROM pay WHERE type=? AND party=? AND status<>3", type, party); }
double expenses() { return num("SELECT COALESCE(SUM(debit),0) FROM doc WHERE kind='expense'"); }

double balance(String id) {
    return num("SELECT debit0-credit0 FROM party WHERE id=?", id)
            + invT("sale", id) - invT("sale_return", id)
            + invT("purchase", id) - invT("purchase_return", id)
            - payT("receive", id) + payT("pay", id)
            + num("SELECT COALESCE(SUM(debit-credit),0) FROM doc WHERE kind='normal' AND party=?", id);
}

double bankBal(String id) {
    double b = id.equals("0") ? parseD(pf.getString("cash0", "0")) : num("SELECT bal0 FROM bank WHERE id=?", id);
    b += num("SELECT COALESCE(SUM(amount),0) FROM pay WHERE type='receive' AND bank=? AND status<>3 AND (method='cash' OR method='card' OR status=1)", id);
    b -= num("SELECT COALESCE(SUM(amount),0) FROM pay WHERE type='pay' AND bank=? AND status<>3", id);
    b += num("SELECT COALESCE(SUM(amount),0) FROM transfers WHERE to_bank=?", id);
    b -= num("SELECT COALESCE(SUM(amount),0) FROM transfers WHERE from_bank=?", id);
    if (id.equals("0")) b -= expenses();
    return b;
}

double sumBanks() { double t = bankBal("0"); for (String[] r : rows("SELECT id FROM bank")) t += bankBal(r[0]); return t; }

Opts partyOpts(String first) { Opts o = new Opts("0", first); for (String[] r : rows("SELECT id,name FROM party ORDER BY name")) o.add(r[0], r[1]); return o; }
Opts bankOpts() { Opts o = new Opts("0", "صندوق"); for (String[] r : rows("SELECT id,name FROM bank ORDER BY name")) o.add(r[0], r[1]); return o; }

int nextNum(String type) {
    double m = num("SELECT COALESCE(MAX(num),0) FROM inv WHERE type=?", type);
    int start = (int) parseD(pf.getString("start", "1"));
    return (int) Math.max(m + 1, Math.max(start, 1));
}String threeToWords(int n) {
    if (n == 0) return "";
    String[] yekan = {"","یک","دو","سه","چهار","پنج","شش","هفت","هشت","نه"};
    String[] dahgan = {"","","بیست","سی","چهل","پنجاه","شصت","هفتاد","هشتاد","نود"};
    String[] dahyek = {"ده","یازده","دوازده","سیزده","چهارده","پانزده","شانزده","هفده","هجده","نوزده"};
    String[] sadgan = {"","صد","دویست","سیصد","چهارصد","پانصد","ششصد","هفتصد","هشتصد","نهصد"};

    StringBuilder sb = new StringBuilder();
    int s = n / 100, rem = n % 100;
    if (s > 0) sb.append(sadgan[s]);
    if (rem > 0) {
        if (sb.length() > 0) sb.append(" و ");
        if (rem < 10) sb.append(yekan[rem]);
        else if (rem < 20) sb.append(dahyek[rem - 10]);
        else {
            int d = rem / 10, y = rem % 10;
            sb.append(dahgan[d]);
            if (y > 0) sb.append(" و ").append(yekan[y]);
        }
    }
    return sb.toString();
}

String numberToWords(double amount) {
    long n = Math.round(amount);
    if (n == 0) return "صفر تومان";
    boolean neg = n < 0;
    if (neg) n = -n;
    long tomans = n / 10;
    if (tomans == 0) return "صفر تومان";
    long m = tomans;
    String[] scale = {"", " هزار", " میلیون", " میلیارد"};
    ArrayList<String> parts = new ArrayList<String>();
    int idx = 0;
    while (m > 0) {
        int part = (int) (m % 1000);
        if (part > 0) {
            String w = threeToWords(part);
            String sc = idx < scale.length ? scale[idx] : " میلیارد";
            if (w.length() > 0) parts.add(0, w + sc);
        }
        m /= 1000; idx++;
    }
    StringBuilder out = new StringBuilder();
    for (int i = 0; i < parts.size(); i++) {
        if (i > 0) out.append(" و ");
        out.append(parts.get(i));
    }
    return (neg ? "منفی " : "") + out.toString() + " تومان";
}

void showDatePicker(final EditText target) {
    showJalaliCalendar(target);
    if (true) return;
    final Dialog d = new Dialog(this);
    d.requestWindowFeature(Window.FEATURE_NO_TITLE);
    LinearLayout b = col();
    b.setPadding(dp(16), dp(16), dp(16), dp(16));
    b.setBackground(rd(CARD_BG, 20));
    b.addView(ctr(tv("انتخاب تاریخ (شمسی)", 16, TEXT, true)), mp(10));

    final EditText eY = field("سال", true, "1405");
    final EditText eM = field("ماه", true, "01");
    final EditText eD = field("روز", true, "01");
    eY.setTag("ignore_grouping"); eM.setTag("ignore_grouping"); eD.setTag("ignore_grouping");

    LinearLayout rowInputs = row();
    rowInputs.addView(labeled("سال", eY), wt(1, 0, 0, 4, 0));
    rowInputs.addView(labeled("ماه", eM), wt(1, 4, 0, 4, 0));
    rowInputs.addView(labeled("روز", eD), wt(1, 4, 0, 0, 0));
    b.addView(rowInputs, mp(10));

    String current = normalize(val(target));
    if (current.contains("/")) {
        String[] parts = current.split("/");
        if (parts.length == 3) { eY.setText(parts[0]); eM.setText(parts[1]); eD.setText(parts[2]); }
    }

    b.addView(btn("تایید تاریخ", SAVE, new Runnable() {
        public void run() {
            int y = (int) parseD(val(eY)), m = (int) parseD(val(eM)), day = (int) parseD(val(eD));
            if (y < 1300 || y > 1500 || m < 1 || m > 12 || day < 1 || day > 31) { toast("تاریخ نامعتبر است"); return; }
            target.setText(fa(String.format(Locale.US, "%04d/%02d/%02d", y, m, day)));
            d.dismiss();
        }
    }), mp(15));

    d.setContentView(b);
    Window w = d.getWindow();
    if (w != null) w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
    d.show();
}

void showTimePicker(final EditText target) {
    Calendar c = Calendar.getInstance();
    int hour = c.get(Calendar.HOUR_OF_DAY), minute = c.get(Calendar.MINUTE);
    TimePickerDialog dialog = new TimePickerDialog(this,
            new TimePickerDialog.OnTimeSetListener() {
                @Override public void onTimeSet(TimePicker view, int h, int m) {
                    target.setText(fa(String.format(Locale.US, "%02d:%02d", h, m)));
                }
            }, hour, minute, true);
    dialog.show();
}

TextView empty(String s) { TextView t = ctr(tv(s, 14, MUTED, false)); t.setPadding(0, dp(40), 0, dp(20)); return t; }
TextView sectionTitle(String s) { TextView t = tv(s, 14, TEXT, true); t.setPadding(dp(4), dp(16), dp(4), dp(2)); return t; }

View statCard(String label, String value, int color) {
    LinearLayout c = col();
    c.setPadding(dp(12), dp(10), dp(12), dp(10));
    c.setBackground(rd(CARD_BG, 14, LINE));
    c.addView(tv(label, 11, MUTED, false));
    TextView v = tv(value, 15, color, true); v.setPadding(0, dp(3), 0, 0);
    c.addView(v);
    return c;
}

View itemCard(String title, String sub, String right, int rc, Runnable r) {
    LinearLayout c = row();
    c.setPadding(dp(14), dp(12), dp(14), dp(12));
    c.setBackground(rd(CARD_BG, 16, LINE));
    LinearLayout t = col();
    t.addView(tv(title, 14, TEXT, true));
    if (sub != null && sub.length() > 0) { TextView s = tv(sub, 12, MUTED, false); s.setPadding(0, dp(3), 0, 0); t.addView(s); }
    c.addView(t, new LinearLayout.LayoutParams(0, WRAP, 1f));
    if (right != null && right.length() > 0) c.addView(tv(right, 14, rc, true));
    if (r != null) click(c, r);
    return c;
}TextView chip(String t, boolean on, Runnable r) {
    TextView c = ctr(tv(t, 12, on ? 0xFFFFFFFF : TEXT, true));
    c.setPadding(dp(14), dp(8), dp(14), dp(8));
    c.setBackground(rd(on ? TEAL : CARD_BG, 20, on ? TEAL : LINE));
    click(c, r);
    return c;
}

HorizontalScrollView chipRow(String[] names, final String[] vals, String cur, final int which) {
    HorizontalScrollView hs = new HorizontalScrollView(this);
    hs.setHorizontalScrollBarEnabled(false); hs.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    LinearLayout r = row();
    for (int i = 0; i < names.length; i++) {
        final String v = vals[i];
        TextView c = chip(names[i], v.equals(cur), new Runnable() { public void run() { setFilter(which, v); } });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(WRAP, WRAP); p.setMargins(dp(3), dp(2), dp(3), dp(2));
        r.addView(c, p);
    }
    hs.addView(r);
    return hs;
}

void setFilter(int which, String v) {
    if (which == 0) invFilter = v;
    else if (which == 1) payTab = v;
    else if (which == 2) prodTab = v;
    else if (which == 3) custFilter = v;
    else chqFilter = v;
    render();
}

View topBar(String title, boolean backBtn) {
    LinearLayout t = row();
    t.setPadding(dp(18), dp(14), dp(10), dp(14));
    GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{NAVY2, NAVY});
    float r = dp(22); g.setCornerRadii(new float[]{0,0,0,0,r,r,r,r});
    t.setBackground(g);
    t.addView(tv(title, 18, 0xFFFFFFFF, true), new LinearLayout.LayoutParams(0, WRAP, 1f));
    if (backBtn) { TextView b = ctr(tv("←", 24, 0xFFFFFFFF, true)); b.setPadding(dp(14), 0, dp(14), 0); click(b, new Runnable() { public void run() { back(); } }); t.addView(b); }
    return t;
}

LinearLayout begin(String title, boolean backBtn) {
    frame = new FrameLayout(this);
    root = col(); root.setBackgroundColor(BG); root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    frame.addView(root, new FrameLayout.LayoutParams(MATCH, MATCH));
    root.addView(topBar(title, backBtn));
    ScrollView sv = new ScrollView(this);
    body = col(); body.setPadding(dp(14), dp(10), dp(14), dp(14));
    sv.addView(body);
    root.addView(sv, new LinearLayout.LayoutParams(MATCH, 0, 1f));
    return body;
}

void end() { content.removeAllViews(); content.addView(frame); }

void bottomBar(String label, double val, int color, int tint, final Runnable fab) {
    LinearLayout r = row(); r.setPadding(dp(14), dp(6), dp(14), dp(8));
    LinearLayout pill = row(); pill.setPadding(dp(16), dp(12), dp(16), dp(12)); pill.setBackground(rd(tint, 16));
    pill.addView(tv(label, 12, color, true), new LinearLayout.LayoutParams(0, WRAP, 1f));
    pill.addView(tv(money(val), 15, color, true));
    r.addView(pill, wt(1, 0, 0, 10, 0));
    if (fab != null) {
        TextView f = ctr(tv("+", 28, 0xFFFFFFFF, true));
        f.setBackground(rd(SAVE, 16)); f.setElevation(dp(4));
        click(f, fab);
        r.addView(f, new LinearLayout.LayoutParams(dp(52), dp(52)));
    }
    if (root != null) root.addView(r);
}

Dialog sheet(String title, View bodyView) {
    final Dialog d = new Dialog(this);
    d.requestWindowFeature(Window.FEATURE_NO_TITLE);
    LinearLayout box = col(); box.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    GradientDrawable g = new GradientDrawable(); g.setColor(CARD_BG);
    float r = dp(24); g.setCornerRadii(new float[]{r,r,r,r,0,0,0,0}); box.setBackground(g);
    LinearLayout h = row(); h.setPadding(dp(18), dp(14), dp(10), dp(8));
    h.addView(tv(title, 16, TEXT, true), new LinearLayout.LayoutParams(0, WRAP, 1f));
    TextView x = ctr(tv("✕", 18, MUTED, true)); x.setPadding(dp(12), 0, dp(12), 0);
    click(x, new Runnable() { public void run() { d.dismiss(); } });
    h.addView(x); box.addView(h);
    ScrollView sv = new ScrollView(this);
    LinearLayout wrap = col(); wrap.setPadding(dp(18), 0, dp(18), dp(18));
    if (bodyView.getParent() != null && bodyView.getParent() instanceof ViewGroup) ((ViewGroup) bodyView.getParent()).removeView(bodyView);
    wrap.addView(bodyView); sv.addView(wrap); box.addView(sv);
    d.setContentView(box);
    Window w = d.getWindow();
    if (w != null) {
        w.setLayout(MATCH, WRAP); w.setGravity(Gravity.BOTTOM);
        w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        w.setWindowAnimations(android.R.style.Animation_Dialog);
    }
    d.show();
    return d;
}

void confirm(String msg, final Runnable yes) {
    LinearLayout b = col(); b.addView(tv(msg, 14, TEXT, false));
    final Dialog[] dd = new Dialog[1];
    LinearLayout r = new LinearLayout(this); r.setOrientation(LinearLayout.HORIZONTAL);
    r.addView(btn("بله", RED, new Runnable() { public void run() { if (dd[0] != null) dd[0].dismiss(); yes.run(); } }), wt(1, 0, 0, 4, 0));
    r.addView(btn("انصراف", MUTED, new Runnable() { public void run() { if (dd[0] != null) dd[0].dismiss(); } }), wt(1, 4, 0, 0, 0));
    b.addView(r, mp(16)); dd[0] = sheet("تأیید", b);
}

@Override public void onBackPressed() {
    if (stack.size() <= 1 && tab == 0) { showExitDialog(); return; }
    back();
}

void showExitDialog() {
    final Dialog d = new Dialog(this);
    d.requestWindowFeature(Window.FEATURE_NO_TITLE);
    LinearLayout box = col();
    box.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    box.setBackground(rd(CARD_BG, 20));
    box.setPadding(dp(18), dp(16), dp(18), dp(16));
    box.addView(ctr(tv("خروج از برنامه", 16, TEXT, true)), mp(6));
    box.addView(ctr(tv("آیا می‌خواهید از برنامه خارج شوید؟", 13, MUTED, false)), mp(6));

    box.addView(btn("کارم تمام شد (پشتیبان‌گیری)", GREEN, new Runnable() {
        public void run() {
            d.dismiss();
            doBackupExport();
            new Handler().postDelayed(new Runnable() {
                public void run() { finish(); }
            }, 1500);
        }
    }), mp(12));

    box.addView(btn("نه، فعلاً کار دارم", NAVY2, new Runnable() {
        public void run() {
            d.dismiss();
            finish();
        }
    }), mp(8));

    box.addView(btn("انصراف", MUTED, new Runnable() {
        public void run() { d.dismiss(); }
    }), mp(8));

    d.setContentView(box);
    Window w = d.getWindow();
    if (w != null) {
        w.setLayout(MATCH, WRAP);
        w.setGravity(Gravity.CENTER);
        w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
    }
    d.show();
}String exportBackupJson() {
    StringBuilder sb = new StringBuilder();
    sb.append("{\"version\":1,\"tables\":{");
    String[] tables = {"party","warehouse","unit","product","bank","inv","item","pay","doc","reminder","staff","tasks","salary_pay","cheques","logs","shops","transfers"};
    for (int ti = 0; ti < tables.length; ti++) {
        if (ti > 0) sb.append(",");
        sb.append("\"").append(tables[ti]).append("\":[");
        Cursor c = db.rawQuery("SELECT * FROM " + tables[ti], null);
        int first = 0;
        while (c.moveToNext()) {
            if (first++ > 0) sb.append(",");
            sb.append("{");
            for (int i = 0; i < c.getColumnCount(); i++) {
                if (i > 0) sb.append(",");
                sb.append("\"").append(c.getColumnName(i)).append("\":");
                int type = c.getType(i);
                if (type == Cursor.FIELD_TYPE_INTEGER) sb.append(c.getLong(i));
                else if (type == Cursor.FIELD_TYPE_FLOAT) sb.append(c.getDouble(i));
                else {
                    String v = c.getString(i); if (v == null) v = "";
                    v = v.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
                    sb.append("\"").append(v).append("\"");
                }
            }
            sb.append("}");
        }
        c.close(); sb.append("]");
    }
    sb.append("},\"prefs\":{");
    sb.append("\"company\":\"").append(safePref("company")).append("\",");
    sb.append("\"cash0\":\"").append(safePref("cash0")).append("\",");
    sb.append("\"start\":\"").append(safePref("start")).append("\",");
    sb.append("\"theme\":").append(pf.getInt("theme", 0)).append(",");
    sb.append("\"dark_mode\":").append(pf.getBoolean("dark_mode", false));
    sb.append("}}");
    return sb.toString();
}

String safePref(String k) {
    String v = pf.getString(k, "");
    if (v == null) v = "";
    return v.replace("\\", "\\\\").replace("\"", "\\\"");
}

boolean restoreBackupJson(String json) {
    try {
        exec("DELETE FROM party"); exec("DELETE FROM warehouse"); exec("DELETE FROM product");
        exec("DELETE FROM bank"); exec("DELETE FROM inv"); exec("DELETE FROM item");
        exec("DELETE FROM pay"); exec("DELETE FROM doc"); exec("DELETE FROM reminder");
        exec("DELETE FROM staff"); exec("DELETE FROM tasks"); exec("DELETE FROM salary_pay");
        exec("DELETE FROM cheques"); exec("DELETE FROM logs"); exec("DELETE FROM shops"); exec("DELETE FROM transfers");

        String[] tables = {"party","warehouse","unit","product","bank","inv","item","pay","doc","reminder","staff","tasks","salary_pay","cheques","logs","shops","transfers"};
        for (String tbl : tables) {
            String marker = "\"" + tbl + "\":[";
            int s = json.indexOf(marker); if (s < 0) continue;
            int start = s + marker.length();
            int end = json.indexOf("]", start); if (end < 0) continue;
            String body = json.substring(start, end).trim();
            if (body.length() == 0) continue;
            String[] objs = body.split("\\},\\{");
            for (String o : objs) {
                if (o.startsWith("{")) o = o.substring(1);
                if (o.endsWith("}")) o = o.substring(0, o.length() - 1);
                ContentValues cv = new ContentValues();
                String[] kvs = o.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                for (String kv : kvs) {
                    int ci = kv.indexOf(":"); if (ci < 0) continue;
                    String k = kv.substring(0, ci).replace("\"", "").trim();
                    String v = kv.substring(ci + 1).trim();
                    if (v.startsWith("\"") && v.endsWith("\"")) {
                        v = v.substring(1, v.length() - 1).replace("\\\"", "\"").replace("\\n", "\n").replace("\\\\", "\\");
                        cv.put(k, v);
                    } else if (v.equals("true")) cv.put(k, 1);
                    else if (v.equals("false")) cv.put(k, 0);
                    else if (v.contains(".")) cv.put(k, parseD(v));
                    else cv.put(k, (long) parseD(v));
                }
                try { db.insert(tbl, null, cv); } catch (Exception ignored) {}
            }
        }
        return true;
    } catch (Exception e) { return false; }
}

void doBackupExport() {
    try {
        String json = exportBackupJson();
        File dir = getExternalFilesDir(null);
        File f = new File(dir, "nora_backup_" + System.currentTimeMillis() + ".json");
        FileOutputStream fos = new FileOutputStream(f);
        fos.write(json.getBytes("UTF-8"));
        fos.close();
        pf.edit().putLong("last_backup", System.currentTimeMillis()).apply();
        toast("بکاپ ذخیره شد: " + f.getName());
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_STREAM, Uri.fromFile(f));
        share.putExtra(Intent.EXTRA_TEXT, json);
        startActivity(Intent.createChooser(share, "اشتراک بکاپ"));
    } catch (Exception e) { toast("خطا در ذخیره بکاپ"); }
}

void doBackupImport() {
    try {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        startActivityForResult(intent, BACKUP_FILE_REQ);
    } catch (Exception e) { toast("خطا در بازکردن انتخابگر فایل"); }
}

void checkAutoBackupAndNotifications() {
    try {
        boolean auto = pf.getBoolean("auto_backup", false);
        if (auto) {
            long last = pf.getLong("last_backup", 0);
            if (System.currentTimeMillis() - last > 24L * 60L * 60L * 1000L) {
                doBackupExportSilent();
            }
        }
    } catch (Exception ignored) {}
}

void doBackupExportSilent() {
    try {
        String json = exportBackupJson();
        File dir = getExternalFilesDir(null);
        File f = new File(dir, "nora_backup_auto_" + System.currentTimeMillis() + ".json");
        FileOutputStream fos = new FileOutputStream(f);
        fos.write(json.getBytes("UTF-8"));
        fos.close();
        pf.edit().putLong("last_backup", System.currentTimeMillis()).apply();
    } catch (Exception ignored) {}
}LinearLayout sectionHeader(String title, String iconName) {
    LinearLayout r = row();
    r.setPadding(dp(16), dp(14), dp(16), dp(4));
    r.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));
    IconView ic = new IconView(this, iconName, MUTED);
    r.addView(ic, new LinearLayout.LayoutParams(dp(18), dp(18)));
    TextView t = tv(title, 12, MUTED, true);
    t.setPadding(dp(6), 0, 0, 0);
    r.addView(t);
    return r;
}

View iconBox(String name, int color) { return iconBox(name, color, 44, 24, 14); }

String formatCardNo(String raw) {
    String s = normalize(raw).replaceAll("[^0-9]", "");
    if (s.length() == 0) return "---- ---- ---- ----";
    StringBuilder out = new StringBuilder();
    for (int i = 0; i < s.length(); i++) {
        if (i > 0 && i % 4 == 0) out.append(" ");
        out.append(s.charAt(i));
    }
    return fa(out.toString());
}

void quickSetBrand() {
    LinearLayout b = col();
    final EditText comp = field("نام مجموعه / فروشگاه", false, pf.getString("company", ""));
    b.addView(labeled("نام مجموعه", comp), mp(8));
    final Dialog d = sheet("تعریف نام مجموعه", b);
    b.addView(btn("ذخیره", SAVE, new Runnable() {
        public void run() {
            pf.edit().putString("company", val(comp)).apply();
            logAction("تعریف نام مجموعه");
            d.dismiss(); show("home");
        }
    }), mp(12));
}

interface OnBankSelected { void onSelect(String bankId); }

void chooseBankSheet(final OnBankSelected cb) {
    LinearLayout b = col();
    b.setPadding(dp(10), dp(10), dp(10), dp(10));

    LinearLayout h = row();
    TextView title = tv("پرداخت با حساب بانکی", 15, TEXT, true);
    h.addView(title, new LinearLayout.LayoutParams(0, WRAP, 1f));
    TextView add = ctr(tv("+ افزودن حساب بانکی", 13, BLUE, true));
    click(add, new Runnable() { public void run() { newBank(); } });
    h.addView(add);
    b.addView(h, mp(10));

    b.addView(tv("مبلغ", 12, MUTED, true), mp(12));
    final EditText amt = field("مبلغ", true, "");
    b.addView(amt, mp(6));

    b.addView(tv("واریز به حساب بانکی", 12, MUTED, true), mp(14));

    final String[] chosen = {"0"};
    final ArrayList<View> cards = new ArrayList<View>();

    ArrayList<String[]> list = rows("SELECT id,name,no,owner,bal0,color,card FROM bank ORDER BY name");
    for (final String[] r : list) {
        final String id = r[0];
        final LinearLayout c = row();
        c.setPadding(dp(14), dp(14), dp(14), dp(14));
        c.setBackground(rd(CARD_BG, 16, LINE));
        c.setElevation(dp(1));

        FrameLayout logo = new FrameLayout(this);
        GradientDrawable hb = new GradientDrawable(); hb.setShape(GradientDrawable.OVAL);
        int halo = bankHaloColor(r[1]);
        hb.setColor(lighten(halo, 0.75f));
        logo.setBackground(hb);
        int logoRes = getBankLogoRes(r[1]);
        if (logoRes != 0) {
            ImageView iv = new ImageView(this);
            iv.setImageResource(logoRes);
            iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            iv.setPadding(dp(4), dp(4), dp(4), dp(4));
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(38), dp(38)); lp.gravity = Gravity.CENTER;
            logo.addView(iv, lp);
        } else {
            BankLogoView lv = new BankLogoView(this, r[1], halo);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(38), dp(38)); lp.gravity = Gravity.CENTER;
            logo.addView(lv, lp);
        }
        c.addView(logo, new LinearLayout.LayoutParams(dp(46), dp(46)));

        LinearLayout col2 = col(); col2.setPadding(dp(10), 0, 0, 0);
        TextView n = tv(bankDisplayName(r[1]), 14, TEXT, true); n.setTypeface(bankFont(r[1]));
        col2.addView(n);
        col2.addView(tv("جاری", 11, MUTED, false), mp(2));
        col2.addView(tv(money(bankBal(id)) + " ریال", 12, TEXT, true), mp(4));
        c.addView(col2, new LinearLayout.LayoutParams(0, WRAP, 1f));

        final TextView tick = ctr(tv("", 16, GREEN, true));
        c.addView(tick, new LinearLayout.LayoutParams(dp(28), dp(28)));

        click(c, new Runnable() {
            public void run() {
                for (int i = 0; i < cards.size(); i++) {
                    View v = cards.get(i);
                    v.setBackground(rd(CARD_BG, 16, LINE));
                }
                c.setBackground(rd(lighten(GREEN, 0.85f), 16, GREEN));
                chosen[0] = id;
                tick.setText("✓");
                tick.setTextColor(GREEN);
            }
        });

        cards.add(c);
        b.addView(c, mp(8));
    }

    b.addView(btn("انتخاب", SAVE, new Runnable() {
        public void run() {
            if (chosen[0].equals("0")) { toast("یک حساب انتخاب کنید"); return; }
            cb.onSelect(chosen[0]);
        }
    }), mp(14));

    sheet("پرداخت با حساب بانکی", b);
}

void shareBankInfo(final String[] b) {
    LinearLayout mb = col();
    final Dialog md = sheet("اشتراک‌گذاری اطلاعات کارت", mb);
    mb.addView(btn("اشتراک به صورت متن", NAVY2, new Runnable() {
        public void run() {
            md.dismiss();
            String text = "اطلاعات حساب:\n" +
                    "بانک: " + bankDisplayName(b[1]) + "\n" +
                    "شماره حساب: " + fa(b[2]) + "\n" +
                    (b[5] != null && b[5].length() > 0 ? "شماره کارت: " + formatCardNo(b[5]) + "\n" : "") +
                    (b[6] != null && b[6].length() > 0 ? "شبا: " + b[6].toUpperCase() + "\n" : "") +
                    "صاحب حساب: " + b[3] + "\n" +
                    "برنامه حسابداری نورا | NORA ACCOUNTING";
            Intent send = new Intent();
            send.setAction(Intent.ACTION_SEND);
            send.putExtra(Intent.EXTRA_TEXT, text);
            send.setType("text/plain");
            startActivity(Intent.createChooser(send, "ارسال اطلاعات کارت"));
        }
    }), mp(8));
    mb.addView(btn("اشتراک به صورت عکس کارت", SAVE, new Runnable() {
        public void run() { md.dismiss(); toast("در نسخه فعلی فقط اشتراک متنی فعال است"); }
    }), mp(8));
}

void transferDialog() {
    LinearLayout b = col();
    final EditText date = dateField("تاریخ", fa(today()));
    final EditText amount = field("مبلغ (ریال)", true, "");
    final Opts fromO = bankOpts();
    final Spinner fromS = fromO.spin("0");
    final Opts toO = bankOpts();
    final Spinner toS = toO.spin("0");
    final EditText note = field("توضیحات", false, "");

    b.addView(labeled("تاریخ", date), mp(8));
    b.addView(labeled("از حساب", fromS), mp(8));
    b.addView(labeled("به حساب", toS), mp(8));
    b.addView(labeled("مبلغ (ریال)", amount), mp(8));
    b.addView(labeled("توضیحات", note), mp(8));

    final Dialog d = sheet("شارژ / انتقال حساب", b);
    b.addView(btn("ثبت انتقال", SAVE, new Runnable() {
        public void run() {
            double amt = parseD(val(amount));
            if (amt <= 0) { toast("مبلغ را وارد کنید"); return; }
            String fromId = fromO.get(fromS);
            String toId = toO.get(toS);
            if (fromId.equals(toId)) { toast("حساب مبدأ و مقصد نباید یکی باشند"); return; }
            ContentValues cv = new ContentValues();
            cv.put("date", normalize(val(date)));
            cv.put("from_bank", parseD(fromId));
            cv.put("to_bank", parseD(toId));
            cv.put("amount", amt);
            cv.put("note", val(note));
            db.insert("transfers", null, cv);
            logAction("انتقال حساب: " + fromId + " -> " + toId);
            d.dismiss();
            toast("انتقال ثبت شد");
            render();
        }
    }), mp(12));
}void homeLegacy() {
    ScrollView sv = new ScrollView(this);
    LinearLayout c = col();
    c.setBackgroundColor(BG);
    c.setPadding(0, 0, 0, dp(96));
    sv.addView(c);

    // ===== هدر بالا =====
    FrameLayout hd = new FrameLayout(this);
    GradientDrawable hg = new GradientDrawable(GradientDrawable.Orientation.TR_BL, new int[]{lighten(NAVY, 0.16f), NAVY2, NAVY});
    float hrr = dp(28);
    hg.setCornerRadii(new float[]{0, 0, 0, 0, hrr, hrr, hrr, hrr});
    hd.setBackground(hg);
    hd.setPadding(dp(18), dp(16), dp(18), dp(22));

    LinearLayout hrow = row();
    LinearLayout hright = col();
    hright.addView(tv("حسابداری نورا", 20, 0xFFFFFFFF, true));
    hright.addView(tv("امروز: " + fa(today()), 11, 0xB3FFFFFF, false), mp(3));
    hrow.addView(hright, new LinearLayout.LayoutParams(0, WRAP, 1f));

    final int badgeCount = dueBadgeCount();
    FrameLayout bellWrap = new FrameLayout(this);
    GradientDrawable bgt = new GradientDrawable();
    bgt.setShape(GradientDrawable.OVAL);
    bgt.setColor(0x26FFFFFF);
    bellWrap.setBackground(bgt);
    IconView bell = new IconView(this, "bell", 0xFFFFFFFF);
    FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(dp(20), dp(20));
    blp.gravity = Gravity.CENTER;
    bellWrap.addView(bell, blp);
    if (badgeCount > 0) {
        TextView badge = ctr(tv(fa(String.valueOf(badgeCount)), 9, 0xFFFFFFFF, true));
        badge.setBackground(rd(0xFFEF4444, 9));
        FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(dp(17), dp(17));
        bp.gravity = Gravity.TOP | Gravity.END;
        bellWrap.addView(badge, bp);
    }
    click(bellWrap, new Runnable() {
        public void run() {
            if (badgeCount > 0) toast("موارد سررسید شده: " + fa(String.valueOf(badgeCount)));
            show("reminders");
        }
    });
    hrow.addView(bellWrap, new LinearLayout.LayoutParams(dp(38), dp(38)));
    LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(dp(38), dp(38));
    slp.setMargins(dp(10), 0, 0, 0);
    hrow.addView(makeHeaderSearchIcon(), slp);

    FrameLayout themeWrap = new FrameLayout(this);
    GradientDrawable tgt = new GradientDrawable();
    tgt.setShape(GradientDrawable.OVAL);
    tgt.setColor(0x26FFFFFF);
    themeWrap.setBackground(tgt);
    IconView themeIc = new IconView(this, isDarkMode ? "sun" : "moon", 0xFFFFFFFF);
    FrameLayout.LayoutParams tlp = new FrameLayout.LayoutParams(dp(20), dp(20));
    tlp.gravity = Gravity.CENTER;
    themeWrap.addView(themeIc, tlp);
    click(themeWrap, new Runnable() {
        public void run() {
            pf.edit().putBoolean("dark_mode", !isDarkMode).putBoolean("skip_lock", true).apply();
            recreate();
        }
    });
    LinearLayout.LayoutParams twlp = new LinearLayout.LayoutParams(dp(38), dp(38));
    twlp.setMargins(dp(10), 0, 0, 0);
    hrow.addView(themeWrap, twlp);

    hd.addView(hrow, new FrameLayout.LayoutParams(MATCH, WRAP));
    c.addView(hd);

    // ===== کارت بانکی (اسلایدر) =====
    final ArrayList<String[]> banks = rows("SELECT id,name,no,owner,color,card,sheba FROM bank ORDER BY id");
    banks.add(0, new String[]{"0", "صندوق", "0", "مدیر سیستم", "#2563EB", "0", ""});

    final int[] cur = {0};
    final boolean[] balanceHidden = {true};
    final Runnable[] drawCardRef = new Runnable[1];
    final LinearLayout dotsRow = row();
    dotsRow.setGravity(Gravity.CENTER);
    dotsRow.setPadding(0, dp(12), 0, 0);

    LinearLayout holderWrap = row();
    holderWrap.setPadding(dp(6), dp(14), dp(6), 0);

    FrameLayout nextWrap = new FrameLayout(this);
    GradientDrawable nbg = new GradientDrawable();
    nbg.setShape(GradientDrawable.OVAL);
    nbg.setColor(CARD_BG);
    nbg.setStroke(dp(1), LINE);
    nextWrap.setBackground(nbg);
    nextWrap.setElevation(dp(3));
    IconView nextIc = new IconView(this, "chev_down", TEXT);
    nextIc.setRotation(-90f);
    FrameLayout.LayoutParams nlp = new FrameLayout.LayoutParams(dp(16), dp(16));
    nlp.gravity = Gravity.CENTER;
    nextWrap.addView(nextIc, nlp);
    click(nextWrap, new Runnable() {
        public void run() { if (cur[0] < banks.size() - 1) { cur[0]++; if (drawCardRef[0] != null) drawCardRef[0].run(); } }
    });

    FrameLayout prevWrap = new FrameLayout(this);
    GradientDrawable pbg = new GradientDrawable();
    pbg.setShape(GradientDrawable.OVAL);
    pbg.setColor(CARD_BG);
    pbg.setStroke(dp(1), LINE);
    prevWrap.setBackground(pbg);
    prevWrap.setElevation(dp(3));
    IconView prevIc = new IconView(this, "chev_down", TEXT);
    prevIc.setRotation(90f);
    FrameLayout.LayoutParams plp = new FrameLayout.LayoutParams(dp(16), dp(16));
    plp.gravity = Gravity.CENTER;
    prevWrap.addView(prevIc, plp);
    click(prevWrap, new Runnable() {
        public void run() { if (cur[0] > 0) { cur[0]--; if (drawCardRef[0] != null) drawCardRef[0].run(); } }
    });

    final LinearLayout cardHolder = col();
    holderWrap.addView(nextWrap, new LinearLayout.LayoutParams(dp(32), dp(32)));
    holderWrap.addView(cardHolder, wt(1, 4, 0, 4, 0));
    holderWrap.addView(prevWrap, new LinearLayout.LayoutParams(dp(32), dp(32)));

    drawCardRef[0] = new Runnable() {
        public void run() {
            final MainActivity act = MainActivity.this;
            cardHolder.removeAllViews();
            dotsRow.removeAllViews();

            final String[] b = banks.get(cur[0]);
            boolean isCash = b[0].equals("0");
            String hex = isCash ? "#2563EB" : (b[4] == null || b[4].length() == 0 ? "#2563EB" : b[4]);
            int c1;
            try { c1 = Color.parseColor(hex); } catch (Exception e) { c1 = 0xFF2563EB; }
            int c2 = lighten(c1, 0.38f);
            int halo = isCash ? 0xFF16A34A : bankHaloColor(b[1]);

            FrameLayout card = new FrameLayout(act);
            GradientDrawable cb = new GradientDrawable(GradientDrawable.Orientation.BL_TR, new int[]{c2, c1});
            cb.setCornerRadius(dp(24));
            card.setBackground(cb);
            card.setClipToOutline(true);
            card.setElevation(dp(8));

            // پس‌زمینه کارت: تصویر اختصاصی بانک در صورت وجود، وگرنه طرح خودکار
            int bgRes = isCash ? 0 : getBankCardBgRes(b[1]);
            if (bgRes != 0) {
                ImageView bgIv = new ImageView(act);
                bgIv.setImageResource(bgRes);
                bgIv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                card.addView(bgIv, new FrameLayout.LayoutParams(MATCH, MATCH));
            } else {
                CardArtView art = new CardArtView(act, b[1], c1, c2);
                card.addView(art, new FrameLayout.LayoutParams(MATCH, MATCH));
            }

            LinearLayout cc = new LinearLayout(act);
            cc.setOrientation(LinearLayout.VERTICAL);
            cc.setPadding(dp(16), dp(14), dp(16), dp(14));

            // ردیف ۱: لوگو + نام بانک
            LinearLayout r1 = new LinearLayout(act);
            r1.setOrientation(LinearLayout.HORIZONTAL);
            r1.setGravity(Gravity.CENTER_VERTICAL);
            FrameLayout logoWrap = new FrameLayout(act);
            GradientDrawable lgb = new GradientDrawable();
            lgb.setShape(GradientDrawable.OVAL);
            lgb.setColor(0xF5FFFFFF);
            logoWrap.setBackground(lgb);
            int logoRes = getBankLogoRes(b[1]);
            if (logoRes != 0) {
                ImageView iv = new ImageView(act);
                iv.setImageResource(logoRes);
                iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                iv.setPadding(dp(4), dp(4), dp(4), dp(4));
                FrameLayout.LayoutParams llp = new FrameLayout.LayoutParams(dp(38), dp(38));
                llp.gravity = Gravity.CENTER;
                logoWrap.addView(iv, llp);
            } else {
                BankLogoView logoV2 = new BankLogoView(act, b[1], halo);
                FrameLayout.LayoutParams llp = new FrameLayout.LayoutParams(dp(34), dp(34));
                llp.gravity = Gravity.CENTER;
                logoWrap.addView(logoV2, llp);
            }
            r1.addView(logoWrap, new LinearLayout.LayoutParams(dp(44), dp(44)));

            LinearLayout nc = new LinearLayout(act);
            nc.setOrientation(LinearLayout.VERTICAL);
            TextView bn = tv(isCash ? "صندوق" : bankDisplayName(b[1]), 16, 0xFFFFFFFF, true);
            bn.setTypeface(bankFont(b[1]));
            nc.addView(bn);
            nc.addView(tv(isCash ? "حساب نقدی" : "شماره حساب: " + fa(b[2]), 11, 0xCCFFFFFF, false), mp(3));
            LinearLayout.LayoutParams nclp = new LinearLayout.LayoutParams(0, WRAP, 1f);
            nclp.setMargins(dp(10), 0, 0, 0);
            r1.addView(nc, nclp);
            cc.addView(r1);

            // ردیف ۲: چیپ
            LinearLayout r2 = new LinearLayout(act);
            r2.setOrientation(LinearLayout.HORIZONTAL);
            r2.setGravity(Gravity.CENTER_VERTICAL);
            r2.setPadding(0, dp(12), 0, 0);
            r2.addView(new ChipView(act), new LinearLayout.LayoutParams(dp(46), dp(33)));
            cc.addView(r2);

            // ردیف ۳: صاحب حساب + شماره کارت
            LinearLayout r3 = new LinearLayout(act);
            r3.setOrientation(LinearLayout.HORIZONTAL);
            r3.setPadding(0, dp(12), 0, 0);
            r3.addView(cardField("صاحب حساب", (b[3] == null || b[3].length() == 0) ? "—" : b[3], 13), new LinearLayout.LayoutParams(0, WRAP, 1f));
            r3.addView(cardField("شماره کارت", (b[5] == null || b[5].length() == 0) ? "—" : formatCardNo(b[5]), 13), new LinearLayout.LayoutParams(0, WRAP, 1.15f));
            cc.addView(r3);

            // ردیف ۴: شبا + موجودی
            LinearLayout r4 = new LinearLayout(act);
            r4.setOrientation(LinearLayout.HORIZONTAL);
            r4.setPadding(0, dp(10), 0, 0);
            String shebaTxt = isCash ? "—" : (b[6] == null || b[6].length() == 0 ? "—" : b[6].toUpperCase());
            r4.addView(cardField("شماره شبا", shebaTxt, 10), new LinearLayout.LayoutParams(0, WRAP, 1f));
            cc.addView(r4);

            LinearLayout balRow = new LinearLayout(act);
            balRow.setOrientation(LinearLayout.HORIZONTAL);
            balRow.setGravity(Gravity.CENTER_VERTICAL);
            balRow.setPadding(0, dp(14), 0, 0);

            final TextView balTv = tv(balanceHidden[0] ? "••••••••" : money(bankBal(b[0])) + " ریال", 17, 0xFFFFFFFF, true);
            balRow.addView(balTv, new LinearLayout.LayoutParams(0, WRAP, 1f));

            final IconView eye = new IconView(act, balanceHidden[0] ? "eye_off" : "eye", 0xFFFFFFFF);
            click(eye, new Runnable() {
                public void run() {
                    balanceHidden[0] = !balanceHidden[0];
                    eye.name = balanceHidden[0] ? "eye_off" : "eye";
                    eye.invalidate();
                    balTv.setText(balanceHidden[0] ? "••••••••" : money(bankBal(b[0])) + " ریال");
                }
            });
            balRow.addView(eye, new LinearLayout.LayoutParams(dp(22), dp(22)));

            IconView shareIc = new IconView(act, "share", 0xFFFFFFFF);
            click(shareIc, new Runnable() { public void run() { shareBankInfo(b); } });
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(dp(22), dp(22));
            slp.setMargins(dp(12), 0, 0, 0);
            balRow.addView(shareIc, slp);
            cc.addView(balRow);

            LinearLayout bot = new LinearLayout(act);
            bot.setOrientation(LinearLayout.HORIZONTAL);
            bot.setGravity(Gravity.CENTER_VERTICAL);
            bot.setPadding(0, dp(12), 0, 0);
            TextView stmtBtn = ctr(tv("‹ صورت‌حساب", 12, 0xFFFFFFFF, true));
            click(stmtBtn, new Runnable() { public void run() { show("stmt"); } });
            bot.addView(stmtBtn, new LinearLayout.LayoutParams(0, WRAP, 1f));

            TextView detBtn = ctr(tv("جزئیات ⋮", 12, 0xFFFFFFFF, true));
            click(detBtn, new Runnable() {
                public void run() { if (b[0].equals("0")) show("bank"); else bankDetail(b[0]); }
            });
            bot.addView(detBtn);
            cc.addView(bot);

            card.addView(cc, new FrameLayout.LayoutParams(MATCH, WRAP));
            cardHolder.addView(card, new LinearLayout.LayoutParams(MATCH, WRAP));

            // نقطه‌ها + موجودی کل
            for (int i = 0; i < banks.size(); i++) {
                TextView d = new TextView(act);
                GradientDrawable dg = new GradientDrawable();
                dg.setShape(GradientDrawable.OVAL);
                dg.setColor(i == cur[0] ? TEAL : LINE);
                d.setBackground(dg);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(8), dp(8));
                dlp.setMargins(dp(4), 0, dp(4), 0);
                dotsRow.addView(d, dlp);
            }
            LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(WRAP, WRAP);
            vlp.setMargins(dp(10), 0, 0, 0);
            dotsRow.addView(tv(balanceHidden[0] ? "••••" : money(sumBanks()) + " ریال", 12, MUTED, true), vlp);
        }
    };
    drawCardRef[0].run();

    final float[] downX = {0};
    cardHolder.setOnTouchListener(new View.OnTouchListener() {
        public boolean onTouch(View v, MotionEvent e) {
            if (e.getAction() == MotionEvent.ACTION_DOWN) { downX[0] = e.getX(); return true; }
            if (e.getAction() == MotionEvent.ACTION_UP) {
                float dx = e.getX() - downX[0];
                if (dx > dp(40) && cur[0] > 0) { cur[0]--; if (drawCardRef[0] != null) drawCardRef[0].run(); }
                else if (dx < -dp(40) && cur[0] < banks.size() - 1) { cur[0]++; if (drawCardRef[0] != null) drawCardRef[0].run(); }
                return true;
            }
            return false;
        }
    });

    c.addView(holderWrap);
    c.addView(dotsRow);

    // ===== شبکه خدمات (۴ ستونی) =====
    c.addView(sectionHeader("خدمات", "star"));
    LinearLayout grid = col();
    grid.setPadding(dp(8), dp(2), dp(8), 0);

    String[][] tiles = {
            {"tag", "فروش", "#0E7490", "sale"},
            {"cart", "خرید", "#2563EB", "purchase"},
            {"swap", "دریافت و پرداخت", "#1D4ED8", "payall"},
            {"undo", "برگشت از فروش", "#B45309", "sale_return"},
            {"up", "پرداختی", "#C2410C", "pay"},
            {"down", "دریافتی", "#0F766E", "receive"},
            {"chart", "سود و زیان", "#7C3AED", "pl"},
            {"redo", "برگشت از خرید", "#A16207", "purchase_return"},
            {"scale", "راس‌گیری", "#6D28D9", "rasg"},
            {"doc", "صورت‌حساب", "#1D4ED8", "stmt"},
            {"list", "اسناد", "#B45309", "doc"},
            {"cheque", "چک‌ها", "#059669", "chq"},
            {"box", "کالا و انبار", "#0E7490", "prod"},
            {"gear", "تنظیمات", "#64748B", "settings"},
            {"archive", "انبارداری", "#0F766E", "wh"},
            {"bank", "بانک‌ها", "#1E3A8A", "bank"}
    };

    for (int i = 0; i < tiles.length; i += 4) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        for (int j = 0; j < 4; j++) {
            if (i + j >= tiles.length) break;
            final String[] t = tiles[i + j];
            LinearLayout tile = col();
            tile.setGravity(Gravity.CENTER);
            tile.setPadding(dp(4), dp(10), dp(4), dp(10));
            GradientDrawable tg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{CARD_BG, lighten(Color.parseColor(t[2]), 0.90f)});
            tg.setCornerRadius(dp(18));
            tg.setStroke(dp(1), LINE);
            tile.setBackground(tg);
            tile.setElevation(dp(2));
            tile.addView(iconBox(t[0], Color.parseColor(t[2]), 34, 20, 12));
            TextView lb = ctr(tv(t[1], 10, TEXT, true));
            lb.setPadding(0, dp(6), 0, 0);
            lb.setMaxLines(2);
            lb.setLineSpacing(0f, 0.9f);
            tile.addView(lb);
            click(tile, new Runnable() {
                public void run() {
                    String a = t[3];
                    if (a.equals("wh")) { prodTab = "wh"; show("prod"); }
                    else if (a.equals("payall")) { payTab = "receive"; show("pay"); }
                    else open(a);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(88), 1f);
            lp.setMargins(dp(4), dp(4), dp(4), dp(4));
            r.addView(tile, lp);
        }
        grid.addView(r, mp(6));
    }
    c.addView(grid);

    frame = new FrameLayout(this);
    frame.addView(sv);
    end();
}

View statMini(String label, String value, int color) {
    LinearLayout c = col();
    c.setPadding(dp(10), dp(8), dp(10), dp(8));
    c.setBackground(rd(CARD_BG, 14, LINE));
    c.addView(tv(label, 11, MUTED, false));
    TextView v = tv(value, 14, color, true);
    v.setPadding(0, dp(2), 0, 0);
    c.addView(v);
    return c;
}

View menuCard(String iconName, String title, final String key) {
    LinearLayout c = row();
    c.setPadding(dp(10), dp(12), dp(10), dp(12));
    c.setBackground(rd(CARD_BG, 16, LINE));
    c.setElevation(dp(2));
    c.addView(iconBox(iconName, TEAL, 40, 22, 14));
    TextView t = tv(title, 12, TEXT, true);
    t.setPadding(dp(8), 0, 0, 0);
    c.addView(t, new LinearLayout.LayoutParams(0, WRAP, 1f));
    click(c, new Runnable() { public void run() { show(key); } });
    return c;
}void inv() {
    LinearLayout b = begin("فاکتورها", false);
    b.addView(chipRow(
            new String[]{"همه", "فروش", "خرید", "برگشت از فروش", "برگشت از خرید"},
            new String[]{"all", "sale", "purchase", "sale_return", "purchase_return"},
            invFilter, 0));

    Opts po = partyOpts("کلیه افراد");
    Spinner ps = po.spin(fv[0]);
    b.addView(ps, mp(6));

    String sql = "SELECT i.id,i.type,i.num,i.date,i.total,COALESCE(p.name,'') " +
            "FROM inv i LEFT JOIN party p ON p.id=i.party WHERE 1=1";
    if (!invFilter.equals("all")) sql += " AND i.type='" + invFilter + "'";
    if (!fv[0].equals("0")) sql += " AND i.party=" + (int) parseD(fv[0]);
    sql += " ORDER BY i.id DESC";

    ArrayList<String[]> list = rows(sql);
    double total = 0;
    if (list.size() == 0) b.addView(empty("فاکتوری یافت نشد"));

    for (final String[] r : list) {
        total += parseD(r[4]);
        boolean neg = r[1].equals("sale_return") || r[1].equals("purchase");
        b.addView(itemCard(typeName(r[1]) + " شماره " + fa(r[2]) + (r[5].length() > 0 ? " - " + r[5] : ""),
                fa(r[3]), money(parseD(r[4])), neg ? RED : GREEN, new Runnable() {
                    public void run() { invDetail(r[0]); }
                }), mp(8));
    }

    String lab = invFilter.equals("all") ? "جمع کل فاکتورها (ریال)" : "جمع " + typeName(invFilter) + " (ریال)";
    bottomBar(lab, total, GREEN, 0xFFDCFCE7, new Runnable() {
        public void run() {
            if (!invFilter.equals("all")) {
                if ((invFilter.equals("sale_return") || invFilter.equals("purchase_return"))
                        && !hasAnyInvoiceForReturn(invFilter)) {
                    showSnack("خطا: ابتدا باید فاکتور " + (invFilter.equals("sale_return") ? "فروش" : "خرید") + " ثبت کنید");
                    return;
                }
                newInvoice(invFilter);
            } else {
                LinearLayout mb = col();
                final Dialog md = sheet("فاکتور جدید", mb);
                mb.addView(btn("فروش", SAVE, new Runnable() { public void run() { md.dismiss(); newInvoice("sale"); } }), mp(8));
                mb.addView(btn("خرید", SAVE, new Runnable() { public void run() { md.dismiss(); newInvoice("purchase"); } }), mp(8));
                mb.addView(btn("برگشت از فروش", RED, new Runnable() { public void run() { md.dismiss(); newInvoice("sale_return"); } }), mp(8));
                mb.addView(btn("برگشت از خرید", RED, new Runnable() { public void run() { md.dismiss(); newInvoice("purchase_return"); } }), mp(8));
            }
        }
    });
    end();
}

boolean hasAnyInvoiceForReturn(String retType) {
    String base = retType.equals("sale_return") ? "sale" : "purchase";
    return num("SELECT COUNT(*) FROM inv WHERE type=?", base) > 0;
}

void newInvoice(String type) {
    if ((type.equals("sale_return") || type.equals("purchase_return")) && !hasAnyInvoiceForReturn(type)) {
        showSnack("خطا: ابتدا باید فاکتور " + (type.equals("sale_return") ? "فروش" : "خرید") + " ثبت کنید");
        return;
    }
    invType = type;
    items.clear();
    show("invform");
}

void invDetail(final String id) {
    ArrayList<String[]> a = rows("SELECT i.type,i.num,i.date,i.total,i.note,COALESCE(p.name,'-'),i.pay_method,i.due_date FROM inv i LEFT JOIN party p ON p.id=i.party WHERE i.id=?", id);
    if (a.size() == 0) return;
    String[] h = a.get(0);

    LinearLayout b = col();
    b.addView(tv("طرف حساب: " + h[5], 14, TEXT, true));
    b.addView(tv("تاریخ: " + fa(h[2]), 13, MUTED, false));

    if (h[6] != null && h[6].length() > 0) b.addView(tv("روش پرداخت: " + h[6] + (h[7].length() > 0 ? " (سررسید: " + fa(h[7]) + ")" : ""), 13, TEXT, false), mp(4));
    if (h[4].length() > 0) b.addView(tv("توضیحات: " + h[4], 13, MUTED, false), mp(4));

    LinearLayout pRow = row();
    pRow.addView(btn("نمایش در برنامه", NAVY2, new Runnable() { public void run() { showInvoiceTable(id); } }), wt(1, 0, 0, 4, 0));
    pRow.addView(btn("چاپ / PDF", SAVE, new Runnable() { public void run() { printPdf("فاکتور " + typeName(h[0]), invoiceLines(id)); } }), wt(1, 4, 0, 0, 0));
    b.addView(pRow, mp(10));

    b.addView(tv("اقلام:", 13, TEXT, true), mp(10));
    for (String[] r : rows("SELECT name,qty,price FROM item WHERE inv=?", id)) {
        b.addView(tv("• " + r[0] + "  |  " + fa(qtyStr(parseD(r[1]))) + " × " + money(parseD(r[2])), 13, TEXT, false), mp(3));
    }

    TextView t = tv("جمع کل: " + money(parseD(h[3])) + " ریال", 15, SAVE, true);
    t.setPadding(0, dp(12), 0, 0);
    b.addView(t);

    final Dialog[] dd = new Dialog[1];
    b.addView(btn("حذف فاکتور", RED, new Runnable() {
        public void run() {
            dd[0].dismiss();
            confirm("این فاکتور حذف شود؟", new Runnable() {
                public void run() {
                    logAction("حذف فاکتور " + id);
                    exec("DELETE FROM item WHERE inv=?", id);
                    exec("DELETE FROM inv WHERE id=?", id);
                    render();
                }
            });
        }
    }), mp(14));

    dd[0] = sheet(typeName(h[0]) + " شماره " + fa(h[1]), b);
}

void showInvoiceTable(String id) {
    ArrayList<String[]> h = rows("SELECT i.type,i.num,i.date,i.total,i.note,COALESCE(p.name,'-'),COALESCE(p.phone,''),COALESCE(p.addr,'') FROM inv i LEFT JOIN party p ON p.id=i.party WHERE i.id=?", id);
    if (h.size() == 0) return;
    String[] x = h.get(0);

    LinearLayout b = col();
    b.setBackgroundColor(0xFFFFFFFF);
    b.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    b.setPadding(dp(10), dp(10), dp(10), dp(10));

    // هدر فاکتور (وسط: عنوان + نام فروشگاه)
    LinearLayout hdrTop = col();
    hdrTop.setGravity(Gravity.CENTER);
    hdrTop.addView(ctr(tv("فاکتور " + typeName(x[0]), 18, 0xFF0E7C7B, true)));
    String brand = pf.getString("company", "حسابداری نورا");
    hdrTop.addView(ctr(tv(brand, 13, MUTED, true)), mp(2));
    b.addView(hdrTop, mp(4));

    // اطلاعات مشتری و تاریخ (دو ستون)
    LinearLayout metaRow = row();
    metaRow.setPadding(dp(8), dp(8), dp(8), dp(8));
    metaRow.setBackground(rd(0xFFF0F9F9, 8));
    LinearLayout colRight = col();
    colRight.addView(tv((x[0].equals("sale") ? "صورت حساب آقای/خانم: " : "تأمین‌کننده: ") + x[5], 11, TEXT, true));
    if (x[6].length() > 0) colRight.addView(tv("تلفن/موبایل: " + fa(x[6]), 10, MUTED, false), mp(2));
    if (x[7].length() > 0) colRight.addView(tv("آدرس: " + x[7], 10, MUTED, false), mp(2));
    metaRow.addView(colRight, new LinearLayout.LayoutParams(0, WRAP, 1.5f));

    LinearLayout colLeft = col();
    colLeft.setGravity(Gravity.END);
    colLeft.addView(tv("تاریخ: " + fa(x[2]), 11, TEXT, true));
    colLeft.addView(tv("شماره فاکتور: " + fa(x[1]), 11, TEXT, true), mp(2));
    metaRow.addView(colLeft, new LinearLayout.LayoutParams(0, WRAP, 1f));
    b.addView(metaRow, mp(6));

    // جدول اقلام مطابق عکس
    LinearLayout hdr = row();
    hdr.setBackground(rd(0xFF0E7C7B, 6));
    hdr.setPadding(dp(4), dp(7), dp(4), dp(7));
    hdr.addView(tv("ردیف", 9, 0xFFFFFFFF, true), wt(0.5f, 2, 0, 2, 0));
    hdr.addView(tv("کد کالا/خدمات", 9, 0xFFFFFFFF, true), wt(1.2f, 2, 0, 2, 0));
    hdr.addView(tv("نام کالا/خدمات", 9, 0xFFFFFFFF, true), wt(2.2f, 2, 0, 2, 0));
    hdr.addView(tv("تعداد/مقدار", 9, 0xFFFFFFFF, true), wt(0.8f, 2, 0, 2, 0));
    hdr.addView(tv("بهای واحد", 9, 0xFFFFFFFF, true), wt(1.2f, 2, 0, 2, 0));
    hdr.addView(tv("مبلغ کل", 9, 0xFFFFFFFF, true), wt(1.2f, 2, 0, 2, 0));
    hdr.addView(tv("شرح کالا", 9, 0xFFFFFFFF, true), wt(1.3f, 2, 0, 2, 0));
    b.addView(hdr, mp(8));

    int idx = 1;
    for (String[] r : rows("SELECT name,qty,price,prod FROM item WHERE inv=?", id)) {
        String code = "";
        try { code = rows("SELECT code FROM product WHERE id=?", r[3]).get(0)[0]; } catch (Exception ignored) {}
        double q = parseD(r[1]), p = parseD(r[2]);
        LinearLayout rw = row();
        rw.setPadding(dp(4), dp(6), dp(4), dp(6));
        rw.setBackground(rd(idx % 2 == 0 ? 0xFFF0F9F9 : 0xFFFFFFFF, 2));
        rw.addView(tv(fa(String.valueOf(idx)), 9, TEXT, false), wt(0.5f, 2, 0, 2, 0));
        rw.addView(tv(code, 9, TEXT, false), wt(1.2f, 2, 0, 2, 0));
        rw.addView(tv(r[0], 9, TEXT, false), wt(2.2f, 2, 0, 2, 0));
        rw.addView(tv(fa(qtyStr(q)), 9, TEXT, false), wt(0.8f, 2, 0, 2, 0));
        rw.addView(tv(money(p), 9, TEXT, false), wt(1.2f, 2, 0, 2, 0));
        rw.addView(tv(money(q * p), 9, TEXT, true), wt(1.2f, 2, 0, 2, 0));
        rw.addView(tv("-", 9, TEXT, false), wt(1.3f, 2, 0, 2, 0));
        b.addView(rw);
        View line = new View(this); line.setBackgroundColor(LINE);
        b.addView(line, new LinearLayout.LayoutParams(MATCH, 1));
        idx++;
    }

    double total = parseD(x[3]);
    LinearLayout totalsBox = col();
    totalsBox.setBackground(rd(0xFFFFFFFF, 8, LINE));
    totalsBox.setPadding(dp(8), dp(8), dp(8), dp(8));

    LinearLayout r1 = row();
    r1.addView(tv("جمع کل فاکتور", 11, TEXT, true), new LinearLayout.LayoutParams(0, WRAP, 1f));
    r1.addView(tv(money(total), 12, TEXT, true));
    totalsBox.addView(r1, mp(4));

    LinearLayout r2 = row();
    r2.addView(tv("مالیات بر ارزش افزوده", 11, TEXT, true), new LinearLayout.LayoutParams(0, WRAP, 1f));
    r2.addView(tv("۰", 12, TEXT, true));
    totalsBox.addView(r2, mp(4));

    LinearLayout r3 = row();
    r3.addView(tv("تخفیف", 11, TEXT, true), new LinearLayout.LayoutParams(0, WRAP, 1f));
    r3.addView(tv("۰", 12, TEXT, true));
    totalsBox.addView(r3, mp(4));

    LinearLayout r4 = row();
    r4.addView(tv("مبلغ قابل پرداخت", 11, TEXT, true), new LinearLayout.LayoutParams(0, WRAP, 1f));
    r4.addView(tv(money(total), 12, SAVE, true));
    totalsBox.addView(r4, mp(4));

    LinearLayout r5 = row();
    r5.addView(tv("مبلغ قابل پرداخت به حروف", 11, TEXT, true), new LinearLayout.LayoutParams(0, WRAP, 1.2f));
    r5.addView(tv(numberToWords(total), 10, TEXT, false), new LinearLayout.LayoutParams(0, WRAP, 1.8f));
    totalsBox.addView(r5, mp(4));

    b.addView(totalsBox, mp(8));

    if (x[4].length() > 0) b.addView(tv("توضیحات: " + x[4], 11, MUTED, false), mp(8));

    LinearLayout sign = row();
    sign.setPadding(dp(6), dp(20), dp(6), dp(6));
    sign.addView(ctr(tv("امضاء فروشنده", 11, MUTED, true)), wt(1, 0, 0, 4, 0));
    sign.addView(ctr(tv("امضاء خریدار", 11, MUTED, true)), wt(1, 4, 0, 0, 0));
    b.addView(sign);

    b.addView(ctr(tv("نرم‌افزار حسابداری نورا | NORA ACCOUNTING", 10, 0xFF0E7C7B, true)), mp(10));

    sheet("نمایش فاکتور", b);
}ArrayList<String> invoiceLines(String id) {
    ArrayList<String> out = new ArrayList<String>();
    ArrayList<String[]> h = rows("SELECT i.type,i.num,i.date,i.total,i.note,COALESCE(p.name,'-'),COALESCE(p.phone,''),COALESCE(p.addr,'') FROM inv i LEFT JOIN party p ON p.id=i.party WHERE i.id=?", id);
    if (h.size() == 0) return out;
    String[] x = h.get(0);

    String brand = pf.getString("company", "حسابداری نورا");
    out.add("============================== فاکتور " + typeName(x[0]) + " ==============================");
    out.add("فروشگاه/مجموعه: " + brand);
    out.add("تاریخ: " + fa(x[2]) + "                                        شماره فاکتور: " + fa(x[1]));
    out.add((x[0].equals("sale") ? "مشتری: " : "تأمین‌کننده: ") + x[5] + (x[6].length() > 0 ? "   تلفن: " + fa(x[6]) : ""));
    if (x[7].length() > 0) out.add("آدرس: " + x[7]);
    out.add("----------------------------------------------------------------------------------------------------");
    out.add("ردیف | کد کالا/خدمات | نام کالا/خدمات | تعداد/مقدار | بهای واحد | مبلغ کل | شرح کالا");
    out.add("----------------------------------------------------------------------------------------------------");

    int rowIdx = 1;
    for (String[] r : rows("SELECT name,qty,price,prod FROM item WHERE inv=?", id)) {
        String code = "";
        try { code = rows("SELECT code FROM product WHERE id=?", r[3]).get(0)[0]; } catch (Exception ignored) {}
        double q = parseD(r[1]), p = parseD(r[2]);
        double sum = q * p;
        out.add(rowIdx + " | " + code + " | " + r[0] + " | " + fa(qtyStr(q)) + " | " + money(p) + " | " + money(sum) + " | -");
        rowIdx++;
    }
    out.add("----------------------------------------------------------------------------------------------------");

    double total = parseD(x[3]);
    out.add("جمع کل فاکتور: " + money(total) + " ریال");
    out.add("مالیات بر ارزش افزوده: ۰");
    out.add("تخفیف: ۰");
    out.add("مبلغ قابل پرداخت: " + money(total) + " ریال");
    out.add("مبلغ قابل پرداخت به حروف: " + numberToWords(total));
    out.add("----------------------------------------------------------------------------------------------------");
    if (x[4].length() > 0) out.add("توضیحات: " + x[4]);
    out.add("");
    out.add("امضاء فروشنده:                                            امضاء خریدار:");
    out.add("");
    out.add("حسابداری نورا | NORA ACCOUNTING");
    return out;
}

void invForm() {
    LinearLayout b = begin(typeName(invType) + " جدید", true);

    final EditText eDate = dateField("تاریخ", fa(today()));
    final EditText eNum = field("شماره", true, String.valueOf(nextNum(invType)));
    eNum.setTag("ignore_grouping");

    final Opts po = partyOpts(invType.startsWith("sale") ? "انتخاب مشتری" : "انتخاب تأمین‌کننده");
    final Spinner ps = po.spin("0");
    final EditText eNote = field("توضیحات اختیاری", false, "");

    LinearLayout card = col();
    card.setPadding(dp(14), dp(10), dp(14), dp(14));
    card.setBackground(rd(CARD_BG, 16, LINE));
    card.addView(row2(labeled("تاریخ", eDate), labeled("شماره", eNum)), mp(8));
    card.addView(labeled(invType.startsWith("sale") ? "مشتری" : "تأمین‌کننده", ps), mp(10));
    card.addView(labeled("توضیحات", eNote), mp(10));

    // دکمه + برای افزودن سریع مشتری/تأمین‌کننده
    TextView addPartyBtn = ctr(tv("+ افزودن " + (invType.startsWith("sale") ? "مشتری جدید" : "تأمین‌کننده جدید"), 12, BLUE, true));
    addPartyBtn.setPadding(dp(8), dp(4), dp(8), dp(4));
    click(addPartyBtn, new Runnable() { public void run() { newParty(); } });
    card.addView(addPartyBtn, mp(4));

    final boolean[] enablePayment = {pf.getBoolean("enable_payment", false) && (invType.equals("sale") || invType.equals("purchase"))};
    final ArrayList<String> methods = toList("نقدی", "چکی", "ترکیبی (نقدی - چکی)");
    final Spinner spMethod = styledSpinner(methods, 0);
    final EditText eDue = dateField("تاریخ سررسید", fa(today()));

    if (enablePayment[0]) {
        card.addView(labeled("روش پرداخت", spMethod), mp(10));
        card.addView(labeled("تاریخ سررسید", eDue), mp(10));
    }

    final LinearLayout whBlock = col();
    final Opts wo = new Opts("0", "انتخاب انبار");
    for (String[] r : rows("SELECT id,name FROM warehouse")) wo.add(r[0], r[1]);
    final Spinner spWh = wo.spin("0");
    if (invType.contains("return")) {
        whBlock.addView(labeled("برگشت در کدام انبار؟", spWh), mp(10));
        card.addView(whBlock);
    }
    b.addView(card);

    tbl = col();
    tbl.setBackground(rd(CARD_BG, 12, LINE));
    b.addView(tbl, mp(12));

    LinearLayout tot = row();
    tot.setPadding(dp(14), dp(12), dp(14), dp(12));
    tot.setBackground(rd(0xFFCCFBF1, 12));
    tot.addView(tv("جمع کل (ریال)", 13, SAVE, true), new LinearLayout.LayoutParams(0, WRAP, 1f));
    totTv = tv("۰", 15, SAVE, true);
    tot.addView(totTv);
    b.addView(tot, mp(6));
    renderItems();

    LinearLayout add = col();
    add.setPadding(dp(14), dp(10), dp(14), dp(14));
    add.setBackground(rd(CARD_BG, 16, LINE));

    final Opts prods = new Opts("0", "انتخاب کالا / خدمات");
    for (String[] r : rows("SELECT id,name,price FROM product ORDER BY name")) prods.add(r[0], r[1], r[2]);
    final Spinner sp = prods.spin("0");
    final EditText eQty = field("تعداد", true, "1");
    final EditText ePrice = field("فی (ریال)", true, "");

    sp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
        public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
            if (pos > 0) ePrice.setText(numStr(parseD(prods.ex.get(pos))));
        }
        public void onNothingSelected(AdapterView<?> p) { }
    });

    add.addView(labeled("نام کالا / خدمات", sp), mp(8));
    add.addView(row2(labeled("تعداد", eQty), labeled("فی (ریال)", ePrice)), mp(10));

    add.addView(btn("افزودن ردیف", SAVE, new Runnable() {
        public void run() {
            String pid = prods.get(sp);
            if (pid.equals("0")) { toast("کالا را انتخاب کنید"); return; }
            double q = parseD(val(eQty));
            if (q <= 0) { toast("تعداد را وارد کنید"); return; }

            if (invType.equals("sale")) {
                double avail = productStock(pid);
                if (avail < q) {
                    showSnack("خطا: موجودی کافی نیست. موجودی فعلی: " + fa(qtyStr(avail)));
                    return;
                }
            }

            if (invType.equals("purchase_return") || invType.equals("sale_return")) {
                double maxRet = maxReturnQty(pid, invType);
                if (maxRet <= 0) {
                    showSnack("خطا: امکان برگشت برای این کالا وجود ندارد (فاکتور " + (invType.equals("purchase_return") ? "خرید" : "فروش") + " ثبت نشده)");
                    return;
                }
                if (q > maxRet) {
                    showSnack("خطا: حداکثر تعداد قابل برگشت: " + fa(qtyStr(maxRet)));
                    return;
                }
            }

            items.add(new String[]{pid, prods.names.get(sp.getSelectedItemPosition()), String.valueOf(q), String.valueOf(parseD(val(ePrice)))});
            renderItems();
            eQty.setText("1");
            sp.setSelection(0);
            ePrice.setText("");
        }
    }), mp(12));
    b.addView(add, mp(12));

    b.addView(btn("ذخیره فاکتور", SAVE, new Runnable() {
        public void run() {
            if (items.size() == 0) { toast("حداقل یک ردیف اضافه کنید"); return; }

            if (invType.equals("sale")) {
                for (String[] it : items) {
                    double avail = productStock(it[0]);
                    double want = parseD(it[2]);
                    if (avail < want) {
                        showSnack("خطا: موجودی کالا «" + it[1] + "» کافی نیست");
                        return;
                    }
                }
            }

            if (invType.equals("sale_return") || invType.equals("purchase_return")) {
                for (String[] it : items) {
                    double maxRet = maxReturnQty(it[0], invType);
                    double want = parseD(it[2]);
                    if (want > maxRet) {
                        showSnack("خطا: تعداد برگشتی «" + it[1] + "» بیشتر از مجاز است (حداکثر " + fa(qtyStr(maxRet)) + ")");
                        return;
                    }
                }
            }

            double total = 0;
            for (String[] it : items) total += parseD(it[2]) * parseD(it[3]);

            ContentValues cv = new ContentValues();
            cv.put("type", invType);
            cv.put("num", (int) parseD(val(eNum)));
            cv.put("date", normalize(val(eDate)));
            cv.put("party", Long.parseLong(po.get(ps)));
            cv.put("note", val(eNote));
            cv.put("total", total);
            if (enablePayment[0]) {
                cv.put("pay_method", spMethod.getSelectedItem().toString());
                cv.put("due_date", normalize(val(eDue)));
            } else {
                cv.put("pay_method", "");
                cv.put("due_date", "");
            }

            long id = db.insert("inv", null, cv);
            int whId = invType.contains("return") ? (int) parseD(wo.get(spWh)) : 0;
            for (String[] it : items) {
                ContentValues c2 = new ContentValues();
                c2.put("inv", id);
                c2.put("prod", it[0]);
                c2.put("name", it[1]);
                c2.put("qty", parseD(it[2]));
                c2.put("price", parseD(it[3]));
                db.insert("item", null, c2);
            }

            logAction("ثبت فاکتور " + typeName(invType));
            items.clear();
            toast("ذخیره شد");
            show("inv");
        }
    }), mp(14));
    end();
}

double maxReturnQty(String pid, String returnType) {
    String baseType = returnType.equals("sale_return") ? "sale" : "purchase";
    double soldOrBought = num("SELECT COALESCE(SUM(item.qty),0) FROM item JOIN inv ON inv.id=item.inv WHERE item.prod=? AND inv.type=?", pid, baseType);
    String retType = returnType;
    double alreadyReturned = num("SELECT COALESCE(SUM(item.qty),0) FROM item JOIN inv ON inv.id=item.inv WHERE item.prod=? AND inv.type=?", pid, retType);
    return Math.max(0, soldOrBought - alreadyReturned);
}void renderItems() {
    if (tbl == null || totTv == null) return;
    tbl.removeAllViews();
    double total = 0;
    if (items.size() == 0) tbl.addView(empty("هنوز ردیفی اضافه نشده است"));
    for (int i = 0; i < items.size(); i++) {
        final int index = i;
        String[] it = items.get(i);
        double q = parseD(it[2]), p = parseD(it[3]);
        double sum = q * p;
        total += sum;

        LinearLayout r = row();
        r.setPadding(dp(10), dp(10), dp(10), dp(10));
        LinearLayout t = col();
        t.addView(tv(it[1], 13, TEXT, true));
        t.addView(tv(fa(qtyStr(q)) + " × " + money(p) + " ریال", 11, MUTED, false));
        r.addView(t, new LinearLayout.LayoutParams(0, WRAP, 1f));
        r.addView(tv(money(sum), 13, SAVE, true));
        click(r, new Runnable() { public void run() { items.remove(index); renderItems(); } });
        tbl.addView(r);
        View line = new View(this); line.setBackgroundColor(LINE); tbl.addView(line, new LinearLayout.LayoutParams(MATCH, dp(1)));
    }
    totTv.setText(money(total));
}

double productStock(String pid) {
    double base = num("SELECT stock0 FROM product WHERE id=?", pid);
    double purchased = num("SELECT COALESCE(SUM(item.qty),0) FROM item JOIN inv ON inv.id=item.inv WHERE item.prod=? AND inv.type='purchase'", pid);
    double sold = num("SELECT COALESCE(SUM(item.qty),0) FROM item JOIN inv ON inv.id=item.inv WHERE item.prod=? AND inv.type='sale'", pid);
    double sret = num("SELECT COALESCE(SUM(item.qty),0) FROM item JOIN inv ON inv.id=item.inv WHERE item.prod=? AND inv.type='sale_return'", pid);
    double pret = num("SELECT COALESCE(SUM(item.qty),0) FROM item JOIN inv ON inv.id=item.inv WHERE item.prod=? AND inv.type='purchase_return'", pid);
    return base + purchased - sold + sret - pret;
}

void pay() {
    LinearLayout b = begin("دریافت و پرداخت", false);
    b.addView(chipRow(new String[]{"دریافت", "پرداخت", "اسناد"}, new String[]{"receive", "pay", "doc"}, payTab, 1));

    if (payTab.equals("doc")) {
        ArrayList<String[]> docs = rows("SELECT d.id,d.date,d.descr,d.debit,d.credit,COALESCE(p.name,'-') FROM doc d LEFT JOIN party p ON p.id=d.party ORDER BY d.id DESC");
        if (docs.size() == 0) b.addView(empty("سندی ثبت نشده است"));
        for (final String[] r : docs) {
            b.addView(itemCard(r[2], fa(r[1]) + " - " + r[5], money(parseD(r[3]) + parseD(r[4])), BLUE, new Runnable() {
                public void run() { docDetail(r[0]); }
            }), mp(7));
        }
        bottomBar("جمع هزینه‌ها و اسناد", expenses(), RED, 0xFFFEE2E2, new Runnable() { public void run() { newDoc(); } });
        end();
        return;
    }

    String type = payTab;
    ArrayList<String[]> list = rows("SELECT x.id,x.date,x.amount,x.method,x.chq,x.due,x.status,COALESCE(p.name,'-'),COALESCE(b.name,'صندوق') FROM pay x LEFT JOIN party p ON p.id=x.party LEFT JOIN bank b ON b.id=x.bank WHERE x.type=? ORDER BY x.id DESC", type);
    double total = 0;
    if (list.size() == 0) b.addView(empty("موردی ثبت نشده است"));

    for (final String[] r : list) {
        total += parseD(r[2]);
        String sub = fa(r[1]) + " | " + r[7] + " | " + r[8];
        if (r[3].equals("cheque")) sub += " | چک " + fa(r[4]) + " | سررسید " + fa(r[5]);
        b.addView(itemCard((type.equals("receive") ? "دریافت" : "پرداخت") + " - " + statusName(r[6]), sub,
                money(parseD(r[2])), type.equals("receive") ? GREEN : RED, new Runnable() {
                    public void run() { payDetail(r[0]); }
                }), mp(7));
    }

    bottomBar(type.equals("receive") ? "جمع دریافت‌ها" : "جمع پرداخت‌ها", total,
            type.equals("receive") ? GREEN : RED, type.equals("receive") ? 0xFFDCFCE7 : 0xFFFEE2E2,
            new Runnable() { public void run() { newPay(type); } });
    end();
}

void newPay(final String type) {
    LinearLayout b = col();

    final EditText date = dateField("تاریخ", fa(today()));
    final EditText amount = field("مبلغ (ریال)", true, "");
    final EditText note = field("توضیحات", false, "");

    final Opts po = partyOpts("انتخاب طرف حساب");
    final Spinner party = po.spin("0");
    final Opts bo = bankOpts();
    final Spinner bank = bo.spin("0");

    final ArrayList<String> methods = toList("نقدی", "کارت‌خوان", "چک");
    final String[] methodValues = {"cash", "card", "cheque"};
    final Spinner method = styledSpinner(methods, 0);

    final LinearLayout amountBlock = labeled("مبلغ (ریال)", amount);
    final LinearLayout bankBlock = labeled("صندوق / حساب بانکی", bank);

    b.addView(labeled("تاریخ", date), mp(8));
    b.addView(labeled("طرف حساب", party), mp(8));
    b.addView(amountBlock, mp(8));
    b.addView(labeled("روش", method), mp(8));
    b.addView(bankBlock, mp(8));
    b.addView(labeled("توضیحات", note), mp(8));

    final LinearLayout chequeBlock = col();
    final LinearLayout chequeSummaryRow = row();
    final TextView chequeTotalTv = ctr(tv("", 13, SAVE, true));
    final TextView chequeRasTv = ctr(tv("", 12, TEAL, true));
    final LinearLayout chequeListBox = col();

    final Runnable[] refreshChequeBlockRef = new Runnable[1];
    refreshChequeBlockRef[0] = new Runnable() {
        public void run() {
            chequeListBox.removeAllViews();
            if (tempCheques.size() == 0) {
                chequeListBox.addView(ctr(tv("هنوز چکی اضافه نشده است", 12, MUTED, false)), mp(4));
            } else {
                for (int i = 0; i < tempCheques.size(); i++) {
                    final int idx = i;
                    String[] ch = tempCheques.get(i);
                    LinearLayout rowC = row();
                    rowC.setPadding(dp(6), dp(6), dp(6), dp(6));
                    rowC.setBackground(rd(FIELD_BG, 8, LINE));
                    rowC.addView(tv("چک " + fa(ch[0]) + " - " + ch[1] + " - " + money(parseD(ch[5])), 11, TEXT, true), new LinearLayout.LayoutParams(0, WRAP, 1f));
                    rowC.addView(tv("سررسید: " + fa(ch[6]), 10, MUTED, false));
                    IconView del = new IconView(MainActivity.this, "pencil", BLUE);
                    click(del, new Runnable() {
                        public void run() {
                            editChequeDialog(idx, refreshChequeBlockRef[0]);
                        }
                    });
                    LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(20), dp(20));
                    dlp.setMargins(dp(6), 0, 0, 0);
                    rowC.addView(del, dlp);
                    chequeListBox.addView(rowC, mp(4));
                }
            }
            double sum = 0;
            double weightedDays = 0;
            int base = dayNum(today());
            for (String[] ch : tempCheques) {
                double a = parseD(ch[5]);
                sum += a;
                weightedDays += a * Math.max(0, dayNum(ch[6]) - base);
            }
            chequeTotalTv.setText("جمع کل چک‌ها: " + money(sum) + " ریال (" + fa(String.valueOf(tempCheques.size())) + " فقره)");
            if (sum > 0) {
                int avg = (int) Math.round(weightedDays / sum);
                chequeRasTv.setText("راس‌گیری: " + fa(dayStr(base + avg)));
            } else {
                chequeRasTv.setText("راس‌گیری: -");
            }
        }
    };

    chequeSummaryRow.addView(chequeTotalTv, new LinearLayout.LayoutParams(0, WRAP, 1f));
    chequeSummaryRow.addView(chequeRasTv, new LinearLayout.LayoutParams(0, WRAP, 1f));
    chequeBlock.addView(chequeSummaryRow, mp(6));
    chequeBlock.addView(chequeListBox, mp(4));

    LinearLayout chequeHeaderRow = row();
    TextView addChequeBtn = ctr(tv("+ افزودن چک", 13, BLUE, true));
    click(addChequeBtn, new Runnable() { public void run() { openChequeForm(type, chequeHeaderRow); } });
    chequeHeaderRow.addView(addChequeBtn, new LinearLayout.LayoutParams(WRAP, WRAP));
    chequeBlock.addView(chequeHeaderRow, mp(6));

    chequeBlock.setVisibility(View.GONE);
    b.addView(chequeBlock, mp(0));

    method.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
        public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
            if (pos == 2) {
                chequeBlock.setVisibility(View.VISIBLE);
                amountBlock.setVisibility(View.GONE);
                bankBlock.setVisibility(View.GONE);
                refreshChequeBlockRef[0].run();
            } else {
                chequeBlock.setVisibility(View.GONE);
                amountBlock.setVisibility(View.VISIBLE);
                bankBlock.setVisibility(View.VISIBLE);
                tempCheques.clear();
                if (pos == 1) bank.setSelection(0);
            }
        }
        public void onNothingSelected(AdapterView<?> p) { }
    });

    final Dialog d = sheet(type.equals("receive") ? "ثبت دریافت" : "ثبت پرداخت", b);
    b.addView(btn("ذخیره", SAVE, new Runnable() {
        public void run() {
            String m = methodValues[method.getSelectedItemPosition()];
            double amountValue = parseD(val(amount));
            if (m.equals("cheque")) {
                double sum = 0;
                for (String[] ch : tempCheques) sum += parseD(ch[5]);
                amountValue = sum;
                if (tempCheques.size() == 0) { toast("حداقل یک چک اضافه کنید"); return; }
            } else {
                if (amountValue <= 0) { toast("مبلغ را وارد کنید"); return; }
            }

            ContentValues cv = new ContentValues();
            cv.put("type", type);
            cv.put("date", normalize(val(date)));
            cv.put("party", parseD(po.get(party)));
            cv.put("amount", amountValue);
            cv.put("bank", parseD(bo.get(bank)));
            cv.put("note", val(note));
            cv.put("method", m);
            cv.put("chq", m.equals("cheque") && tempCheques.size() > 0 ? tempCheques.get(0)[0] : "");
            cv.put("due", m.equals("cheque") && tempCheques.size() > 0 ? tempCheques.get(0)[7] : "");
            cv.put("status", 0);
            long payId = db.insert("pay", null, cv);

            if (m.equals("cheque")) {
                for (String[] ch : tempCheques) {
                    ContentValues cc = new ContentValues();
                    cc.put("pay_id", payId);
                    cc.put("chq_no", ch[0]);
                    cc.put("bank", ch[1]);
                    cc.put("branch", ch[2]);
                    cc.put("serial", ch[3]);
                    cc.put("sayad", ch[4]);
                    cc.put("amount", parseD(ch[5]));
                    cc.put("due_date", ch[6]);
                    cc.put("status", 0);
                    db.insert("cheques", null, cc);
                }
                tempCheques.clear();
            }

            logAction("ثبت " + (type.equals("receive") ? "دریافت" : "پرداخت"));
            d.dismiss();
            toast("ثبت شد");
            render();
        }
    }), mp(14));
}
            
void editChequeDialog(final int index, final Runnable onDone) {
    if (index < 0 || index >= tempCheques.size()) return;
    final String[] ch = tempCheques.get(index);
    LinearLayout b = col();
    final EditText no = field("شماره چک", false, ch[0]);
    no.setTag("ignore_grouping");
    final EditText bank = field("نام بانک / شعبه", false, ch[1]);
    final EditText branch = field("کد شعبه", false, ch[2]);
    branch.setTag("ignore_grouping");
    final EditText serial = field("شماره سریال", false, ch[3]);
    serial.setTag("ignore_grouping");
    final EditText sayad = field("شماره صیادی", false, ch[4]);
    sayad.setTag("ignore_grouping");
    limitDigits(no, 6);
    limitDigits(branch, 4);
    limitDigits(serial, 6);
    limitDigits(sayad, 16);
    final EditText amt = field("مبلغ", true, ch[5]);
    final EditText due = dateField("تاریخ سررسید", fa(ch[6]));

    b.addView(labeled("شماره چک", no), mp(6));
    b.addView(row2(labeled("بانک", bank), labeled("کد شعبه", branch)), mp(6));
    b.addView(row2(labeled("سریال", serial), labeled("صیادی", sayad)), mp(6));
    b.addView(row2(labeled("مبلغ", amt), labeled("سررسید", due)), mp(6));

    final Dialog d = sheet("ویرایش چک", b);
    b.addView(btn("ذخیره تغییرات", SAVE, new Runnable() {
        public void run() {
            if (val(no).length() == 0) { toast("شماره چک را وارد کنید"); return; }
            if (val(bank).trim().length() == 0) { toast("نام بانک / شعبه را وارد کنید"); return; }
            if (parseD(val(amt)) <= 0) { toast("مبلغ را وارد کنید"); return; }
            if (val(sayad).length() > 0 && val(sayad).length() != 16) { toast("شناسه صیادی باید ۱۶ رقم باشد"); return; }
            if (val(serial).length() > 0 && val(serial).length() != 6) { toast("شماره سریال باید ۶ رقم باشد"); return; }
            tempCheques.set(index, new String[]{
                    val(no), val(bank), val(branch), val(serial), val(sayad),
                    String.valueOf(parseD(val(amt))), normalize(val(due)), normalize(val(due))
            });
            d.dismiss();
            onDone.run();
        }
    }), mp(12));
}

void docDetail(final String id) {
    ArrayList<String[]> a = rows("SELECT d.date,d.descr,d.debit,d.credit,COALESCE(p.name,'-') FROM doc d LEFT JOIN party p ON p.id=d.party WHERE d.id=?", id);
    if (a.size() == 0) return;
    String[] r = a.get(0);
    LinearLayout b = col();
    b.addView(tv("تاریخ: " + fa(r[0]), 13, TEXT, false));
    b.addView(tv("شرح: " + r[1], 14, TEXT, true), mp(6));
    b.addView(tv("طرف حساب: " + r[4], 13, MUTED, false), mp(4));
    b.addView(tv("بدهکار: " + money(parseD(r[2])) + " ریال", 13, RED, true), mp(4));
    b.addView(tv("بستانکار: " + money(parseD(r[3])) + " ریال", 13, GREEN, true), mp(4));
    final Dialog[] dd = new Dialog[1];
    b.addView(btn("حذف سند", RED, new Runnable() {
        public void run() {
            dd[0].dismiss();
            confirm("این سند حذف شود؟", new Runnable() {
                public void run() {
                    exec("DELETE FROM doc WHERE id=?", id);
                    render();
                }
            });
        }
    }), mp(12));
    dd[0] = sheet("جزئیات سند", b);
}
void limitDigits(final EditText e, final int max) {
    e.setInputType(InputType.TYPE_CLASS_NUMBER);
    e.setFilters(new InputFilter[]{ new InputFilter.LengthFilter(max) });
    e.addTextChangedListener(new TextWatcher() {
        public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
        public void onTextChanged(CharSequence s, int a, int b, int c) {}
        public void afterTextChanged(Editable s) {
            String t = s.toString();
            String only = t.replaceAll("[^0-9]", "");
            if (only.length() > max) only = only.substring(0, max);
            if (!only.equals(t)) { e.setText(only); e.setSelection(only.length()); }
        }
    });
}

void openChequeForm(final String payType, final LinearLayout headerRow) {
    LinearLayout b = col();
    final EditText no = field("شماره چک", false, "");
    no.setTag("ignore_grouping");
    final EditText bank = field("نام بانک / شعبه", false, "");
    final EditText branch = field("کد شعبه", false, "");
    branch.setTag("ignore_grouping");
    final EditText serial = field("شماره سریال", false, "");
    serial.setTag("ignore_grouping");
    final EditText sayad = field("شماره صیادی", false, "");
    sayad.setTag("ignore_grouping");
    limitDigits(no, 6);
    limitDigits(branch, 4);
    limitDigits(serial, 6);
    limitDigits(sayad, 16);
    final EditText amt = field("مبلغ", true, "");
    final EditText due = dateField("تاریخ سررسید", fa(today()));

    b.addView(labeled("شماره چک", no), mp(6));
    b.addView(row2(labeled("بانک", bank), labeled("کد شعبه", branch)), mp(6));
    b.addView(row2(labeled("سریال", serial), labeled("صیادی", sayad)), mp(6));
    b.addView(row2(labeled("مبلغ", amt), labeled("سررسید", due)), mp(6));

    final Dialog d = sheet("افزودن چک", b);
    b.addView(btn("افزودن به لیست چک‌ها", SAVE, new Runnable() {
        public void run() {
            if (val(no).length() == 0) { toast("شماره چک را وارد کنید"); return; }
            if (val(bank).trim().length() == 0) { toast("نام بانک / شعبه را وارد کنید"); return; }
            double a = parseD(val(amt));
            if (a <= 0) { toast("مبلغ را وارد کنید"); return; }
            if (val(due).trim().length() == 0) { toast("تاریخ سررسید را وارد کنید"); return; }
            if (val(sayad).length() > 0 && val(sayad).length() != 16) { toast("شناسه صیادی باید ۱۶ رقم باشد"); return; }
            if (val(serial).length() > 0 && val(serial).length() != 6) { toast("شماره سریال باید ۶ رقم باشد"); return; }
            if (val(branch).length() > 0 && val(branch).length() < 2) { toast("کد شعبه باید حداقل ۲ رقم باشد"); return; }
            tempCheques.add(new String[]{
                    val(no), val(bank), val(branch), val(serial), val(sayad),
                    String.valueOf(a), normalize(val(due)), normalize(val(due))
            });
            d.dismiss();
            toast("چک به لیست اضافه شد");
            if (headerRow != null && headerRow.getParent() != null) {
                // trigger refresh via re-render if needed
                render();
            }
        }
    }), mp(12));
}

void payDetail(final String id) {
    ArrayList<String[]> a = rows("SELECT type,date,amount,note,method,chq,due,status FROM pay WHERE id=?", id);
    if (a.size() == 0) return;
    final String[] r = a.get(0);
    LinearLayout b = col();
    b.addView(tv("تاریخ: " + fa(r[1]), 13, TEXT, false));
    b.addView(tv("مبلغ: " + money(parseD(r[2])) + " ریال", 16, SAVE, true), mp(8));
    b.addView(tv("توضیحات: " + r[3], 13, MUTED, false), mp(5));
    b.addView(tv("وضعیت: " + statusName(r[7]), 13, TEXT, true), mp(5));

    ArrayList<String[]> chqs = rows("SELECT id,chq_no,bank,amount,due_date,status,cleared_date,cleared_note FROM cheques WHERE pay_id=?", id);
    for (final String[] ch : chqs) {
        LinearLayout cr = col();
        cr.setPadding(dp(8), dp(8), dp(8), dp(8));
        cr.setBackground(rd(FIELD_BG, 12, LINE));
        cr.addView(tv("چک " + fa(ch[1]) + " - " + ch[2], 12, TEXT, true));
        cr.addView(tv("مبلغ: " + money(parseD(ch[3])) + " | سررسید: " + fa(ch[4]), 11, MUTED, false));
        if (ch[6] != null && ch[6].length() > 0) {
            cr.addView(tv("وصول شده در: " + fa(ch[6]) + (ch[7].length() > 0 ? " (" + ch[7] + ")" : ""), 11, GREEN, true), mp(4));
        }
        b.addView(cr, mp(6));
    }

    final Dialog[] dd = new Dialog[1];
    if (r[4].equals("cheque") && r[7].equals("0")) {
        b.addView(btn("ثبت وصول چک", GREEN, new Runnable() {
            public void run() {
                exec("UPDATE pay SET status=1 WHERE id=?", id);
                exec("UPDATE cheques SET status=1, cleared_date=?, cleared_note=? WHERE pay_id=?", today(), "وصول شد", id);
                dd[0].dismiss(); render();
            }
        }), mp(12));
        b.addView(btn("ثبت چک برگشتی", RED, new Runnable() {
            public void run() {
                exec("UPDATE pay SET status=3 WHERE id=?", id);
                exec("UPDATE cheques SET status=3 WHERE pay_id=?", id);
                dd[0].dismiss(); render();
            }
        }), mp(7));
    }

    if (r[4].equals("cheque") && r[7].equals("3")) {
        b.addView(btn("روزشمار وصول بعد از برگشت", NAVY2, new Runnable() {
            public void run() {
                LinearLayout db = col();
                final EditText daysTxt = field("چند روز بعد وصول شد؟", true, "1");
                db.addView(labeled("تعداد روز", daysTxt), mp(8));
                final Dialog dd2 = sheet("روزشمار وصول", db);
                db.addView(btn("ثبت", SAVE, new Runnable() {
                    public void run() {
                        int days = (int) parseD(val(daysTxt));
                        String note = "بعد از " + fa(String.valueOf(Math.max(1, days))) + " روز وصول شد";
                        exec("UPDATE pay SET status=1 WHERE id=?", id);
                        exec("UPDATE cheques SET status=1, cleared_date=?, cleared_note=? WHERE pay_id=?", today(), note, id);
                        dd2.dismiss();
                        dd[0].dismiss();
                        render();
                    }
                }), mp(12));
            }
        }), mp(10));
    }

    b.addView(btn("حذف", RED, new Runnable() {
        public void run() {
            dd[0].dismiss();
            confirm("این مورد حذف شود؟", new Runnable() {
                public void run() {
                    logAction("حذف تراکنش " + id);
                    exec("DELETE FROM cheques WHERE pay_id=?", id);
                    exec("DELETE FROM pay WHERE id=?", id);
                    render();
                }
            });
        }
    }), mp(12));
    dd[0] = sheet("جزئیات", b);
}

void newDoc() {
    LinearLayout b = col();
    final EditText date = dateField("تاریخ", fa(today()));
    final EditText desc = field("شرح هزینه یا سند", false, "");
    final EditText debit = field("بدهکار / هزینه (ریال)", true, "");
    final EditText credit = field("بستانکار (ریال)", true, "");
    final Opts po = partyOpts("بدون طرف حساب");
    final Spinner party = po.spin("0");

    final ArrayList<String> cats = toList("اجاره", "حقوق", "حمل‌ونقل", "تبلیغات", "خرید ملزومات", "سایر");
    final Spinner spCat = styledSpinner(cats, 5);

    b.addView(labeled("تاریخ", date), mp(8));
    b.addView(labeled("شرح", desc), mp(8));
    b.addView(labeled("طرف حساب", party), mp(8));
    b.addView(row2(labeled("بدهکار", debit), labeled("بستانکار", credit)), mp(8));
    b.addView(labeled("دسته‌بندی", spCat), mp(8));

    final Dialog d = sheet("ثبت سند", b);
    b.addView(btn("ذخیره سند", SAVE, new Runnable() {
        public void run() {
            if (val(desc).length() == 0) { toast("شرح سند را وارد کنید"); return; }
            ContentValues cv = new ContentValues();
            cv.put("kind", "expense");
            cv.put("date", normalize(val(date)));
            cv.put("party", parseD(po.get(party)));
            cv.put("descr", val(desc));
            cv.put("debit", parseD(val(debit)));
            cv.put("credit", parseD(val(credit)));
            cv.put("category", spCat.getSelectedItem().toString());
            db.insert("doc", null, cv);
            d.dismiss();
            render();
        }
    }), mp(12));
}void prod() {
    LinearLayout b = begin("کالا و انبار", false);
    b.addView(chipRow(new String[]{"کالاها", "موجودی انبار", "تعریف انبار"}, new String[]{"prod", "stock", "wh"}, prodTab, 2));
    b.addView(btn("اشتراک‌گذاری لیست قیمت (کالا / خدمات)", NAVY2, new Runnable() {
        public void run() { sharePriceListMenu(); }
    }), mp(10));

    if (prodTab.equals("wh")) {
        ArrayList<String[]> whs = rows("SELECT id,name FROM warehouse ORDER BY name");
        if (whs.size() == 0) b.addView(empty("انباری تعریف نشده است"));
        for (final String[] r : whs) {
            int count = (int) num("SELECT COUNT(*) FROM product WHERE warehouse_id=?", r[0]);
            b.addView(itemCard(r[1], "تعداد کالاها: " + fa(String.valueOf(count)), "‹", BLUE, new Runnable() {
                public void run() { warehouseDetail(r[0], r[1]); }
            }), mp(7));
        }
        bottomBar("تعداد انبارها", whs.size(), BLUE, 0xFFDBEAFE, new Runnable() {
            public void run() {
                LinearLayout bb = col();
                final EditText name = field("نام انبار", false, "");
                bb.addView(labeled("نام انبار", name), mp(8));
                final Dialog d = sheet("افزودن انبار", bb);
                bb.addView(btn("ذخیره", SAVE, new Runnable() {
                    public void run() {
                        if (val(name).length() == 0) return;
                        ContentValues cv = new ContentValues();
                        cv.put("name", val(name));
                        db.insert("warehouse", null, cv);
                        d.dismiss();
                        render();
                    }
                }), mp(12));
            }
        });
        end();
        return;
    }

    ArrayList<String[]> list = rows("SELECT id,code,name,unit,price,buy_price,stock0,kind FROM product ORDER BY name");
    if (list.size() == 0) b.addView(empty("کالایی ثبت نشده است"));
    for (final String[] r : list) {
        double q = productStock(r[0]);
        String kindStr = r[7].equals("1") ? "خدمات" : "کالا";
        if (prodTab.equals("stock") && r[7].equals("1")) continue;
        if (prodTab.equals("stock")) {
            b.addView(itemCard(r[2], "کد: " + r[1] + " | واحد: " + r[3], fa(qtyStr(q)), q <= 0 ? RED : GREEN, new Runnable() {
                public void run() { productDetail(r[0]); }
            }), mp(7));
        } else {
            b.addView(itemCard(r[2], kindStr + " | کد: " + r[1] + " | " + r[3] + " | فروش: " + money(parseD(r[4])) + " | خرید: " + money(parseD(r[5])), "موجودی: " + fa(qtyStr(q)), BLUE, new Runnable() {
                public void run() { productDetail(r[0]); }
            }), mp(7));
        }
    }
    bottomBar("تعداد کالاها", list.size(), BLUE, 0xFFDBEAFE, new Runnable() { public void run() { newProduct(); } });
    end();
}

void warehouseDetail(final String id, String name) {
    LinearLayout b = col();
    b.addView(tv("انبار: " + name, 16, TEXT, true), mp(6));
    ArrayList<String[]> prods = rows("SELECT id,name,unit,stock0 FROM product WHERE warehouse_id=?", id);
    if (prods.size() == 0) b.addView(empty("کالایی در این انبار نیست"));
    for (String[] p : prods) {
        b.addView(itemCard(p[1], "واحد: " + p[2], fa(qtyStr(productStock(p[0]))) + " " + p[2], BLUE, null), mp(6));
    }
    final Dialog[] dd = new Dialog[1];
    b.addView(btn("تغییر نام انبار", NAVY2, new Runnable() {
        public void run() {
            dd[0].dismiss();
            LinearLayout eb = col();
            final EditText nn = field("نام جدید انبار", false, name);
            eb.addView(labeled("نام جدید", nn), mp(8));
            final Dialog ed = sheet("تغییر نام انبار", eb);
            eb.addView(btn("ذخیره", SAVE, new Runnable() {
                public void run() {
                    if (val(nn).length() > 0) exec("UPDATE warehouse SET name=? WHERE id=?", val(nn), id);
                    ed.dismiss();
                    render();
                }
            }), mp(12));
        }
    }), mp(14));
    b.addView(btn("حذف انبار", RED, new Runnable() {
        public void run() {
            dd[0].dismiss();
            confirm("حذف شود؟", new Runnable() { public void run() { exec("DELETE FROM warehouse WHERE id=?", id); render(); } });
        }
    }), mp(8));
    dd[0] = sheet("جزئیات انبار", b);
}

void newProduct() {
    ArrayList<String[]> whs = rows("SELECT id,name FROM warehouse ORDER BY name");
    if (whs.size() == 0) {
        showSnack("خطا: اول باید یک انبار تعریف کنید");
        return;
    }

    LinearLayout b = col();
    final EditText code = field("کد کالا", false, "");
    final EditText name = field("نام کالا / خدمات", false, "");
    final EditText stock0 = field("موجودی اولیه", true, "");
    final EditText price = field("قیمت فروش (ریال)", true, "");
    final EditText buyPrice = field("قیمت خرید (ریال)", true, "");
    stock0.setTag("ignore_grouping");

    final boolean[] isService = {false};
    final Opts uo = new Opts("0", "انتخاب واحد");
    for (String[] r : rows("SELECT name FROM unit")) uo.add(r[0], r[0]);
    final Spinner spUnit = uo.spin("0");

    final Opts wo = new Opts("0", "انتخاب انبار");
    for (String[] r : whs) wo.add(r[0], r[1]);
    final Spinner spWh = wo.spin("0");
    final LinearLayout whLayout = labeled("انبار مربوطه", spWh);
    final LinearLayout stockLayout = labeled("موجودی اولیه", stock0);

    final LinearLayout svcRow = switchRow("خدمات است (بدون موجودی)", "اگر فعال باشد، موجودی و انبار نمایش داده نمی‌شود", false,
            new Runnable() {
                public void run() {
                    isService[0] = !isService[0];
                    whLayout.setVisibility(isService[0] ? View.GONE : View.VISIBLE);
                    stockLayout.setVisibility(isService[0] ? View.GONE : View.VISIBLE);
                }
            });

    b.addView(labeled("کد", code), mp(8));
    b.addView(labeled("نام", name), mp(8));
    b.addView(svcRow, mp(6));
    b.addView(labeled("واحد", spUnit), mp(8));
    b.addView(whLayout, mp(8));
    b.addView(row2(stockLayout, labeled("قیمت فروش (ریال)", price)), mp(8));
    b.addView(labeled("قیمت خرید (ریال)", buyPrice), mp(8));
    b.addView(ctr(tv("۰ = نامحدود", 10, MUTED, false)), mp(2));

    final Dialog d = sheet("افزودن کالا / خدمات", b);
    b.addView(btn("ذخیره", SAVE, new Runnable() {
        public void run() {
            if (val(name).length() == 0) { toast("نام را وارد کنید"); return; }
            if (uo.get(spUnit).equals("0")) { toast("واحد را انتخاب کنید"); return; }

            String newCode = val(code);
            if (newCode.length() > 0) {
                double dup = num("SELECT COUNT(*) FROM product WHERE code=?", newCode);
                if (dup > 0) { showSnack("خطا: این کد کالا قبلاً ثبت شده است"); return; }
            }

            ContentValues cv = new ContentValues();
            cv.put("code", newCode);
            cv.put("name", val(name));
            cv.put("kind", isService[0] ? 1 : 0);
            cv.put("unit", uo.get(spUnit));
            cv.put("stock0", isService[0] ? 0 : parseD(val(stock0)));
            cv.put("price", parseD(val(price)));
            cv.put("buy_price", parseD(val(buyPrice)));
            cv.put("warehouse_id", isService[0] ? 0 : parseD(wo.get(spWh)));
            db.insert("product", null, cv);
            d.dismiss();
            render();
        }
    }), mp(12));
}

void productDetail(final String id) {
    ArrayList<String[]> a = rows("SELECT code,name,unit,price,buy_price,stock0,kind FROM product WHERE id=?", id);
    if (a.size() == 0) return;
    final String[] r = a.get(0);
    LinearLayout b = col();
    b.addView(tv("نام: " + r[1], 15, TEXT, true));
    b.addView(tv("نوع: " + (r[6].equals("1") ? "خدمات" : "کالا"), 13, MUTED, false), mp(5));
    b.addView(tv("کد: " + r[0] + " | واحد: " + r[2], 13, MUTED, false), mp(5));
    if (r[6].equals("0")) b.addView(tv("موجودی: " + fa(qtyStr(productStock(id))) + " " + r[2], 14, GREEN, true), mp(5));
    b.addView(tv("قیمت فروش: " + money(parseD(r[3])) + " ریال", 14, TEXT, true), mp(5));
    b.addView(tv("قیمت خرید: " + money(parseD(r[4])) + " ریال", 14, TEXT, true), mp(5));

    b.addView(btn("اشتراک لیست قیمت", NAVY2, new Runnable() {
        public void run() { sharePriceList(r[6].equals("1") ? 1 : 0); }
    }), mp(10));

    final Dialog[] dd = new Dialog[1];
    b.addView(btn("حذف", RED, new Runnable() {
        public void run() {
            dd[0].dismiss();
            confirm("حذف شود؟", new Runnable() { public void run() { exec("DELETE FROM product WHERE id=?", id); render(); } });
        }
    }), mp(12));
    dd[0] = sheet("مشخصات", b);
}

void sharePriceListMenu() {
    LinearLayout mb = col();
    final Dialog md = sheet("اشتراک‌گذاری لیست قیمت", mb);
    mb.addView(btn("اشتراک‌گذاری کالا", SAVE, new Runnable() { public void run() { md.dismiss(); sharePriceList(0); } }), mp(8));
    mb.addView(btn("اشتراک‌گذاری خدمات", NAVY2, new Runnable() { public void run() { md.dismiss(); sharePriceList(1); } }), mp(8));
}

void sharePriceList(final int kind) {
    LinearLayout mb = col();
    final Dialog md = sheet("ارسال لیست قیمت " + (kind == 0 ? "کالاها" : "خدمات"), mb);
    mb.addView(btn("PDF", SAVE, new Runnable() {
        public void run() { md.dismiss(); printPdf(kind == 0 ? "لیست قیمت کالاها" : "لیست قیمت خدمات", priceListLines(kind)); }
    }), mp(8));
    mb.addView(btn("متن (واتساپ / تلگرام)", NAVY2, new Runnable() {
        public void run() {
            md.dismiss();
            StringBuilder sb = new StringBuilder();
            sb.append("لیست قیمت ").append(kind == 0 ? "کالاها" : "خدمات").append("\n");
            for (String[] r : rows("SELECT name,price FROM product WHERE kind=? ORDER BY name", String.valueOf(kind))) {
                sb.append("• ").append(r[0]).append(" : ").append(money(parseD(r[1]))).append(" ریال\n");
            }
            Intent sendIntent = new Intent();
            sendIntent.setAction(Intent.ACTION_SEND);
            sendIntent.putExtra(Intent.EXTRA_TEXT, sb.toString());
            sendIntent.setType("text/plain");
            startActivity(Intent.createChooser(sendIntent, "ارسال لیست قیمت"));
        }
    }), mp(8));
}

ArrayList<String> priceListLines(int kind) {
    ArrayList<String> out = new ArrayList<String>();
    out.add("*** " + pf.getString("company", "حسابداری نورا") + " ***");
    out.add(kind == 0 ? "لیست قیمت کالاها" : "لیست قیمت خدمات");
    out.add("تاریخ: " + today());
    out.add("--------------------------------------------------");
    out.add("ردیف | نام | واحد | قیمت (ریال)");
    out.add("--------------------------------------------------");
    int idx = 1;
    for (String[] r : rows("SELECT name,unit,price FROM product WHERE kind=? ORDER BY name", String.valueOf(kind))) {
        out.add(idx + " | " + r[0] + " | " + r[1] + " | " + money(parseD(r[2])));
        idx++;
    }
    out.add("--------------------------------------------------");
    out.add("حسابداری نورا | NORA ACCOUNTING");
    return out;
}void cust() {
    LinearLayout b = begin("مشتریان", false);
    b.addView(chipRow(new String[]{"همه", "بدهکاران", "بستانکاران"}, new String[]{"all", "debit", "credit"}, custFilter, 3));
    ArrayList<String[]> list = rows("SELECT id,name,phone FROM party ORDER BY name");
    int count = 0;
    for (final String[] r : list) {
        double bal = balance(r[0]);
        if (custFilter.equals("debit") && bal <= 0) continue;
        if (custFilter.equals("credit") && bal >= 0) continue;
        count++;
        String balLabel = (bal == 0) ? " تسویه" : (bal > 0 ? " بدهکار" : " بستانکار");
        int balColor = (bal == 0) ? MUTED : (bal > 0 ? RED : GREEN);
        b.addView(itemCard(r[1], r[2].length() == 0 ? "بدون شماره تماس" : fa(r[2]),
                money(Math.abs(bal)) + balLabel, balColor, new Runnable() {
                    public void run() { partyDetail(r[0]); }
                }), mp(7));
    }
    if (count == 0) b.addView(empty("طرف حسابی یافت نشد"));
    bottomBar("تعداد طرف حساب‌ها", count, BLUE, 0xFFDBEAFE, new Runnable() { public void run() { newParty(); } });
    end();
}

void newParty() {
    LinearLayout b = col();
    final EditText name = field("نام (ضروری)", false, "");
    final EditText phone = field("تلفن", true, "");
    phone.setFilters(new InputFilter[]{new InputFilter.LengthFilter(11)});
    phone.setTag("ignore_grouping");
    final EditText email = field("ایمیل", false, "");
    final EditText addr = field("آدرس", false, "");
    final EditText debit = field("میزان حساب اول دوره", true, "");
    final EditText dueDate = dateField("تاریخ سررسید بدهی", fa(today()));

    final boolean[] isDebit = {true};
    final boolean[] hasInit = {false};

    final LinearLayout initBox = col();
    final LinearLayout debtRow = row();
    final TextView bDebt = chip("بدهکار", true, null);
    final TextView bCred = chip("بستانکار", false, null);
    click(bDebt, new Runnable() { public void run() { isDebit[0] = true; bDebt.setBackground(rd(TEAL, 20, TEAL)); bCred.setBackground(rd(CARD_BG, 20, LINE)); bDebt.setTextColor(0xFFFFFFFF); bCred.setTextColor(TEXT); } });
    click(bCred, new Runnable() { public void run() { isDebit[0] = false; bCred.setBackground(rd(TEAL, 20, TEAL)); bDebt.setBackground(rd(CARD_BG, 20, LINE)); bCred.setTextColor(0xFFFFFFFF); bDebt.setTextColor(TEXT); } });
    debtRow.addView(bDebt, wt(1, 0, 0, 4, 0));
    debtRow.addView(bCred, wt(1, 4, 0, 0, 0));
    initBox.addView(labeled("میزان حساب اول دوره", debit), mp(6));
    initBox.addView(debtRow, mp(8));
    initBox.addView(labeled("تاریخ سررسید بدهی", dueDate), mp(8));
    initBox.setVisibility(View.GONE);

    LinearLayout phoneRow = row();
    phoneRow.addView(phone, new LinearLayout.LayoutParams(0, WRAP, 1f));
    IconView contactIc = new IconView(this, "contact", BLUE);
    click(contactIc, new Runnable() { public void run() { pickContact(phone); } });
    LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(dp(28), dp(28));
    cLp.setMargins(dp(8), 0, 0, 0);
    phoneRow.addView(contactIc, cLp);

    b.addView(labeled("نام", name), mp(8));
    b.addView(labeled("تلفن", phoneRow), mp(8));
    b.addView(labeled("ایمیل", email), mp(8));
    b.addView(labeled("آدرس", addr), mp(8));
    b.addView(switchRow("حساب اول دوره دارد؟", "", false, new Runnable() {
        public void run() { hasInit[0] = !hasInit[0]; initBox.setVisibility(hasInit[0] ? View.VISIBLE : View.GONE); }
    }), mp(8));
    b.addView(initBox, mp(0));

    final Dialog d = sheet("افزودن طرف حساب", b);
    b.addView(btn("افزودن", SAVE, new Runnable() {
        public void run() {
            if (val(name).length() == 0) { toast("نام را وارد کنید"); return; }
            ContentValues cv = new ContentValues();
            cv.put("name", val(name));
            cv.put("phone", val(phone));
            cv.put("email", val(email));
            cv.put("addr", val(addr));
            if (hasInit[0]) {
                cv.put("debit0", isDebit[0] ? parseD(val(debit)) : 0);
                cv.put("credit0", isDebit[0] ? 0 : parseD(val(debit)));
                cv.put("due_date", normalize(val(dueDate)));
            } else {
                cv.put("debit0", 0);
                cv.put("credit0", 0);
                cv.put("due_date", "");
            }
            db.insert("party", null, cv);
            d.dismiss();
            render();
        }
    }), mp(12));
}

void partyDetail(final String id) {
    ArrayList<String[]> a = rows("SELECT name,phone,addr FROM party WHERE id=?", id);
    if (a.size() == 0) return;
    final String[] r = a.get(0);
    double bal = balance(id);
    LinearLayout b = col();
    b.addView(tv("نام: " + r[0], 15, TEXT, true));
    b.addView(tv("تماس: " + fa(r[1]), 13, MUTED, false), mp(5));
    if (r[2].length() > 0) b.addView(tv("نشانی: " + r[2], 13, MUTED, false), mp(5));

    String balStr = (bal == 0) ? "تسویه" : ((bal > 0 ? "بدهکار: " : "بستانکار: ") + money(Math.abs(bal)) + " ریال");
    b.addView(tv(balStr, 16, bal > 0 ? RED : (bal < 0 ? GREEN : MUTED), true), mp(12));

    if (r[1].length() > 0) {
        LinearLayout callRow = row();
        callRow.addView(tv("تماس با " + r[0], 13, BLUE, true), new LinearLayout.LayoutParams(0, WRAP, 1f));
        IconView ph = new IconView(this, "phone", BLUE);
        click(ph, new Runnable() {
            public void run() {
                try {
                    Intent i = new Intent(Intent.ACTION_DIAL);
                    i.setData(Uri.parse("tel:" + r[1]));
                    startActivity(i);
                } catch (Exception e) { toast("امکان تماس نیست"); }
            }
        });
        callRow.addView(ph, new LinearLayout.LayoutParams(dp(24), dp(24)));
        b.addView(callRow, mp(8));
    }

    final Dialog[] dd = new Dialog[1];
    b.addView(btn("مشاهده صورت‌حساب", NAVY2, new Runnable() { public void run() { dd[0].dismiss(); fv[2] = id; show("stmt"); } }), mp(10));
    b.addView(btn("حذف طرف حساب", RED, new Runnable() {
        public void run() {
            dd[0].dismiss();
            confirm("این طرف حساب حذف شود؟", new Runnable() { public void run() { exec("DELETE FROM party WHERE id=?", id); render(); } });
        }
    }), mp(8));
    dd[0] = sheet("اطلاعات طرف حساب", b);
}void bank() {
    LinearLayout b = begin("بانک‌ها و صندوق", true);
    b.addView(itemCard("صندوق", "موجودی نقدی", money(bankBal("0")) + " ریال", GREEN, null), mp(8));

    ArrayList<String[]> list = rows("SELECT id,name,no,owner FROM bank ORDER BY name");
    if (list.size() == 0) b.addView(empty("حساب بانکی ثبت نشده است"));
    for (final String[] r : list) {
        b.addView(itemCard(bankDisplayName(r[1]), "شماره: " + fa(r[2]) + " | صاحب: " + r[3], money(bankBal(r[0])) + " ریال", BLUE, new Runnable() {
            public void run() { bankDetail(r[0]); }
        }), mp(8));
    }

    bottomBar("مجموع موجودی بانک‌ها", sumBanks(), GREEN, 0xFFDCFCE7, new Runnable() { public void run() { newBank(); } });
    end();
}

void newBank() {
    LinearLayout b = col();

    final EditText name = field("نام بانک (مثلاً ملی، ملت، سامان)", false, "");
    final EditText no = field("شماره حساب", true, "");
    no.setTag("ignore_grouping");
    final EditText card = field("شماره کارت (حداکثر ۱۶ رقم)", true, "");
    card.setFilters(new InputFilter[]{new InputFilter.LengthFilter(16)});
    card.setTag("ignore_grouping");

    // شبا: IR ثابت و غیرقابل پاک شدن + ۲۴ رقم
    LinearLayout shebaBox = row();
    shebaBox.setBackground(rd(FIELD_BG, 12, LINE));
    shebaBox.setPadding(dp(10), dp(8), dp(10), dp(8));
    final TextView irTv = tv("IR", 15, TEXT, true);
    shebaBox.addView(irTv);
    final EditText sheba = new EditText(this);
    sheba.setHint("۲۴ رقم بعد از IR");
    sheba.setText("");
    sheba.setTextSize(14);
    sheba.setSingleLine(true);
    sheba.setHintTextColor(MUTED);
    sheba.setTextColor(TEXT);
    sheba.setBackgroundColor(Color.TRANSPARENT);
    sheba.setInputType(InputType.TYPE_CLASS_NUMBER);
    sheba.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
    sheba.setTag("ignore_grouping");
    sheba.setFilters(new InputFilter[]{new InputFilter.LengthFilter(24)});
    shebaBox.addView(sheba, new LinearLayout.LayoutParams(0, WRAP, 1f));

    final EditText owner = field("نام صاحب حساب (الزامی)", false, "");
    final EditText bal = field("موجودی اولیه (ریال)", true, "");
    final EditText branch = field("شعبه (اختیاری)", false, "");

    final LinearLayout bankLogoPreview = row();
    final FrameLayout logoWrap = new FrameLayout(this);
    GradientDrawable haloBg = new GradientDrawable();
    haloBg.setShape(GradientDrawable.OVAL);
    haloBg.setColor(lighten(0xFF16A34A, 0.75f));
    logoWrap.setBackground(haloBg);
    BankLogoView logoV = new BankLogoView(this, "بانک", 0xFF16A34A);
    FrameLayout.LayoutParams llp = new FrameLayout.LayoutParams(dp(38), dp(38));
    llp.gravity = Gravity.CENTER;
    logoWrap.addView(logoV, llp);
    bankLogoPreview.addView(logoWrap, new LinearLayout.LayoutParams(dp(46), dp(46)));
    final TextView bankPreviewName = tv("", 14, TEXT, true);
    bankPreviewName.setPadding(dp(10), 0, 0, 0);
    bankLogoPreview.addView(bankPreviewName);
    bankLogoPreview.setVisibility(View.GONE);

    name.addTextChangedListener(new TextWatcher() {
        public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
        public void onTextChanged(CharSequence s, int start, int before, int count) { }
        public void afterTextChanged(Editable editable) {
            String q = editable.toString().trim();
            if (q.length() == 0) {
                bankLogoPreview.setVisibility(View.GONE);
                return;
            }
            String detected = detectBankName(q);
            int halo = bankHaloColor(detected);
            GradientDrawable hb = new GradientDrawable();
            hb.setShape(GradientDrawable.OVAL);
            hb.setColor(lighten(halo, 0.75f));
            logoWrap.setBackground(hb);
            logoWrap.removeAllViews();
            int logoRes = getBankLogoRes(detected);
            if (logoRes != 0) {
                ImageView iv = new ImageView(MainActivity.this);
                iv.setImageResource(logoRes);
                iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                iv.setPadding(dp(4), dp(4), dp(4), dp(4));
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(38), dp(38));
                lp.gravity = Gravity.CENTER;
                logoWrap.addView(iv, lp);
            } else {
                BankLogoView lv = new BankLogoView(MainActivity.this, detected, halo);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(38), dp(38));
                lp.gravity = Gravity.CENTER;
                logoWrap.addView(lv, lp);
            }
            bankPreviewName.setText(bankDisplayName(detected));
            bankPreviewName.setTypeface(bankFont(detected));
            bankLogoPreview.setVisibility(View.VISIBLE);
        }
    });

    b.addView(labeled("نام بانک", name), mp(8));
    b.addView(bankLogoPreview, mp(6));
    b.addView(labeled("شماره حساب", no), mp(8));
    b.addView(labeled("شماره کارت (۱۶ رقم)", card), mp(8));
    b.addView(labeled("شبا (IR + ۲۴ رقم)", shebaBox), mp(8));
    b.addView(labeled("شعبه", branch), mp(8));
    b.addView(labeled("صاحب حساب", owner), mp(8));
    b.addView(labeled("موجودی اولیه", bal), mp(8));

    final Dialog d = sheet("افزودن حساب بانکی", b);
    b.addView(btn("ذخیره", SAVE, new Runnable() {
        public void run() {
            String rawName = val(name);
            String finalName = detectBankName(rawName);
            if (finalName.length() == 0) { toast("نام بانک را وارد کنید"); return; }
            if (val(owner).length() == 0) { toast("نام صاحب حساب الزامی است"); return; }

            String cardDigits = normalize(val(card)).replaceAll("[^0-9]", "");
            if (cardDigits.length() > 0 && cardDigits.length() != 16) { toast("شماره کارت باید ۱۶ رقم باشد"); return; }

            String shDigits = normalize(val(sheba)).replaceAll("[^0-9]", "");
            if (shDigits.length() > 0 && shDigits.length() != 24) { toast("شبا باید دقیقاً ۲۴ رقم بعد از IR باشد"); return; }
            String fullSheba = shDigits.length() == 24 ? "IR" + shDigits : "";

            ContentValues cv = new ContentValues();
            cv.put("name", finalName);
            cv.put("no", val(no));
            cv.put("card", cardDigits);
            cv.put("sheba", fullSheba);
            cv.put("owner", val(owner));
            cv.put("bal0", parseD(val(bal)));
            cv.put("color", toHex(bankHaloColor(finalName)));
            cv.put("branch", val(branch));

            db.insert("bank", null, cv);
            d.dismiss();
            render();
        }
    }), mp(12));
}

void bankDetail(final String id) {
    ArrayList<String[]> a = rows("SELECT name,no,owner,card,sheba FROM bank WHERE id=?", id);
    if (a.size() == 0) return;
    String[] r = a.get(0);
    LinearLayout b = col();
    b.addView(tv(bankDisplayName(r[0]), 16, TEXT, true));
    b.addView(tv("شماره: " + fa(r[1]), 13, MUTED, false), mp(5));
    if (r[3].length() > 0) b.addView(tv("شماره کارت: " + formatCardNo(r[3]), 13, MUTED, false), mp(5));
    if (r[4].length() > 0) b.addView(tv("شبا: " + r[4].toUpperCase(), 13, MUTED, false), mp(5));
    b.addView(tv("صاحب حساب: " + r[2], 13, MUTED, false), mp(5));
    b.addView(tv("موجودی فعلی: " + money(bankBal(id)) + " ریال", 16, GREEN, true), mp(10));

    final Dialog[] dd = new Dialog[1];
    b.addView(btn("تغییر حساب بانکی", NAVY2, new Runnable() { public void run() { dd[0].dismiss(); editBank(id); } }), mp(10));
    b.addView(btn("حذف حساب بانکی", RED, new Runnable() {
        public void run() {
            dd[0].dismiss();
            confirm("این حساب بانکی حذف شود؟", new Runnable() { public void run() { exec("DELETE FROM bank WHERE id=?", id); render(); } });
        }
    }), mp(8));
    dd[0] = sheet("جزئیات حساب", b);
}

void editBank(final String id) {
    ArrayList<String[]> a = rows("SELECT name,no,owner,card,sheba FROM bank WHERE id=?", id);
    if (a.size() == 0) return;
    String[] r = a.get(0);
    LinearLayout b = col();
    final EditText name = field("نام بانک", false, r[0]);
    final EditText no = field("شماره حساب", true, r[1]);
    no.setTag("ignore_grouping");
    final EditText card = field("شماره کارت", true, r[3]);
    card.setFilters(new InputFilter[]{new InputFilter.LengthFilter(16)});
    card.setTag("ignore_grouping");

    LinearLayout shebaBox = row();
    shebaBox.setBackground(rd(FIELD_BG, 12, LINE));
    shebaBox.setPadding(dp(10), dp(8), dp(10), dp(8));
    TextView irTv = tv("IR", 15, TEXT, true);
    shebaBox.addView(irTv);
    final EditText sheba = new EditText(this);
    sheba.setText(r[4].toUpperCase().startsWith("IR") ? r[4].substring(2) : r[4]);
    sheba.setTextSize(14);
    sheba.setSingleLine(true);
    sheba.setTextColor(TEXT);
    sheba.setBackgroundColor(Color.TRANSPARENT);
    sheba.setInputType(InputType.TYPE_CLASS_NUMBER);
    sheba.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
    sheba.setTag("ignore_grouping");
    sheba.setFilters(new InputFilter[]{new InputFilter.LengthFilter(24)});
    shebaBox.addView(sheba, new LinearLayout.LayoutParams(0, WRAP, 1f));

    final EditText owner = field("صاحب حساب", false, r[2]);

    b.addView(labeled("نام بانک", name), mp(8));
    b.addView(labeled("شماره حساب", no), mp(8));
    b.addView(labeled("شماره کارت", card), mp(8));
    b.addView(labeled("شبا", shebaBox), mp(8));
    b.addView(labeled("صاحب حساب", owner), mp(8));

    final Dialog d = sheet("ویرایش حساب بانکی", b);
    b.addView(btn("ذخیره تغییرات", SAVE, new Runnable() {
        public void run() {
            String finalName = detectBankName(val(name));
            String shDigits = normalize(val(sheba)).replaceAll("[^0-9]", "");
            String fullSheba = shDigits.length() == 24 ? "IR" + shDigits : "";
            ContentValues cv = new ContentValues();
            cv.put("name", finalName);
            cv.put("no", val(no));
            cv.put("card", normalize(val(card)).replaceAll("[^0-9]", ""));
            cv.put("sheba", fullSheba);
            cv.put("owner", val(owner));
            db.update("bank", cv, "id=?", new String[]{id});
            d.dismiss();
            render();
        }
    }), mp(12));
}

void chq() {
    LinearLayout b = begin("چک‌ها", true);
    b.addView(chipRow(new String[]{"همه", "در جریان", "وصول شده", "برگشتی"}, new String[]{"all", "0", "1", "3"}, chqFilter, 4));
    ArrayList<String[]> list = rows("SELECT x.id,x.chq,x.due,x.amount,x.status,COALESCE(p.name,'-') FROM pay x LEFT JOIN party p ON p.id=x.party WHERE x.method='cheque' ORDER BY x.due");
    int count = 0;
    for (final String[] r : list) {
        if (!chqFilter.equals("all") && !r[4].equals(chqFilter)) continue;
        count++;
        b.addView(itemCard("چک " + fa(r[1]) + " - " + r[5], "سررسید: " + fa(r[2]) + " | " + statusName(r[4]),
                money(parseD(r[3])) + " ریال", r[4].equals("3") ? RED : GREEN, new Runnable() {
                    public void run() { payDetail(r[0]); }
                }), mp(7));
    }
    if (count == 0) b.addView(empty("چکی برای نمایش وجود ندارد"));
    bottomBar("تعداد چک‌ها", count, BLUE, 0xFFDBEAFE, null);
    end();
}void reminders() {
    if (Build.VERSION.SDK_INT >= 33) {
        if (checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 101);
        }
    }

    LinearLayout b = begin("اعلان‌ها", true);
    b.addView(sectionTitle("چک‌های نزدیک سررسید (۵ روز)"));
    ArrayList<String[]> dueChqs = rows("SELECT chq_no,bank,amount,due_date FROM cheques WHERE status=0 AND due_date<>'' ORDER BY due_date");
    int cntChq = 0;
    for (String[] ch : dueChqs) {
        int d = dayNum(ch[3]) - dayNum(today());
        if (d >= 0 && d <= 5) {
            cntChq++;
            b.addView(itemCard("چک " + fa(ch[0]) + " - " + ch[1], "سررسید: " + fa(ch[3]) + " (" + fa(String.valueOf(d)) + " روز)", money(parseD(ch[2])) + " ریال", RED, null), mp(6));
        }
    }
    if (cntChq == 0) b.addView(empty("چک نزدیک سررسیدی نیست"));

    b.addView(sectionTitle("موعد حقوق پرسنل"));
    ArrayList<String[]> dueStaff = rows("SELECT fname,lname,salary,due_date FROM staff WHERE due_date<>'' AND active=1");
    int cntStaff = 0;
    for (String[] st : dueStaff) {
        int d = dayNum(st[3]) - dayNum(today());
        if (d <= 0 && d >= -30) {
            cntStaff++;
            b.addView(itemCard("موعد حقوق " + st[0] + " " + st[1], "تاریخ سررسید: " + fa(st[3]), money(parseD(st[2])) + " ریال", RED, null), mp(6));
        }
    }
    if (cntStaff == 0) b.addView(empty("موعد حقوقی نیست"));

    b.addView(sectionTitle("اعلان‌های دستی"));
    ArrayList<String[]> list = rows("SELECT id,title,date,time,level FROM reminder ORDER BY id DESC");
    for (final String[] r : list) {
        b.addView(itemCard(r[1], "تاریخ: " + fa(r[2]) + " | ساعت: " + fa(r[3]), "حذف", RED, new Runnable() {
            public void run() { exec("DELETE FROM reminder WHERE id=?", r[0]); render(); }
        }), mp(8));
    }

    debtorAlerts(b);
    bottomBar("تعداد اعلان‌های دستی", list.size(), BLUE, 0xFFDBEAFE, new Runnable() {
        public void run() {
            LinearLayout bb = col();
            final EditText title = field("عنوان", false, "");
            final EditText date = dateField("تاریخ", fa(today()));
            final EditText time = field("ساعت", false, "12:00");
            time.setFocusable(false);
            time.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { showTimePicker(time); }
            });
            final Spinner spLvl = styledSpinner(toList("یادآوری"), 0);
            bb.addView(labeled("عنوان", title), mp(8));
            bb.addView(labeled("تاریخ", date), mp(8));
            bb.addView(labeled("ساعت", time), mp(8));
            final Dialog d = sheet("افزودن اعلان", bb);
            bb.addView(btn("ثبت", SAVE, new Runnable() {
                public void run() {
                    if (val(title).length() == 0) { toast("عنوان را وارد کنید"); return; }
                    ContentValues cv = new ContentValues();
                    cv.put("title", val(title));
                    cv.put("date", normalize(val(date)));
                    cv.put("time", normalize(val(time)));
                    cv.put("level", spLvl.getSelectedItemPosition());
                    long id = db.insert("reminder", null, cv);
                    scheduleReminder((int) id, val(title), normalize(val(date)), normalize(val(time)));
                    d.dismiss();
                    toast("ثبت شد");
                    render();
                }
            }), mp(12));
        }
    });
    end();
}

void scheduleReminder(int id, String title, String date, String time) {
    try {
        int daysAhead = dayNum(date) - dayNum(today());
        if (daysAhead < 0) daysAhead = 0;
        int h = 12, m = 0;
        try {
            String[] tp = time.split(":");
            h = Integer.parseInt(normalize(tp[0]).trim());
            m = Integer.parseInt(normalize(tp[1]).trim());
        } catch (Exception ignored) {}
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, daysAhead);
        cal.set(Calendar.HOUR_OF_DAY, h);
        cal.set(Calendar.MINUTE, m);
        cal.set(Calendar.SECOND, 0);
        if (cal.getTimeInMillis() <= System.currentTimeMillis()) cal.add(Calendar.DAY_OF_YEAR, 1);

        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.putExtra("title", title);
        intent.putExtra("id", id);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pi = PendingIntent.getBroadcast(this, id, intent, flags);
        AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.set(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
    } catch (Exception ignored) {}
}

public static class ReminderReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        try {
            String title = intent.getStringExtra("title");
            if (title == null) title = "اعلان نورا";
            int id = intent.getIntExtra("id", (int) System.currentTimeMillis());
            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            String channelId = "nora_reminders";
            if (Build.VERSION.SDK_INT >= 26) {
                NotificationChannel ch = new NotificationChannel(channelId, "اعلان‌ها", NotificationManager.IMPORTANCE_HIGH);
                nm.createNotificationChannel(ch);
            }
            Intent open = new Intent(context, MainActivity.class);
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
            PendingIntent contentIntent = PendingIntent.getActivity(context, id, open, flags);
            Notification.Builder builder;
            if (Build.VERSION.SDK_INT >= 26) builder = new Notification.Builder(context, channelId);
            else builder = new Notification.Builder(context);
            builder.setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setContentTitle(title)
                    .setContentText("زمان یادآوری شما فرا رسیده است")
                    .setAutoCancel(true)
                    .setContentIntent(contentIntent);
            if (Build.VERSION.SDK_INT >= 16) nm.notify(id, builder.build());
        } catch (Exception ignored) {}
    }
}

void company() {
    LinearLayout b = begin("مدیریت شرکت و پرسنل", true);
    String compName = pf.getString("company", "");
    String brandName = compName.length() == 0 ? "حسابداری نورا" : compName;
    b.addView(statCard("شرکت / مجموعه", brandName, BLUE), mp(8));
    int staffCount = (int) num("SELECT COUNT(*) FROM staff");
    int taskCount = (int) num("SELECT COUNT(*) FROM tasks");
    b.addView(statCard("تعداد پرسنل", fa(String.valueOf(staffCount)), GREEN), mp(8));
    b.addView(statCard("تعداد کارهای تعریف‌شده", fa(String.valueOf(taskCount)), TEAL), mp(8));
    b.addView(btn("لیست پرسنل", NAVY2, new Runnable() { public void run() { tasksFilterStaff = null; show("staff"); } }), mp(20));
    b.addView(btn("نمایش کارهای تعریف‌شده", SAVE, new Runnable() { public void run() { tasksFilterStaff = null; show("tasks"); } }), mp(8));
    b.addView(btn("افزودن پرسنل جدید", TEAL, new Runnable() { public void run() { newStaff(); } }), mp(8));
    b.addView(btn("سوابق", NAVY2, new Runnable() { public void run() { show("logs"); } }), mp(8));
    end();
}

void staff() {
    LinearLayout b = begin("لیست پرسنل", true);
    ArrayList<String[]> list = rows("SELECT id,fname,lname,role,salary,active FROM staff ORDER BY lname");
    if (list.size() == 0) b.addView(empty("پرسنلی تعریف نشده است"));
    for (final String[] r : list) {
        String status = r[5].equals("0") ? "غیرفعال" : "فعال";
        b.addView(itemCard(r[1] + " " + r[2], "سمت: " + r[3] + " | حقوق: " + money(parseD(r[4])) + " ریال | " + status, "‹", BLUE, new Runnable() {
            public void run() { staffDetail(r[0]); }
        }), mp(8));
    }
    bottomBar("تعداد پرسنل", list.size(), BLUE, 0xFFDBEAFE, new Runnable() { public void run() { newStaff(); } });
    end();
}

void newStaff() {
    LinearLayout b = col();
    final EditText fname = field("نام", false, "");
    final EditText lname = field("نام خانوادگی", false, "");
    final EditText age = field("سن", true, "");
    age.setTag("ignore_grouping");
    final EditText phone = field("شماره تماس", true, "");
    phone.setFilters(new InputFilter[]{new InputFilter.LengthFilter(11)});
    phone.setTag("ignore_grouping");
    final EditText nid = field("کد ملی", true, "");
    nid.setTag("ignore_grouping");
    final EditText address = field("آدرس", false, "");
    final EditText salary = field("حقوق ماهانه (ریال)", true, "");
    final EditText dueDate = dateField("موعد سررسید حقوق", fa(today()));
    final ArrayList<String> roles = toList("کارمند", "کارفرما", "مدیر");
    final Spinner spRole = styledSpinner(roles, 0);
    final ArrayList<String> fields = toList("انباردار", "حسابدار", "کارگر ساده", "منشی", "فروشنده");
    final Spinner spField = styledSpinner(fields, 0);
    b.addView(row2(labeled("نام", fname), labeled("نام خانوادگی", lname)), mp(8));
    b.addView(row2(labeled("سن", age), labeled("شماره تماس", phone)), mp(8));
    b.addView(labeled("کد ملی", nid), mp(8));
    b.addView(labeled("آدرس", address), mp(8));
    b.addView(row2(labeled("درجه / سمت", spRole), labeled("شاخه فعالیت", spField)), mp(8));
    b.addView(labeled("حقوق ماهانه", salary), mp(8));
    b.addView(labeled("موعد سررسید حقوق", dueDate), mp(8));
    final Dialog d = sheet("افزودن پرسنل", b);
    b.addView(btn("ذخیره", SAVE, new Runnable() {
        public void run() {
            if (val(fname).length() == 0 || val(lname).length() == 0) { toast("نام و نام خانوادگی الزامی است"); return; }
            ContentValues cv = new ContentValues();
            cv.put("fname", val(fname));
            cv.put("lname", val(lname));
            cv.put("age", (int) parseD(val(age)));
            cv.put("phone", val(phone));
            cv.put("nid", val(nid));
            cv.put("address", val(address));
            cv.put("role", spRole.getSelectedItem().toString());
            cv.put("field", spField.getSelectedItem().toString());
            cv.put("salary", parseD(val(salary)));
            cv.put("due_date", normalize(val(dueDate)));
            cv.put("active", 1);
            db.insert("staff", null, cv);
            d.dismiss();
            toast("پرسنل ثبت شد");
            render();
        }
    }), mp(12));
}

void editStaff(final String id) {
    ArrayList<String[]> a = rows("SELECT fname,lname,age,role,field,phone,nid,address,salary,due_date,active FROM staff WHERE id=?", id);
    if (a.size() == 0) return;
    final String[] r = a.get(0);
    LinearLayout b = col();
    final EditText fname = field("نام", false, r[0]);
    final EditText lname = field("نام خانوادگی", false, r[1]);
    final EditText age = field("سن", true, r[2]); age.setTag("ignore_grouping");
    final EditText phone = field("شماره تماس", true, r[5]); phone.setFilters(new InputFilter[]{new InputFilter.LengthFilter(11)}); phone.setTag("ignore_grouping");
    final EditText nid = field("کد ملی", true, r[6]); nid.setTag("ignore_grouping");
    final EditText address = field("آدرس", false, r[7]);
    final EditText salary = field("حقوق ماهانه (ریال)", true, r[8]);
    final EditText dueDate = dateField("موعد سررسید حقوق", r[9].length() > 0 ? fa(r[9]) : fa(today()));
    final ArrayList<String> roles = toList("کارمند", "کارفرما", "مدیر");
    int roleIdx = roles.indexOf(r[3]); if (roleIdx < 0) roleIdx = 0;
    final Spinner spRole = styledSpinner(roles, roleIdx);
    final ArrayList<String> fields = toList("انباردار", "حسابدار", "کارگر ساده", "منشی", "فروشنده");
    int fieldIdx = fields.indexOf(r[4]); if (fieldIdx < 0) fieldIdx = 0;
    final Spinner spField = styledSpinner(fields, fieldIdx);
    final boolean[] activeState = {r[10].equals("1")};
    b.addView(row2(labeled("نام", fname), labeled("نام خانوادگی", lname)), mp(8));
    b.addView(row2(labeled("سن", age), labeled("شماره تماس", phone)), mp(8));
    b.addView(labeled("کد ملی", nid), mp(8));
    b.addView(labeled("آدرس", address), mp(8));
    b.addView(row2(labeled("درجه / سمت", spRole), labeled("شاخه فعالیت", spField)), mp(8));
    b.addView(labeled("حقوق ماهانه", salary), mp(8));
    b.addView(labeled("موعد سررسید حقوق", dueDate), mp(8));
    b.addView(switchRow("فعال", "اگر خاموش باشد در لیست اعلان‌ها نمی‌آید", activeState[0], new Runnable() {
        public void run() { activeState[0] = !activeState[0]; }
    }), mp(8));
    final Dialog d = sheet("ویرایش مشخصات پرسنل", b);
    b.addView(btn("ذخیره تغییرات", SAVE, new Runnable() {
        public void run() {
            if (val(fname).length() == 0 || val(lname).length() == 0) { toast("نام و نام خانوادگی الزامی است"); return; }
            ContentValues cv = new ContentValues();
            cv.put("fname", val(fname));
            cv.put("lname", val(lname));
            cv.put("age", (int) parseD(val(age)));
            cv.put("phone", val(phone));
            cv.put("nid", val(nid));
            cv.put("address", val(address));
            cv.put("role", spRole.getSelectedItem().toString());
            cv.put("field", spField.getSelectedItem().toString());
            cv.put("salary", parseD(val(salary)));
            cv.put("due_date", normalize(val(dueDate)));
            cv.put("active", activeState[0] ? 1 : 0);
            db.update("staff", cv, "id=?", new String[]{id});
            d.dismiss();
            toast("تغییرات ذخیره شد");
            render();
        }
    }), mp(12));
}

void staffDetail(final String id) {
    ArrayList<String[]> a = rows("SELECT fname,lname,role,field,salary,phone,due_date FROM staff WHERE id=?", id);
    if (a.size() == 0) return;
    final String[] r = a.get(0);
    LinearLayout b = col();
    b.addView(tv(r[0] + " " + r[1], 16, TEXT, true));
    b.addView(tv("سمت: " + r[2] + " | فعالیت: " + r[3], 13, MUTED, false), mp(5));
    b.addView(tv("شماره تماس: " + fa(r[5]), 13, MUTED, false), mp(5));
    if (r[6].length() > 0) b.addView(tv("موعد سررسید حقوق: " + fa(r[6]), 13, MUTED, false), mp(5));
    b.addView(tv("حقوق ماهانه: " + money(parseD(r[4])) + " ریال", 14, GREEN, true), mp(10));
    final Dialog[] dd = new Dialog[1];
    dd[0] = sheet("مشخصات پرسنل", b);
    b.addView(btn("تغییر مشخصات پرسنل", NAVY2, new Runnable() { public void run() { dd[0].dismiss(); editStaff(id); } }), mp(14));
    b.addView(btn("نمایش کارهای تعریف‌شده برای پرسنل", SAVE, new Runnable() { public void run() { dd[0].dismiss(); tasksFilterStaff = id; show("tasks"); } }), mp(8));
    b.addView(btn("تعریف کار جدید برای این پرسنل", TEAL, new Runnable() { public void run() { dd[0].dismiss(); currentStaffIdForTask = Integer.parseInt(id); newTaskDialog(); } }), mp(8));
    b.addView(btn("پرداخت حقوق", GREEN, new Runnable() { public void run() { dd[0].dismiss(); paySalary(id, r[4]); } }), mp(8));
    b.addView(btn("پرینت حساب پرسنل", BLUE, new Runnable() { public void run() { dd[0].dismiss(); printPdf("صورت‌حساب پرسنل", staffStatementLines(id)); } }), mp(8));
    b.addView(btn("حذف پرسنل", RED, new Runnable() {
        public void run() {
            dd[0].dismiss();
            confirm("این پرسنل حذف شود؟", new Runnable() { public void run() { exec("DELETE FROM staff WHERE id=?", id); exec("DELETE FROM tasks WHERE staff_id=?", id); render(); } });
        }
    }), mp(8));
}

void paySalary(final String staffId, String baseSalary) {
    LinearLayout b = col();
    final EditText amount = field("مبلغ پرداختی (ریال)", true, baseSalary);
    final EditText date = dateField("تاریخ پرداخت", fa(today()));
    b.addView(labeled("مبلغ", amount), mp(8));
    b.addView(labeled("تاریخ", date), mp(8));
    final Dialog d = sheet("پرداخت حقوق", b);
    b.addView(btn("ثبت پرداخت", SAVE, new Runnable() {
        public void run() {
            double amt = parseD(val(amount));
            if (amt <= 0) { toast("مبلغ نامعتبر است"); return; }
            ContentValues cv = new ContentValues();
            cv.put("staff_id", staffId);
            cv.put("date", normalize(val(date)));
            cv.put("amount", amt);
            cv.put("descr", "پرداخت حقوق");
            db.insert("salary_pay", null, cv);
            ContentValues cvDoc = new ContentValues();
            cvDoc.put("kind", "expense");
            cvDoc.put("date", normalize(val(date)));
            cvDoc.put("descr", "پرداخت حقوق پرسنل");
            cvDoc.put("debit", amt);
            db.insert("doc", null, cvDoc);
            d.dismiss();
            toast("حقوق پرداخت شد");
            render();
        }
    }), mp(12));
}

ArrayList<String> staffStatementLines(String staffId) {
    ArrayList<String> out = new ArrayList<String>();
    String brand = pf.getString("company", "حسابداری نورا");
    out.add("*** " + brand + " ***");
    out.add("صورت‌حساب پرسنل");
    out.add("تاریخ تهیه: " + today());
    out.add("--------------------------------------------------");
    ArrayList<String[]> info = rows("SELECT fname,lname,role,salary FROM staff WHERE id=?", staffId);
    if (info.size() > 0) {
        out.add("نام پرسنل: " + info.get(0)[0] + " " + info.get(0)[1]);
        out.add("سمت: " + info.get(0)[2] + " | حقوق ماهانه: " + money(parseD(info.get(0)[3])) + " ریال");
        out.add("--------------------------------------------------");
    }
    out.add("تاریخ | شرح | مبلغ (ریال)");
    out.add("--------------------------------------------------");
    double sum = 0;
    for (String[] r : rows("SELECT date,descr,amount FROM salary_pay WHERE staff_id=? ORDER BY date", staffId)) {
        sum += parseD(r[2]);
        out.add(fa(r[0]) + " | " + r[1] + " | " + money(parseD(r[2])));
    }
    out.add("--------------------------------------------------");
    out.add("جمع پرداختی‌ها: " + money(sum) + " ریال");
    out.add("--------------------------------------------------");
    out.add("حسابداری نورا | NORA ACCOUNTING");
    return out;
}void newTaskDialog() {
    LinearLayout b = col();
    final EditText title = field("عنوان کار", false, "");
    final EditText desc = field("توضیحات", false, "");
    final EditText attach = field("فایل ضمیمه (عکس یا PDF)", false, "");
    attach.setFocusable(false);
    attach.setOnClickListener(new View.OnClickListener() {
        public void onClick(View v) {
            pendingAttachTarget = attach;
            pendingAttachUri = "";
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "application/pdf"});
            startActivityForResult(intent, PICK_FILE_REQ);
        }
    });
    b.addView(labeled("عنوان", title), mp(8));
    b.addView(labeled("توضیحات", desc), mp(8));
    b.addView(labeled("ضمیمه", attach), mp(8));
    final Dialog d = sheet("تعریف کار جدید", b);
    b.addView(btn("ثبت کار", SAVE, new Runnable() {
        public void run() {
            if (val(title).length() == 0) { toast("عنوان کار را وارد کنید"); return; }
            ContentValues cv = new ContentValues();
            cv.put("staff_id", currentStaffIdForTask);
            cv.put("title", val(title));
            cv.put("descr", val(desc));
            cv.put("date", today());
            cv.put("status", 0);
            cv.put("attach_uri", pendingAttachUri);
            db.insert("tasks", null, cv);
            pendingAttachUri = "";
            pendingAttachTarget = null;
            d.dismiss();
            toast("کار تعریف شد");
            render();
        }
    }), mp(12));
}

void showTasksList() {
    LinearLayout b = begin("کارهای پرسنل", true);
    String sql = "SELECT t.id,t.title,t.descr,t.status,t.date,s.fname,s.lname,t.attach_uri,t.staff_id FROM tasks t JOIN staff s ON t.staff_id=s.id ";
    if (tasksFilterStaff != null && tasksFilterStaff.length() > 0) sql += "WHERE t.staff_id=" + tasksFilterStaff + " ";
    sql += "ORDER BY t.id DESC";
    ArrayList<String[]> list = rows(sql);
    if (list.size() == 0) b.addView(empty("کاری تعریف نشده است"));
    for (final String[] r : list) {
        String statusStr = r[3].equals("0") ? "در انتظار" : (r[3].equals("1") ? "خوب پیش رفت" : (r[3].equals("2") ? "معمولی" : "انجام نشد"));
        LinearLayout card = col();
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        card.setBackground(rd(CARD_BG, 16, LINE));
        card.setElevation(dp(2));
        card.addView(tv(r[1], 14, TEXT, true));
        card.addView(tv("برای: " + r[5] + " " + r[6], 12, MUTED, false), mp(4));
        if (r[2].length() > 0) card.addView(tv("توضیحات: " + r[2], 12, MUTED, false), mp(3));
        card.addView(tv("وضعیت: " + statusStr + " | تاریخ: " + fa(r[4]), 12, TEXT, true), mp(6));
        if (r[7] != null && r[7].length() > 0) {
            LinearLayout inner = row();
            inner.setPadding(0, dp(6), 0, dp(6));
            inner.addView(tv("📎 مشاهده فایل ضمیمه", 12, BLUE, true));
            click(inner, new Runnable() {
                public void run() {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW);
                        intent.setDataAndType(Uri.parse(r[7]), "*/*");
                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        startActivity(intent);
                    } catch (Exception e) { toast("برنامه‌ای برای باز کردن فایل یافت نشد"); }
                }
            });
            card.addView(inner);
        }
        LinearLayout icons = row();
        icons.setGravity(Gravity.END);
        IconView smile = new IconView(this, "smile", r[3].equals("1") ? GREEN : MUTED);
        IconView neutral = new IconView(this, "neutral", r[3].equals("2") ? BLUE : MUTED);
        IconView sad = new IconView(this, "sad", r[3].equals("3") ? RED : MUTED);
        click(smile, new Runnable() { public void run() { exec("UPDATE tasks SET status=1 WHERE id=?", r[0]); render(); } });
        click(neutral, new Runnable() { public void run() { exec("UPDATE tasks SET status=2 WHERE id=?", r[0]); render(); } });
        click(sad, new Runnable() { public void run() { exec("UPDATE tasks SET status=3 WHERE id=?", r[0]); render(); } });
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(32), dp(32));
        ilp.setMargins(dp(6), 0, dp(6), 0);
        icons.addView(smile, ilp);
        icons.addView(neutral, ilp);
        icons.addView(sad, ilp);
        TextView del = ctr(tv("حذف کار", 12, RED, true));
        click(del, new Runnable() {
            public void run() {
                confirm("این کار حذف شود؟", new Runnable() { public void run() { exec("DELETE FROM tasks WHERE id=?", r[0]); render(); } });
            }
        });
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(WRAP, WRAP);
        dlp.setMargins(dp(10), 0, 0, 0);
        icons.addView(del, dlp);
        card.addView(icons, mp(10));
        card.setAlpha(0f);
        card.setTranslationY(dp(20));
        b.addView(card, mp(8));
        card.animate().alpha(1f).translationY(0f).setDuration(280).start();
    }
    end();
}

void more() {
    LinearLayout b = begin("بیشتر", false);
    b.addView(settingsRow("مدیریت شرکت و پرسنل", "پرسنل، کارها و حقوق", "users", TEAL, new Runnable() { public void run() { show("company"); } }), mp(8));
    b.addView(settingsRow("مشتریان", "طرف حساب‌ها و مانده‌ها", "users", BLUE, new Runnable() { public void run() { show("cust"); } }), mp(8));
    b.addView(settingsRow("بانک‌ها و صندوق", "حساب‌های بانکی", "bank", GREEN, new Runnable() { public void run() { show("bank"); } }), mp(8));
    b.addView(settingsRow("چک‌ها", "مدیریت چک‌ها", "cheque", TEAL, new Runnable() { public void run() { show("chq"); } }), mp(8));
    b.addView(settingsRow("صورت‌حساب (معین)", "صورت‌حساب جدولی و پرینت", "doc", BLUE, new Runnable() { public void run() { show("stmt"); } }), mp(8));
    b.addView(settingsRow("سود و زیان", "گزارش و نمودار", "chart", SAVE, new Runnable() { public void run() { show("pl"); } }), mp(8));
    b.addView(settingsRow("رتبه‌بندی مشتریان", "بهترین مشتری‌ها بر اساس گردش", "star", SAVE, new Runnable() { public void run() { show("ranking"); } }), mp(8));
    b.addView(settingsRow("خروجی اکسل", "خروجی فایل xlsx", "doc", GREEN, new Runnable() { public void run() { excelMenu(); } }), mp(8));
    b.addView(settingsRow("راس‌گیری چک‌ها", "محاسبه تاریخ راس", "scale", 0xFF6D28D9, new Runnable() { public void run() { show("rasg"); } }), mp(8));
    b.addView(settingsRow("اعلان‌ها", "مدیریت اعلان‌ها", "bell", 0xFFF59E0B, new Runnable() { public void run() { show("reminders"); } }), mp(8));
    b.addView(settingsRow("سوابق", "تاریخچه فعالیت‌ها", "clock", 0xFF0284C7, new Runnable() { public void run() { show("logs"); } }), mp(8));
    b.addView(settingsRow("تنظیمات", "تنظیمات برنامه", "gear", MUTED, new Runnable() { public void run() { show("settings"); } }), mp(8));
    end();
}

void showLogs() {
    LinearLayout b = begin("سوابق", true);
    final String[] kinds = {"همه", "action", "delete", "cheque"};
    final String[] kindNames = {"همه", "کارهای انجام‌شده", "حذف‌شده‌ها", "چک‌ها"};
    final int[] curFilter = {0};
    LinearLayout filterRow = row();
    for (int i = 0; i < kindNames.length; i++) {
        final int idx = i;
        TextView c = chip(kindNames[i], curFilter[0] == i, new Runnable() { public void run() { curFilter[0] = idx; render(); } });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(WRAP, WRAP);
        lp.setMargins(dp(3), dp(2), dp(3), dp(2));
        filterRow.addView(c, lp);
    }
    b.addView(filterRow, mp(8));
    final int[] clearDays = {2, 4, 6, 8};
    LinearLayout daysRow = row();
    for (int i = 0; i < clearDays.length; i++) {
        final int d = clearDays[i];
        TextView c = chip(fa(String.valueOf(d)) + " روز", false, new Runnable() {
            public void run() {
                confirm("سوابق قدیمی‌تر از " + fa(String.valueOf(d)) + " روز حذف شود؟", new Runnable() {
                    public void run() { exec("DELETE FROM logs WHERE ts < ?", dayStr(dayNum(today()) - d)); toast("سوابق قدیمی پاک شد"); render(); }
                });
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(WRAP, WRAP);
        lp.setMargins(dp(3), dp(2), dp(3), dp(2));
        daysRow.addView(c, lp);
    }
    b.addView(ctr(tv("پاکسازی سوابق قدیمی‌تر", 11, MUTED, true)), mp(10));
    b.addView(daysRow);
    ArrayList<String[]> list = rows("SELECT id,ts,kind,descr,extra FROM logs ORDER BY id DESC");
    if (list.size() == 0) b.addView(empty("سابقه‌ای ثبت نشده است"));
    for (final String[] r : list) {
        if (curFilter[0] > 0 && !r[2].equals(kinds[curFilter[0]])) continue;
        LinearLayout card = row();
        card.setPadding(dp(12), dp(10), dp(12), dp(10));
        card.setBackground(rd(CARD_BG, 14, LINE));
        LinearLayout t = col();
        t.addView(tv(r[3], 13, TEXT, true));
        t.addView(tv(fa(r[1]), 11, MUTED, false), mp(2));
        card.addView(t, new LinearLayout.LayoutParams(0, WRAP, 1f));
        if (r[2].equals("delete")) {
            TextView restore = ctr(tv("بازیابی", 12, GREEN, true));
            click(restore, new Runnable() {
                public void run() {
                    try {
                        exec(r[4]);
                        logAction("بازیابی: " + r[3]);
                        toast("بازیابی شد");
                        render();
                    } catch (Exception e) { toast("امکان بازیابی نیست"); }
                }
            });
            card.addView(restore);
        }
        b.addView(card, mp(6));
    }
    end();
}

void stmt() {
    LinearLayout b = begin("صورت‌حساب (معین)", true);
    final Opts po = partyOpts("انتخاب طرف حساب");
    final Spinner ps = po.spin(fv[2]);
    b.addView(labeled("طرف حساب", ps), mp(8));
    LinearLayout btnRow = row();
    btnRow.addView(btn("نمایش در برنامه", NAVY2, new Runnable() {
        public void run() {
            String id = po.get(ps);
            if (id.equals("0")) { toast("طرف حساب را انتخاب کنید"); return; }
            fv[2] = id;
            showStatementDetails(id);
        }
    }), wt(1, 0, 0, 4, 0));
    btnRow.addView(btn("پرینت / PDF", SAVE, new Runnable() {
        public void run() {
            String id = po.get(ps);
            if (id.equals("0")) { toast("طرف حساب را انتخاب کنید"); return; }
            fv[2] = id;
            printPdf("صورت‌حساب معین", statementLines(id));
        }
    }), wt(1, 4, 0, 0, 0));
    b.addView(btnRow, mp(10));
    if (!fv[2].equals("0")) {
        int idx = po.ids.indexOf(fv[2]);
        if (idx >= 0) ps.setSelection(idx);
    }
    end();
}

void pl() {
    LinearLayout b = begin("سود و زیان", true);
    double sales = invT("sale", null) - invT("sale_return", null);
    double purchases = invT("purchase", null) - invT("purchase_return", null);
    double cost = expenses();
    double result = sales - purchases - cost;
    b.addView(statCard("مجموع فروش", money(sales) + " ریال", GREEN), mp(8));
    b.addView(statCard("مجموع خرید", money(purchases) + " ریال", RED), mp(8));
    b.addView(statCard("هزینه‌ها", money(cost) + " ریال", RED), mp(8));
    b.addView(statCard(result >= 0 ? "سود محاسباتی" : "زیان محاسباتی", money(Math.abs(result)) + " ریال", result >= 0 ? GREEN : RED), mp(8));
    b.addView(sectionTitle("نمودار مقایسه‌ای"));
    BarChartView chart = new BarChartView(this);
    chart.values = new double[]{sales, purchases, cost, Math.abs(result)};
    chart.labels = new String[]{"فروش", "خرید", "هزینه", "سود/زیان"};
    LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(MATCH, dp(190));
    clp.topMargin = dp(10);
    b.addView(chart, clp);
    final ArrayList<String> lines = new ArrayList<String>();
    lines.add("*** " + pf.getString("company", "حسابداری نورا") + " ***");
    lines.add("گزارش سود و زیان");
    lines.add("تاریخ تهیه: " + today());
    lines.add("--------------------------------------------------");
    lines.add("مجموع فروش: " + money(sales) + " ریال");
    lines.add("مجموع خرید: " + money(purchases) + " ریال");
    lines.add("هزینه‌ها: " + money(cost) + " ریال");
    lines.add("--------------------------------------------------");
    lines.add((result >= 0 ? "سود محاسباتی: " : "زیان محاسباتی: ") + money(Math.abs(result)) + " ریال");
    lines.add("--------------------------------------------------");
    lines.add("حسابداری نورا | NORA ACCOUNTING");
    b.addView(btn("پرینت / PDF گزارش", SAVE, new Runnable() {
        public void run() { printPdf("گزارش سود و زیان", lines); }
    }), mp(14));
    end();
}

void rasg() {
    LinearLayout b = begin("راس‌گیری چک‌ها", true);
    ArrayList<String[]> list = rows("SELECT due,amount,chq FROM pay WHERE method='cheque' AND status=0 AND due<>''");
    double total = 0, weighted = 0;
    int base = dayNum(today());
    for (String[] r : list) {
        double amt = parseD(r[1]);
        int days = Math.max(0, dayNum(r[0]) - base);
        total += amt;
        weighted += amt * days;
    }
    b.addView(statCard("تعداد چک‌های در جریان", fa(String.valueOf(list.size())), BLUE), mp(8));
    b.addView(statCard("مجموع مبلغ چک‌ها", money(total) + " ریال", GREEN), mp(8));
    if (total > 0) {
        double avg = weighted / total;
        b.addView(statCard("میانگین فاصله تا سررسید", fa(String.valueOf(Math.round(avg))) + " روز", NAVY2), mp(8));
        b.addView(statCard("تاریخ تقریبی راس", fa(dayStr(base + (int) Math.round(avg))), SAVE), mp(8));
    } else {
        b.addView(empty("چک در جریان برای راس‌گیری وجود ندارد"));
    }
    end();
}void showStatementDetails(String id) {
    if (id == null || id.equals("0")) return;
    String name = rows("SELECT name FROM party WHERE id=?", id).get(0)[0];
    LinearLayout b = col();
    b.setBackgroundColor(0xFFFFFFFF);
    b.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    b.setPadding(dp(10), dp(10), dp(10), dp(10));

    // هدر حساب معین
    LinearLayout hdrTop = col();
    hdrTop.setGravity(Gravity.CENTER);
    hdrTop.addView(ctr(tv("حساب معین", 18, 0xFF0E7C7B, true)));
    hdrTop.addView(ctr(tv(pf.getString("company", "حسابداری نورا"), 13, MUTED, true)), mp(2));
    b.addView(hdrTop, mp(4));

    // اطلاعات طرف حساب + تاریخ
    LinearLayout metaRow = row();
    metaRow.setPadding(dp(8), dp(8), dp(8), dp(8));
    metaRow.setBackground(rd(0xFFF0F9F9, 8));
    LinearLayout colRight = col();
    colRight.addView(tv("صورت حساب: " + name, 11, TEXT, true));
    ArrayList<String[]> pinfo = rows("SELECT phone,addr FROM party WHERE id=?", id);
    String phone = pinfo.size() > 0 ? pinfo.get(0)[0] : "";
    String addr = pinfo.size() > 0 ? pinfo.get(0)[1] : "";
    if (phone.length() > 0) colRight.addView(tv("تلفن: " + fa(phone), 10, MUTED, false), mp(2));
    if (addr.length() > 0) colRight.addView(tv("آدرس: " + addr, 10, MUTED, false), mp(2));
    metaRow.addView(colRight, new LinearLayout.LayoutParams(0, WRAP, 1.6f));
    LinearLayout colLeft = col();
    colLeft.setGravity(Gravity.END);
    colLeft.addView(tv("تاریخ تهیه: " + fa(today()), 11, TEXT, true));
    metaRow.addView(colLeft, new LinearLayout.LayoutParams(0, WRAP, 1f));
    b.addView(metaRow, mp(6));

    // جدول مطابق عکس: ردیف | تاریخ | شرح | بدهکار | بستانکار | مانده | ن ش
    LinearLayout hdr = row();
    hdr.setBackground(rd(0xFF0E7C7B, 6));
    hdr.setPadding(dp(4), dp(7), dp(4), dp(7));
    hdr.addView(tv("ردیف", 9, 0xFFFFFFFF, true), wt(0.5f, 2, 0, 2, 0));
    hdr.addView(tv("تاریخ", 9, 0xFFFFFFFF, true), wt(1.1f, 2, 0, 2, 0));
    hdr.addView(tv("شرح", 9, 0xFFFFFFFF, true), wt(1.9f, 2, 0, 2, 0));
    hdr.addView(tv("بدهکار", 9, 0xFFFFFFFF, true), wt(1.3f, 2, 0, 2, 0));
    hdr.addView(tv("بستانکار", 9, 0xFFFFFFFF, true), wt(1.3f, 2, 0, 2, 0));
    hdr.addView(tv("مانده", 9, 0xFFFFFFFF, true), wt(1.4f, 2, 0, 2, 0));
    hdr.addView(tv("ن ش", 9, 0xFFFFFFFF, true), wt(0.5f, 2, 0, 2, 0));
    b.addView(hdr, mp(8));

    // سطر منقول از صفحه قبل (خلاصه)
    double totalDebit = 0, totalCredit = 0;
    ArrayList<String[]> led = ledgerRows(id);
    int idx = 1;
    for (String[] r : led) {
        double deb = parseD(r[2]);
        double cred = parseD(r[3]);
        totalDebit += deb;
        totalCredit += cred;
        String nesh = r[4].contains("بد") ? "بد" : "بس";
        LinearLayout rw = row();
        rw.setPadding(dp(4), dp(6), dp(4), dp(6));
        rw.setBackground(rd(idx % 2 == 0 ? 0xFFF0F9F9 : 0xFFFFFFFF, 2));
        rw.addView(tv(fa(String.valueOf(idx)), 9, TEXT, false), wt(0.5f, 2, 0, 2, 0));
        rw.addView(tv(fa(r[0]), 9, TEXT, false), wt(1.1f, 2, 0, 2, 0));
        rw.addView(tv(r[1], 9, TEXT, false), wt(1.9f, 2, 0, 2, 0));
        rw.addView(tv(deb > 0 ? money(deb) : "-", 9, TEXT, false), wt(1.3f, 2, 0, 2, 0));
        rw.addView(tv(cred > 0 ? money(cred) : "-", 9, TEXT, false), wt(1.3f, 2, 0, 2, 0));
        rw.addView(tv(r[4].replace(" بد","").replace(" بس",""), 9, TEXT, true), wt(1.4f, 2, 0, 2, 0));
        rw.addView(tv(nesh, 9, TEXT, false), wt(0.5f, 2, 0, 2, 0));
        b.addView(rw);
        View line = new View(this);
        line.setBackgroundColor(LINE);
        b.addView(line, new LinearLayout.LayoutParams(MATCH, 1));
        idx++;
    }

    // سطر جمع کل
    LinearLayout sumRow = row();
    sumRow.setBackground(rd(0xFFCCFBF1, 6));
    sumRow.setPadding(dp(4), dp(7), dp(4), dp(7));
    sumRow.addView(tv("جمع کل", 10, SAVE, true), wt(0.5f, 2, 0, 2, 0));
    sumRow.addView(tv("-", 10, SAVE, true), wt(1.1f, 2, 0, 2, 0));
    sumRow.addView(tv("-", 10, SAVE, true), wt(1.9f, 2, 0, 2, 0));
    sumRow.addView(tv(money(totalDebit), 10, SAVE, true), wt(1.3f, 2, 0, 2, 0));
    sumRow.addView(tv(money(totalCredit), 10, SAVE, true), wt(1.3f, 2, 0, 2, 0));
    double finalBal = totalDebit - totalCredit;
    sumRow.addView(tv(money(Math.abs(finalBal)), 10, SAVE, true), wt(1.4f, 2, 0, 2, 0));
    sumRow.addView(tv(finalBal >= 0 ? "بد" : "بس", 10, SAVE, true), wt(0.5f, 2, 0, 2, 0));
    b.addView(sumRow, mp(8));

    double bal = balance(id);
    b.addView(tv((bal >= 0 ? "مانده بدهکار: " : "مانده بستانکار: ") + money(Math.abs(bal)) + " ریال", 13, SAVE, true), mp(10));
    b.addView(ctr(tv("نرم‌افزار حسابداری نورا | NORA ACCOUNTING", 10, 0xFF0E7C7B, true)), mp(10));

    sheet("نمایش صورت‌حساب", b);
}

ArrayList<String[]> ledgerRows(String partyId) {
    ArrayList<String[]> all = new ArrayList<String[]>();
    for (String[] r : rows("SELECT type,num,date,total FROM inv WHERE party=?", partyId)) {
        double t = parseD(r[3]);
        double d = 0, c = 0;
        if (r[0].equals("sale")) d = t;
        else if (r[0].equals("purchase")) c = t;
        else if (r[0].equals("sale_return")) c = t;
        else if (r[0].equals("purchase_return")) d = t;
        all.add(new String[]{r[2], typeName(r[0]) + " شماره " + fa(r[1]), String.valueOf(d), String.valueOf(c)});
    }
    for (String[] r : rows("SELECT type,date,amount FROM pay WHERE party=? AND status<>3", partyId)) {
        double t = parseD(r[2]);
        double d = r[0].equals("pay") ? t : 0;
        double c = r[0].equals("receive") ? t : 0;
        all.add(new String[]{r[1], r[0].equals("receive") ? "دریافت" : "پرداخت", String.valueOf(d), String.valueOf(c)});
    }
    for (String[] r : rows("SELECT date,descr,debit,credit FROM doc WHERE party=?", partyId)) {
        all.add(new String[]{r[0], r[1], r[2], r[3]});
    }
    java.util.Collections.sort(all, new java.util.Comparator<String[]>() {
        public int compare(String[] a, String[] b) { return dayNum(a[0]) - dayNum(b[0]); }
    });
    ArrayList<String[]> out = new ArrayList<String[]>();
    double run = 0;
    for (String[] r : all) {
        double d = parseD(r[2]), c = parseD(r[3]);
        run += d - c;
        out.add(new String[]{r[0], r[1], d > 0 ? money(d) : "-", c > 0 ? money(c) : "-", money(run) + (run >= 0 ? " بد" : " بس")});
    }
    return out;
}

ArrayList<String> statementLines(String partyId) {
    ArrayList<String> out = new ArrayList<String>();
    String brand = pf.getString("company", "حسابداری نورا");
    String partyName = rows("SELECT name FROM party WHERE id=?", partyId).get(0)[0];
    ArrayList<String[]> pinfo = rows("SELECT phone,addr FROM party WHERE id=?", partyId);
    String phone = pinfo.size() > 0 ? pinfo.get(0)[0] : "";
    String addr = pinfo.size() > 0 ? pinfo.get(0)[1] : "";
    out.add("============================== حساب معین ==============================");
    out.add("*** " + brand + " ***");
    out.add("تاریخ تهیه گزارش: " + today());
    out.add("صورت‌حساب: " + partyName);
    if (phone.length() > 0) out.add("تلفن: " + fa(phone));
    if (addr.length() > 0) out.add("آدرس: " + addr);
    out.add("----------------------------------------------------------------------------------------------------");
    out.add("ردیف | تاریخ | شرح | بدهکار | بستانکار | مانده | ن ش");
    out.add("----------------------------------------------------------------------------------------------------");
    ArrayList<String[]> led = ledgerRows(partyId);
    int idx = 1;
    for (String[] r : led) {
        String nesh = r[4].contains("بد") ? "بد" : "بس";
        out.add(idx + " | " + fa(r[0]) + " | " + r[1] + " | " + r[2] + " | " + r[3] + " | " + r[4].replace(" بد","").replace(" بس","") + " | " + nesh);
        idx++;
    }
    out.add("----------------------------------------------------------------------------------------------------");
    double bal = balance(partyId);
    out.add((bal >= 0 ? "مانده بدهکار: " : "مانده بستانکار: ") + money(Math.abs(bal)) + " ریال");
    out.add("============================== پایان ==============================");
    out.add("حسابداری نورا | NORA ACCOUNTING");
    return out;
}

void printPdf(final String title, final ArrayList<String> lines) {
    try {
        android.print.PrintManager manager = (android.print.PrintManager) getSystemService(Context.PRINT_SERVICE);
        if (manager == null) { toast("سرویس چاپ در دستگاه یافت نشد"); return; }
        android.print.PrintDocumentAdapter adapter = new android.print.PrintDocumentAdapter() {
            @Override public void onLayout(android.print.PrintAttributes o, android.print.PrintAttributes n, android.os.CancellationSignal c, LayoutResultCallback cb, Bundle e) {
                cb.onLayoutFinished(new android.print.PrintDocumentInfo.Builder("NORA_Print.pdf").setContentType(android.print.PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).build(), true);
            }
            @Override public void onWrite(android.print.PageRange[] p, android.os.ParcelFileDescriptor dest, android.os.CancellationSignal c, WriteResultCallback cb) {
                try {
                    FileOutputStream out = new FileOutputStream(dest.getFileDescriptor());
                    createPdf(title, lines, out);
                    out.close();
                    cb.onWriteFinished(new android.print.PageRange[]{android.print.PageRange.ALL_PAGES});
                } catch (Exception e) { cb.onWriteFailed("خطا در تولید فایل چاپی"); }
            }
        };
        manager.print(title, adapter, new android.print.PrintAttributes.Builder().setMediaSize(android.print.PrintAttributes.MediaSize.ISO_A4).build());
    } catch (Exception e) { toast("امکان اجرای چاپ وجود ندارد"); }
}

void createPdf(String title, ArrayList<String> lines, java.io.OutputStream output) throws Exception {
    android.graphics.pdf.PdfDocument document = new android.graphics.pdf.PdfDocument();
    Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    paint.setColor(Color.BLACK); paint.setTextSize(10); paint.setTextAlign(Paint.Align.RIGHT);
    Paint boldPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    boldPaint.setColor(Color.BLACK); boldPaint.setTextSize(12);
    boldPaint.setTypeface(Typeface.DEFAULT_BOLD); boldPaint.setTextAlign(Paint.Align.RIGHT);
    Paint linePaint = new Paint();
    linePaint.setColor(Color.LTGRAY); linePaint.setStrokeWidth(1);
    Paint footer = new Paint(Paint.ANTI_ALIAS_FLAG);
    footer.setColor(Color.GRAY); footer.setTextSize(9); footer.setTextAlign(Paint.Align.CENTER);
    int pageNum = 1;
    android.graphics.pdf.PdfDocument.PageInfo info = new android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, pageNum).create();
    android.graphics.pdf.PdfDocument.Page page = document.startPage(info);
    Canvas canvas = page.getCanvas();
    canvas.drawColor(Color.WHITE);
    canvas.drawText(title, 550, 46, boldPaint);
    canvas.drawLine(40, 64, 550, 64, linePaint);
    int y = 90;
    for (String line : lines) {
        if (y > 800) {
            canvas.save(); canvas.rotate(-90, 20, 420);
            canvas.drawText("NORA ACCOUNTING", 20, 420, footer); canvas.restore();
            canvas.drawText("صفحه " + pageNum, 297, 825, footer);
            document.finishPage(page);
            pageNum++;
            info = new android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, pageNum).create();
            page = document.startPage(info);
            canvas = page.getCanvas();
            canvas.drawColor(Color.WHITE);
            canvas.drawText(title, 550, 46, boldPaint);
            canvas.drawLine(40, 64, 550, 64, linePaint);
            y = 90;
        }
        if (line == null) line = "";
        boolean bold = line.contains("***") || line.contains("===") || line.contains("جمع کل")
                || line.contains("مانده") || line.contains("صورت‌حساب") || line.contains("فاکتور");
        if (line.length() > 92) {
            String p1 = line.substring(0, 92), p2 = line.substring(92);
            canvas.drawText(p1, 550, y, bold ? boldPaint : paint); y += 14;
            canvas.drawText(p2, 550, y, bold ? boldPaint : paint);
        } else {
            canvas.drawText(line, 550, y, bold ? boldPaint : paint);
        }
        y += 14;
    }
    canvas.save(); canvas.rotate(-90, 20, 420);
    canvas.drawText("NORA ACCOUNTING", 20, 420, footer); canvas.restore();
    canvas.drawText("صفحه " + pageNum, 297, 825, footer);
    document.finishPage(page);
    document.writeTo(output);
    document.close();
}    View settingsRow(String title, String sub, String iconName, int color, final Runnable r) {
        LinearLayout row = row();
        row.setPadding(dp(12), dp(10), dp(12), dp(10));
        row.setBackground(rd(CARD_BG, 16, LINE));
        row.setElevation(dp(1));
        row.addView(iconBox(iconName, color, 44, 24, 22));
        LinearLayout texts = col();
        texts.setPadding(dp(10), 0, 0, 0);
        texts.addView(tv(title, 14, TEXT, true));
        if (sub != null && sub.length() > 0) texts.addView(tv(sub, 11, MUTED, false), mp(2));
        row.addView(texts, new LinearLayout.LayoutParams(0, WRAP, 1f));
        row.addView(tv("‹", 22, MUTED, true));
        click(row, new Runnable() { public void run() { r.run(); } });
        return row;
    }

    void settings() {
        LinearLayout b = begin("تنظیمات", true);
        LinearLayout profile = col();
        profile.setGravity(Gravity.CENTER);
        profile.setPadding(0, dp(10), 0, dp(6));
        FrameLayout logoWrap = new FrameLayout(this);
        GradientDrawable lg = new GradientDrawable();
        lg.setShape(GradientDrawable.OVAL);
        lg.setColor(lighten(TEAL, 0.8f));
        logoWrap.setBackground(lg);
        String logoPath = pf.getString("logo_path", "");
        if (logoPath.length() > 0 && new File(logoPath).exists()) {
            ImageView iv = new ImageView(this);
            iv.setImageURI(Uri.fromFile(new File(logoPath)));
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(76), dp(76));
            lp.gravity = Gravity.CENTER;
            logoWrap.addView(iv, lp);
        } else {
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(42), dp(42));
            lp.gravity = Gravity.CENTER;
            logoWrap.addView(new IconView(this, "users", TEAL), lp);
        }
        profile.addView(logoWrap, new LinearLayout.LayoutParams(dp(76), dp(76)));
        final String compName = pf.getString("company", "");
        profile.addView(ctr(tv(compName.length() > 0 ? compName : "حسابداری نورا", 18, TEXT, true)), mp(8));
        profile.addView(ctr(tv(compName.length() > 0 ? "مدیریت سیستم" : "مدیر سیستم", 12, MUTED, false)), mp(2));
        LinearLayout.LayoutParams profLp = new LinearLayout.LayoutParams(MATCH, WRAP);
        profLp.setMargins(dp(12), dp(8), dp(12), dp(8));
        b.addView(profile, profLp);

        TextView changeLogoBtn = ctr(tv("تغییر لوگوی مجموعه", 12, BLUE, true));
        click(changeLogoBtn, new Runnable() { public void run() { openLogoPicker(); } });
        b.addView(changeLogoBtn, mp(4));

        b.addView(sectionTitle("تنظیمات"));
        b.addView(settingsRow("حساب بانکی", "اطلاعات بانکی و صندوق", "bank", GREEN, new Runnable() { public void run() { show("bank"); } }), mp(8));
        b.addView(settingsRow("امنیت و حریم خصوصی", "رمز عبور و قفل خودکار (اثر انگشت فعال است)", "lock", BLUE, new Runnable() { public void run() { showSecuritySheet(); } }), mp(8));
        b.addView(settingsRow("نمایش", "تغییر تم و حالت شب و روز", "sun", TEAL, new Runnable() { public void run() { show("themes"); } }), mp(8));
        b.addView(settingsRow("نمایش فاکتور", "رنگ فاکتور و صورت‌حساب", "doc", BLUE, new Runnable() { public void run() { invThemeSheet(); } }), mp(8));
        b.addView(settingsRow("استعلام چک", "سرویس استعلام و کلید API", "search", NAVY2, new Runnable() { public void run() { showInquirySettings(); } }), mp(8));
        b.addView(settingsRow("اعلان‌ها", "مدیریت لیست اعلان‌ها", "bell", 0xFFF59E0B, new Runnable() { public void run() { show("reminders"); } }), mp(8));
        b.addView(sectionTitle("عمومی"));
        b.addView(settingsRow("اطلاعات کسب‌وکار", "نام برند، صندوق و شماره فاکتور", "doc", BLUE, new Runnable() { public void run() { showBusinessSettings(); } }), mp(8));
        b.addView(settingsRow("پشتیبان‌گیری / بازیابی", "بکاپ گرفتن یا بازگردانی", "folder", NAVY2, new Runnable() { public void run() { manualBackupSheet(); } }), mp(8));
        b.addView(settingsRow("بازنشانی", "پاک کردن کامل اطلاعات", "folder", RED, new Runnable() {
            public void run() {
                confirm("تمام اطلاعات، رمز عبور و تنظیمات پاک شود و برنامه از اول شروع شود؟", new Runnable() { public void run() { resetAll(); } });
            }
        }), mp(8));
        b.addView(settingsRow("درباره ما", "سازنده و اطلاعات تماس", "gear", MUTED, new Runnable() { public void run() { showAbout(); } }), mp(8));
        TextView ver = ctr(tv("نسخه ۱.۰.۱", 11, MUTED, false));
        ver.setPadding(0, dp(20), 0, dp(10));
        b.addView(ver);
        end();
    }

    void showBusinessSettings() {
        LinearLayout b = col();
        final EditText company = field("نام مجموعه / برند", false, pf.getString("company", ""));
        final EditText cash = field("موجودی اولیه صندوق (ریال)", true, pf.getString("cash0", "0"));
        final EditText start = field("شماره شروع فاکتور", true, pf.getString("start", "1"));
        start.setTag("ignore_grouping");
        b.addView(labeled("نام مجموعه (در پرینت و بالای صفحه)", company), mp(8));
        b.addView(labeled("موجودی اولیه صندوق", cash), mp(8));
        b.addView(labeled("شماره شروع فاکتور", start), mp(8));
        b.addView(rowWithLogoUpload(), mp(10));
        final Dialog d = sheet("اطلاعات کسب‌وکار", b);
        b.addView(btn("ذخیره تنظیمات", SAVE, new Runnable() {
            public void run() {
                pf.edit()
                        .putString("company", val(company))
                        .putString("cash0", String.valueOf(parseD(val(cash))))
                        .putString("start", String.valueOf(Math.max(1, (int) parseD(val(start))))).apply();
                d.dismiss();
                toast("ذخیره شد");
                show("home");
            }
        }), mp(14));
    }

    LinearLayout rowWithLogoUpload() {
        LinearLayout r = row();
        r.setPadding(dp(6), dp(8), dp(6), dp(8));
        LinearLayout texts = col();
        texts.addView(tv("لوگوی مجموعه", 13, TEXT, true));
        texts.addView(tv("برای تغییر لوگوی فروشگاه روی دکمه بزنید", 11, MUTED, false), mp(2));
        r.addView(texts, new LinearLayout.LayoutParams(0, WRAP, 1f));
        TextView addBtn = ctr(tv("+", 22, WHITE, true));
        addBtn.setBackground(rd(TEAL, 12));
        click(addBtn, new Runnable() { public void run() { openLogoPicker(); } });
        r.addView(addBtn, new LinearLayout.LayoutParams(dp(40), dp(40)));
        return r;
    }

    LinearLayout pinFieldWithEye(final EditText[] holder) {
        LinearLayout box = row();
        box.setBackground(rd(FIELD_BG, 12, LINE));
        box.setPadding(dp(8), dp(4), dp(8), dp(4));
        final EditText e = new EditText(this);
        e.setHint("رمز عبور");
        e.setTextSize(14);
        e.setSingleLine(true);
        e.setHintTextColor(MUTED);
        e.setTextColor(TEXT);
        e.setBackgroundColor(Color.TRANSPARENT);
        e.setInputType(InputType.TYPE_CLASS_NUMBER);
        e.setTransformationMethod(android.text.method.PasswordTransformationMethod.getInstance());
        e.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        e.setPadding(dp(6), dp(6), dp(6), dp(6));
        e.setTag("ignore_grouping");
        box.addView(e, new LinearLayout.LayoutParams(0, WRAP, 1f));
        final IconView eye = new IconView(this, "eye", MUTED);
        click(eye, new Runnable() {
            public void run() {
                if (e.getTransformationMethod() == null) e.setTransformationMethod(android.text.method.PasswordTransformationMethod.getInstance());
                else e.setTransformationMethod(null);
            }
        });
        box.addView(eye, new LinearLayout.LayoutParams(dp(24), dp(24)));
        if (holder != null && holder.length > 0) holder[0] = e;
        return box;
    }

    void openSetPinDialog() {
        LinearLayout b = col();
        final EditText[] h1 = new EditText[1], h2 = new EditText[1];
        b.addView(labeled("رمز جدید (حداقل ۴ رقم)", pinFieldWithEye(h1)), mp(8));
        b.addView(labeled("تکرار رمز جدید", pinFieldWithEye(h2)), mp(8));
        final Dialog d = sheet("تنظیم رمز عبور", b);
        b.addView(btn("ذخیره رمز", SAVE, new Runnable() {
            public void run() {
                String p1 = h1[0].getText().toString().trim();
                String p2 = h2[0].getText().toString().trim();
                if (p1.length() < 4) { toast("رمز باید حداقل ۴ رقم باشد"); return; }
                if (!p1.equals(p2)) { toast("رمزها یکسان نیستند"); return; }
                if (p1.equals("1234") || p1.equals("0000")) { showSnack("هشدار: این رمز ضعیف است"); }
                pf.edit().putString("pin", p1).apply();
                d.dismiss();
                toast("رمز عبور ذخیره شد");
            }
        }), mp(12));
    }

    void showSecuritySheet() {
        LinearLayout b = col();
        b.addView(btn(pf.getString("pin", "").isEmpty() ? "تنظیم رمز عبور" : "تغییر رمز عبور", NAVY2, new Runnable() { public void run() { openSetPinDialog(); } }), mp(8));
        final boolean[] fpOn = {pf.getBoolean("fingerprint_enabled", false)};
        b.addView(switchRow("ورود با اثر انگشت", "با روشن کردن این گزینه، در صفحه قفل می‌توانید با اثر انگشت وارد شوید", fpOn[0], new Runnable() {
            public void run() {
                fpOn[0] = !fpOn[0];
                pf.edit().putBoolean("fingerprint_enabled", fpOn[0]).apply();
            }
        }), mp(8));
        final int[] timeouts = {0, 2, 5, 30, 60};
        final ArrayList<String> tNames = toList("بدون قفل خودکار", "۲ دقیقه", "۵ دقیقه", "۳۰ دقیقه", "۶۰ دقیقه");
        int curTimeout = pf.getInt("lock_timeout", 5);
        int sel = 2;
        for (int i = 0; i < timeouts.length; i++) if (timeouts[i] == curTimeout) sel = i;
        final Spinner spTimeout = styledSpinner(tNames, sel);
        b.addView(labeled("قفل خودکار بعد از خروج از برنامه", spTimeout), mp(10));
        spTimeout.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { pf.edit().putInt("lock_timeout", timeouts[pos]).apply(); }
            public void onNothingSelected(AdapterView<?> p) { }
        });
        sheet("امنیت و حریم خصوصی", b);
    }

    void manualBackupSheet() {
        LinearLayout b = col();
        b.addView(btn("گرفتن بکاپ (خروجی فایل)", SAVE, new Runnable() { public void run() { doBackupExport(); } }), mp(8));
        b.addView(btn("بازگردانی بکاپ (ورود فایل)", NAVY2, new Runnable() { public void run() { doBackupImport(); } }), mp(8));
        final boolean autoOn = pf.getBoolean("auto_backup", false);
        b.addView(switchRow("پشتیبان‌گیری خودکار (هر شب)", "به علت بهبود امنیت فعال باشد بهتر است", autoOn, new Runnable() {
            public void run() {
                pf.edit().putBoolean("auto_backup", !autoOn).apply();
                render();
            }
        }), mp(8));
        sheet("پشتیبان‌گیری دستی", b);
    }

    void showAbout() {
        LinearLayout b = col();
        LinearLayout rowPhone = row();
        rowPhone.addView(tv("شماره تماس: 09915664593", 14, TEXT, true), new LinearLayout.LayoutParams(0, WRAP, 1f));
        IconView ph = new IconView(this, "phone", BLUE);
        click(ph, new Runnable() {
            public void run() {
                try {
                    Intent i = new Intent(Intent.ACTION_DIAL);
                    i.setData(Uri.parse("tel:09915664593"));
                    startActivity(i);
                } catch (Exception e) { toast("امکان تماس نیست"); }
            }
        });
        rowPhone.addView(ph, new LinearLayout.LayoutParams(dp(24), dp(24)));
        b.addView(rowPhone, mp(8));

        LinearLayout rowName = row();
        rowName.addView(tv("سازنده: آقای اشکان حاجی‌زاده", 14, TEXT, true), new LinearLayout.LayoutParams(0, WRAP, 1f));
        rowName.addView(new IconView(this, "users", BLUE), new LinearLayout.LayoutParams(dp(24), dp(24)));
        b.addView(rowName, mp(8));

        LinearLayout rowDate = row();
        rowDate.addView(tv("ساخت برنامه: 1405/9/17", 14, TEXT, true), new LinearLayout.LayoutParams(0, WRAP, 1f));
        rowDate.addView(new IconView(this, "calendar", BLUE), new LinearLayout.LayoutParams(dp(24), dp(24)));
        b.addView(rowDate, mp(8));

        LinearLayout rowAddr = row();
        rowAddr.addView(tv("آدرس: تهران - بازار بزرگ", 14, TEXT, true), new LinearLayout.LayoutParams(0, WRAP, 1f));
        rowAddr.addView(new IconView(this, "location", BLUE), new LinearLayout.LayoutParams(dp(24), dp(24)));
        b.addView(rowAddr, mp(8));

        sheet("درباره ما", b);
    }

    class ThemePreviewView extends View {
        int bgColor, accentColor;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        ThemePreviewView(Context c, int bg, int accent) { super(c); bgColor = bg; accentColor = accent; }
        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight();
            p.setStyle(Paint.Style.FILL);
            p.setColor(bgColor);
            c.drawRoundRect(new RectF(0, 0, w, h), dp(12), dp(12), p);
            p.setColor(accentColor); p.setStrokeWidth(dp(2)); p.setStyle(Paint.Style.STROKE);
            float bx = w * 0.12f, by = h * 0.35f;
            c.drawLine(bx, by, bx, by + h * 0.15f, p);
            c.drawLine(bx + w * 0.07f, by - h * 0.05f, bx + w * 0.07f, by + h * 0.15f, p);
            c.drawLine(bx + w * 0.14f, by - h * 0.12f, bx + w * 0.14f, by + h * 0.15f, p);
            p.setStyle(Paint.Style.FILL);
            c.drawCircle(w * 0.78f, h * 0.28f, h * 0.14f, p);
            p.setAlpha(180);
            c.drawRoundRect(new RectF(w * 0.2f, h * 0.48f, w * 0.82f, h * 0.54f), dp(4), dp(4), p);
            p.setAlpha(255);
            p.setColor(accentColor);
            c.drawRoundRect(new RectF(w * 0.12f, h * 0.68f, w * 0.48f, h * 0.86f), dp(6), dp(6), p);
            p.setColor(0xFFFFFFFF);
            c.drawRoundRect(new RectF(w * 0.54f, h * 0.68f, w * 0.88f, h * 0.86f), dp(6), dp(6), p);
        }
    }

    void themes() {
        LinearLayout b = begin("تغییر تم", true);
        final String[] names = {"سلطنتی لوکس","زمردی","اقیانوسی","شیشه‌ای","بنفش نئونی","تیتانیومی","مسی برنزی","سفید مینیمال","انرژی","آرام","سرمایه","تراز"};
        final int[][] colors = {
                {0xFF132340,0xFFC69C3A},{0xFF0B3B2D,0xFF17B978},{0xFF0D3B5C,0xFF1ECBE1},{0xFF4A6182,0xFFB2D4FF},
                {0xFF2D1454,0xFFA855F7},{0xFF262B30,0xFF9CA3AF},{0xFF4A2E1B,0xFFC47B46},{0xFFF0F4F8,0xFF3B82F6},
                {0xFF7C2D12,0xFFFB923C},{0xFF0F766E,0xFF2DD4BF},{0xFF4C1D95,0xFF8B5CF6},{0xFF1E1B4B,0xFF6366F1}
        };
        for (int i = 0; i < 12; i += 2) {
            LinearLayout row = row();
            for (int j = 0; j < 2; j++) {
                final int idx = i + j;
                LinearLayout card = col();
                card.setPadding(dp(8), dp(8), dp(8), dp(8));
                card.setBackground(rd(CARD_BG, 18, idx == currentTheme ? TEAL : LINE));
                card.setElevation(dp(2));
                ThemePreviewView pv = new ThemePreviewView(this, colors[idx][0], colors[idx][1]);
                card.addView(pv, new LinearLayout.LayoutParams(MATCH, dp(78)));
                LinearLayout nameRow = row();
                nameRow.setPadding(0, dp(8), 0, 0);
                if (idx == currentTheme) {
                    TextView chk = ctr(tv("✓", 14, 0xFFFFFFFF, true));
                    chk.setBackground(rd(GREEN, 10));
                    LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(dp(20), dp(20));
                    clp.setMargins(0, 0, dp(6), 0);
                    nameRow.addView(chk, clp);
                }
                nameRow.addView(tv(names[idx], 12, TEXT, true), new LinearLayout.LayoutParams(0, WRAP, 1f));
                card.addView(nameRow);
                click(card, new Runnable() {
                    public void run() {
                        pf.edit().putInt("theme", idx).putBoolean("skip_lock", true).apply();
                        recreate();
                    }
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, WRAP, 1f);
                lp.setMargins(dp(5), dp(5), dp(5), dp(5));
                row.addView(card, lp);
            }
            b.addView(row, mp(6));
        }
        end();
    }

    void resetAll() {
        if (!pf.getString("pin", "").isEmpty()) {
            LinearLayout b = col();
            final EditText[] h = new EditText[1];
            b.addView(labeled("برای ریست، رمز را وارد کنید", pinFieldWithEye(h)), mp(8));
            final Dialog d = sheet("تأیید هویت", b);
            b.addView(btn("تایید و ریست", RED, new Runnable() {
                public void run() {
                    if (!h[0].getText().toString().trim().equals(pf.getString("pin", ""))) { toast("رمز اشتباه است"); return; }
                    d.dismiss();
                    doResetNow();
                }
            }), mp(12));
            return;
        }
        doResetNow();
    }

    void doResetNow() {
        try { if (db != null && db.isOpen()) db.close(); } catch (Exception ignored) {}
        deleteDatabase("nora_db_v40");
        if (pf != null) pf.edit().clear().commit();
        isAuthenticated = false;
        toast("برنامه به حالت اولیه برگشت");
        Intent intent = new Intent(MainActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    public static class ChequeAlarmReceiver extends BroadcastReceiver {
        @Override public void onReceive(Context context, Intent intent) {
            Toast.makeText(context, "یادآوری چک", Toast.LENGTH_SHORT).show();
        }
    }

    void showInvoiceFancy(final String id) {
        showInvoiceTable(id);
    }

    void pickParty(final OnBankSelected cb) {
        LinearLayout b = col();
        final EditText search = field("جستجوی نام طرف حساب...", false, "");
        b.addView(search, mp(6));
        final LinearLayout listBox = col();
        b.addView(listBox, mp(6));
        final Runnable refresh = new Runnable() {
            public void run() {
                listBox.removeAllViews();
                String q = val(search).toLowerCase();
                ArrayList<String[]> all = rows("SELECT id,name,phone FROM party ORDER BY name");
                int cnt = 0;
                for (final String[] r : all) {
                    if (q.length() > 0 && !r[1].toLowerCase().contains(q)) continue;
                    cnt++;
                    LinearLayout c = row();
                    c.setPadding(dp(12), dp(10), dp(12), dp(10));
                    c.setBackground(rd(FIELD_BG, 12, LINE));
                    c.addView(tv(r[1], 13, TEXT, true), new LinearLayout.LayoutParams(0, WRAP, 1f));
                    if (r[2].length() > 0) c.addView(tv(fa(r[2]), 12, MUTED, false));
                    click(c, new Runnable() { public void run() { cb.onSelect(r[0]); } });
                    listBox.addView(c, mp(6));
                }
                if (cnt == 0) listBox.addView(empty("طرفی یافت نشد"));
            }
        };
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            public void onTextChanged(CharSequence s, int start, int before, int count) { }
            public void afterTextChanged(Editable editable) { refresh.run(); }
        });
        refresh.run();
        sheet("انتخاب طرف حساب", b);
    }

    void pickBankForFilter(final OnBankSelected cb) { chooseBankSheet(cb); }

    void openLogoPicker() {
        try {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            startActivityForResult(intent, LOGO_FILE_REQ);
        } catch (Exception e) { toast("خطا در انتخاب لوگو"); }
    }

    String nowTime() {
        return new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
    }

    int dueSalaryCount() {
        int c = 0;
        String t = today();
        for (String[] r : rows("SELECT due_date FROM staff WHERE due_date<>'' AND active=1")) {
            if (r[0].length() > 0 && dayNum(r[0]) <= dayNum(t)) c++;
        }
        return c;
    }

    int dueReminderCount() {
        int c = 0;
        String t = today();
        for (String[] r : rows("SELECT date FROM reminder")) {
            if (r[0].length() > 0 && dayNum(r[0]) <= dayNum(t)) c++;
        }
        return c;
    }

    int dueChequeCount() {
        int c = 0;
        String t = today();
        for (String[] r : rows("SELECT due_date FROM cheques WHERE status=0")) {
            if (r[0].length() > 0) {
                int days = dayNum(r[0]) - dayNum(t);
                if (days >= 0 && days <= 5) c++;
            }
        }
        return c;
    }

    int dueBadgeCount() {
        return dueSalaryCount() + dueReminderCount() + dueChequeCount();
    }

    // ==================== PART 1 : تقویم شمسی مشترک ====================

    static int jDiv(int a, int b) { return (int) Math.floor(a / (double) b); }
    static int jMod(int a, int b) { return a - jDiv(a, b) * b; }

    static int[] jalCal(int jy) {   // {gy, march, leap}
        int[] breaks = {-61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181, 1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178};
        int gy = jy + 621, leapJ = -14, jp = breaks[0], jump = 0;
        for (int i = 1; i < breaks.length; i++) {
            int jm = breaks[i];
            jump = jm - jp;
            if (jy < jm) break;
            leapJ = leapJ + jDiv(jump, 33) * 8 + jDiv(jMod(jump, 33), 4);
            jp = jm;
        }
        int n = jy - jp;
        leapJ = leapJ + jDiv(n, 33) * 8 + jDiv(jMod(n, 33) + 3, 4);
        if (jMod(jump, 33) == 4 && jump - n == 4) leapJ += 1;
        int leapG = jDiv(gy, 4) - jDiv((jDiv(gy, 100) + 1) * 3, 4) - 150;
        int march = 20 + leapJ - leapG;
        return new int[]{gy, march, 0};
    }

    static int g2d(int gy, int gm, int gd) {
        int d = jDiv((gy + jDiv(gm - 8, 6) + 100100) * 1461, 4)
                + jDiv(153 * jMod(gm + 9, 12) + 2, 5) + gd - 34840408;
        return d - jDiv(jDiv(gy + 100100 + jDiv(gm - 8, 6), 100) * 3, 4) + 752;
    }

    static int[] d2g(int jdn) {
        int j = 4 * jdn + 139361631;
        j = j + jDiv(jDiv(4 * jdn + 183187720, 146097) * 3, 4) * 4 - 3908;
        int i = jDiv(jMod(j, 1461), 4) * 5 + 308;
        int gd = jDiv(jMod(i, 153), 5) + 1;
        int gm = jMod(jDiv(i, 153), 12) + 1;
        int gy = jDiv(j, 1461) - 100100 + jDiv(8 - gm, 6);
        return new int[]{gy, gm, gd};
    }

    static int j2d(int jy, int jm, int jd) {
        int[] r = jalCal(jy);
        return g2d(r[0], 3, r[1]) + (jm - 1) * 31 - jDiv(jm, 7) * (jm - 7) + jd - 1;
    }

    static boolean jalLeap(int jy) { return j2d(jy + 1, 1, 1) - j2d(jy, 1, 1) == 366; }

    static int[] d2j(int jdn) {
        int gy = d2g(jdn)[0];
        int jy = gy - 621;
        if (jdn < j2d(jy, 1, 1)) jy -= 1;
        int doy = jdn - j2d(jy, 1, 1);
        if (doy < 186) return new int[]{jy, 1 + doy / 31, doy % 31 + 1};
        int k = doy - 186;
        return new int[]{jy, 7 + k / 30, k % 30 + 1};
    }

    static int jalLen(int jy, int jm) {
        if (jm <= 6) return 31;
        if (jm <= 11) return 30;
        return jalLeap(jy) ? 30 : 29;
    }

    static String[] jalMonths() {
        return new String[]{"فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
                "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"};
    }

    static String[] jalWeek() { return new String[]{"ش", "ی", "د", "س", "چ", "پ", "ج"}; }

    int[] todayJ() {
        Calendar c = Calendar.getInstance();
        return d2j(g2d(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH)));
    }

    String jalStr(int jy, int jm, int jd) {
        return String.format(Locale.US, "%04d/%02d/%02d", jy, jm, jd);
    }

    int[] parseJ(String d) {
        try {
            String[] p = normalize(d).trim().replace('-', '/').split("/");
            if (p.length < 3) return null;
            int y = Integer.parseInt(p[0].trim()), m = Integer.parseInt(p[1].trim()), dd = Integer.parseInt(p[2].trim());
            if (y < 1200 || y > 1600 || m < 1 || m > 12 || dd < 1 || dd > jalLen(y, m)) return null;
            return new int[]{y, m, dd};
        } catch (Exception e) { return null; }
    }

    // شروع هفته (۰ = شنبه) برای یک روز شمسی
    static int jalWeekStart(int jy, int jm, int jd) {
        int jdn = j2d(jy, jm, jd);
        return ((jdn % 7) - 4 + 7) % 7;
    }

    // دیالوگ تقویم شمسی مشترک برای همه‌ی فیلدهای تاریخ
    void showJalaliCalendar(final EditText target) {
        final int[] today = todayJ();
        int[] parsed = parseJ(val(target));
        final int[] cur = (parsed == null) ? today : parsed;

        final int[] y = {cur[0]};
        final int[] m = {cur[1]};
        final int[] sel = {cur[2]};
        final boolean[] picked = {false};

        final Dialog d = new Dialog(this);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);

        final LinearLayout root = col();
        root.setPadding(dp(14), dp(14), dp(14), dp(14));
        GradientDrawable bgd = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFF0E1A2E, 0xFF132340});
        bgd.setCornerRadius(dp(24));
        bgd.setStroke(dp(1), 0x33C69C3A);
        root.setBackground(bgd);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        final TextView title = tv("", 16, 0xFFFFFFFF, true);
        title.setGravity(Gravity.CENTER);
        final TextView prev = tv("‹", 26, 0xFFFFFFFF, true);
        prev.setPadding(dp(14), 0, dp(14), 0);
        final TextView next = tv("›", 26, 0xFFFFFFFF, true);
        next.setPadding(dp(14), 0, dp(14), 0);
        LinearLayout head = row();
        head.setGravity(Gravity.CENTER);
        head.addView(next);
        head.addView(title, new LinearLayout.LayoutParams(0, WRAP, 1f));
        head.addView(prev);
        root.addView(head);

        LinearLayout wd = row();
        for (String s : jalWeek()) {
            TextView t = tv(s, 12, 0x88FFFFFF, false);
            t.setGravity(Gravity.CENTER);
            wd.addView(t, new LinearLayout.LayoutParams(0, WRAP, 1f));
        }
        root.addView(wd, mp(8));

        final LinearLayout grid = col();
        root.addView(grid, mp(6));

        final Runnable[] paintRef = new Runnable[1];
        final Runnable paint = new Runnable() {
            public void run() {
                title.setText(jalMonths()[m[0] - 1] + " " + fa(String.valueOf(y[0])));
                grid.removeAllViews();
                int start = jalWeekStart(y[0], m[0], 1);
                int len = jalLen(y[0], m[0]);
                int cell = 0;
                LinearLayout rw = null;
                for (int i = 0; i < start + len; i++) {
                    if (cell % 7 == 0) { rw = row(); grid.addView(rw); }
                    final TextView t = tv("", 14, 0xFFFFFFFF, false);
                    t.setGravity(Gravity.CENTER);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(40), 1f);
                    lp.setMargins(dp(2), dp(2), dp(2), dp(2));
                    if (i < start) {
                        t.setText("");
                        rw.addView(t, lp);
                    } else {
                        final int day = i - start + 1;
                        t.setText(fa(String.valueOf(day)));
                        boolean isToday = y[0] == today[0] && m[0] == today[1] && day == today[2];
                        boolean isSel = y[0] == cur[0] && m[0] == cur[1] && day == cur[2] && picked[0];
                        if (isSel && isToday) t.setBackground(rd(0xFF2DD4BF, 14, 0xFFC69C3A));
                        else if (isSel) t.setBackground(rd(0xFF2DD4BF, 14, 0xFF2DD4BF));
                        else if (isToday) t.setBackground(rd(0x22FFFFFF, 14, 0xFF2DD4BF));
                        else t.setBackground(rd(0x00000000, 14, 0x00000000));
                        if (isSel) t.setTextColor(0xFF0B1B2B); else t.setTextColor(0xFFFFFFFF);
                        click(t, new Runnable() {
                            public void run() {
                                sel[0] = day;
                                cur[0] = y[0]; cur[1] = m[0]; cur[2] = day;
                                picked[0] = true;
                                paintRef[0].run();
                            }
                        });
                        rw.addView(t, lp);
                    }
                    cell++;
                }
            }
        };
        paintRef[0] = paint;
        paint.run();

        click(prev, new Runnable() { public void run() { m[0]--; if (m[0] < 1) { m[0] = 12; y[0]--; } paint.run(); } });
        click(next, new Runnable() { public void run() { m[0]++; if (m[0] > 12) { m[0] = 1; y[0]++; } paint.run(); } });

        LinearLayout foot = row();
        foot.setGravity(Gravity.CENTER);
        Button todayBtn = btn("امروز", 0x33FFFFFF, new Runnable() {
            public void run() {
                y[0] = today[0]; m[0] = today[1]; cur[0] = today[0]; cur[1] = today[1]; cur[2] = today[2];
                sel[0] = today[2]; picked[0] = true;
                paint.run();
            }
        });
        Button okBtn = btn("تأیید", 0xFFC69C3A, new Runnable() {
            public void run() {
                int jy = cur[0], jm = cur[1], jd = picked[0] ? cur[2] : sel[0];
                target.setText(fa(jalStr(jy, jm, jd)));
                d.dismiss();
            }
        });
        foot.addView(todayBtn, wt(1, 0, 0, 6, 0));
        foot.addView(okBtn, wt(1, 6, 0, 0, 0));
        root.addView(foot, mp(12));

        d.setContentView(root);
        Window w = d.getWindow();
        if (w != null) w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        d.show();
        root.setAlpha(0f);
        root.setScaleX(0.92f);
        root.setScaleY(0.92f);
        root.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(220).start();
    }

    // ==================== PART 2 : توست شیشه‌ای + آن‌دو + انیمیشن اعلان ====================

    View activeGlassToast = null;
    android.animation.ValueAnimator glassToastAnim = null;
    Handler glassToastHandler = null;

    int toastAccent(String s) {
        if (s == null) return 0xFFC69C3A;
        String t = s;
        if (t.contains("خطا") || t.contains("نامعتبر") || t.contains("وارد کنید") || t.contains("اجباری")
                || t.contains("نمی") || t.contains("بیشتر") || t.contains("کمتر") || t.contains("اشتباه")
                || t.contains("تکراری") || t.contains("قبول نکرد") || t.contains("کنید")) return 0xFFEF4444;
        if (t.contains("ثبت شد") || t.contains("ذخیره") || t.contains("موفق") || t.contains("بازیابی")
                || t.contains("حذف شد") || t.contains("انتقال ثبت") || t.contains("لغو شد")) return 0xFF10B981;
        return 0xFFC69C3A;
    }

    String toastIconFor(String s, int accent) {
        if (s != null && s.contains("حذف")) return "archive";
        if (accent == 0xFF10B981) return "smile";
        if (accent == 0xFFEF4444) return "sad";
        return "bell";
    }

    void toast(String s) { glassToast(s, null, 0, null, null); }

    void toastUndo(String s, Runnable undo) { glassToast(s, null, 0xFFC69C3A, "آن‌دو", undo); }

    // توست شیشه‌ای مدرن با آیکون اختصاصی، خط سبز رو به اتمام، سوایپ برای بستن و دکمه آن‌دو
    void glassToast(final String msg, String icon, final int accentArg, final String undoLabel, final Runnable undo) {
        try {
            ViewGroup root = findViewById(android.R.id.content);
            if (root == null) return;

            if (glassToastHandler != null) glassToastHandler.removeCallbacksAndMessages(null);
            if (glassToastAnim != null) { try { glassToastAnim.cancel(); } catch (Exception ignored) { } glassToastAnim = null; }
            if (activeGlassToast != null) { try { root.removeView(activeGlassToast); } catch (Exception ignored) { } activeGlassToast = null; }

            final int accent = accentArg == 0 ? toastAccent(msg) : accentArg;
            final String ic = icon == null ? toastIconFor(msg, accent) : icon;
            boolean dark = isDarkMode;
            int cardCol = dark ? 0xF217253C : 0xF2FFFFFF;
            int txtCol = dark ? 0xFFF1F5F9 : 0xFF0F172A;

            final FrameLayout wrap = new FrameLayout(this);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(cardCol);
            bg.setCornerRadius(dp(20));
            bg.setStroke(dp(1), (accent & 0x00FFFFFF) | 0x66000000);
            wrap.setBackground(bg);
            wrap.setElevation(dp(10));
            wrap.setClickable(true);
            wrap.setAlpha(0f);
            wrap.setTranslationY(dp(28));

            LinearLayout line = row();
            line.setPadding(dp(12), dp(10), dp(10), dp(10));

            FrameLayout icWrap = new FrameLayout(this);
            GradientDrawable icBg = new GradientDrawable();
            icBg.setShape(GradientDrawable.OVAL);
            icBg.setColor(accent);
            icWrap.setBackground(icBg);
            IconView icView = new IconView(this, ic, 0xFFFFFFFF);
            FrameLayout.LayoutParams iclp = new FrameLayout.LayoutParams(dp(16), dp(16));
            iclp.gravity = Gravity.CENTER;
            icWrap.addView(icView, iclp);

            final TextView m = tv(msg == null ? "" : msg, 13, txtCol, false);
            m.setMaxLines(3);
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, WRAP, 1f);
            mlp.setMargins(dp(10), 0, dp(6), 0);

            line.addView(icWrap, new LinearLayout.LayoutParams(dp(30), dp(30)));
            line.addView(m, mlp);

            if (undoLabel != null && undo != null) {
                TextView un = tv(undoLabel, 13, accent, true);
                un.setPadding(dp(10), dp(6), dp(10), dp(6));
                GradientDrawable ug = new GradientDrawable();
                ug.setColor((accent & 0x00FFFFFF) | 0x22000000);
                ug.setCornerRadius(dp(12));
                un.setBackground(ug);
                click(un, new Runnable() {
                    public void run() {
                        dismissGlassToast();
                        try { undo.run(); } catch (Exception e) { }
                    }
                });
                line.addView(un, new LinearLayout.LayoutParams(WRAP, WRAP));
            }

            FrameLayout.LayoutParams lineLp = new FrameLayout.LayoutParams(MATCH, WRAP);
            lineLp.bottomMargin = dp(5);
            wrap.addView(line, lineLp);

            final View bar = new View(this);
            GradientDrawable barBg = new GradientDrawable();
            barBg.setColor(accent);
            barBg.setCornerRadius(dp(2));
            bar.setBackground(barBg);
            FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(MATCH, dp(3));
            blp.gravity = Gravity.BOTTOM;
            blp.setMargins(dp(18), 0, dp(18), dp(4));
            wrap.addView(bar, blp);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(MATCH, WRAP);
            lp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            lp.setMargins(dp(14), 0, dp(14), dp(92));
            root.addView(wrap, lp);
            activeGlassToast = wrap;

            final long ttl = undo != null ? 4500L : 2400L;

            wrap.post(new Runnable() {
                public void run() {
                    final int full = bar.getWidth();
                    if (full > 0) {
                        glassToastAnim = android.animation.ValueAnimator.ofFloat(0f, 1f);
                        glassToastAnim.setDuration(ttl);
                        glassToastAnim.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
                            public void onAnimationUpdate(android.animation.ValueAnimator a) {
                                float f = (Float) a.getAnimatedValue();
                                ViewGroup.LayoutParams p = bar.getLayoutParams();
                                p.width = (int) (full * (1f - f));
                                bar.setLayoutParams(p);
                            }
                        });
                        glassToastAnim.start();
                    }
                }
            });

            glassToastHandler = new Handler(android.os.Looper.getMainLooper());
            glassToastHandler.postDelayed(new Runnable() {
                public void run() { dismissGlassToast(); }
            }, ttl + 60);

            final float[] downX = {0f};
            final boolean[] dragging = {false};
            wrap.setOnTouchListener(new View.OnTouchListener() {
                public boolean onTouch(View v, MotionEvent ev) {
                    if (ev.getAction() == MotionEvent.ACTION_DOWN) { downX[0] = ev.getRawX(); dragging[0] = false; return false; }
                    if (ev.getAction() == MotionEvent.ACTION_MOVE) {
                        float dx = ev.getRawX() - downX[0];
                        if (Math.abs(dx) > dp(8)) { dragging[0] = true; wrap.setTranslationX(dx); wrap.setAlpha(Math.max(0f, 1f - Math.abs(dx) / (dp(160)))); }
                        return dragging[0];
                    }
                    if (ev.getAction() == MotionEvent.ACTION_UP || ev.getAction() == MotionEvent.ACTION_CANCEL) {
                        if (dragging[0]) {
                            if (Math.abs(wrap.getTranslationX()) > dp(70)) dismissGlassToast();
                            else { wrap.animate().translationX(0f).alpha(1f).setDuration(140).start(); }
                            return true;
                        }
                    }
                    return false;
                }
            });

            wrap.animate().alpha(1f).translationY(0f).setDuration(240).start();
        } catch (Exception e) {
            try { Toast.makeText(this, msg == null ? "" : msg, Toast.LENGTH_SHORT).show(); } catch (Exception ignored) { }
        }
    }

    void dismissGlassToast() {
        final View v = activeGlassToast;
        activeGlassToast = null;
        if (glassToastAnim != null) { try { glassToastAnim.cancel(); } catch (Exception ignored) { } glassToastAnim = null; }
        if (v == null) return;
        try {
            v.animate().alpha(0f).translationY(dp(22)).setDuration(170).withEndAction(new Runnable() {
                public void run() {
                    try {
                        ViewGroup root = findViewById(android.R.id.content);
                        if (root != null) root.removeView(v);
                    } catch (Exception ignored) { }
                }
            }).start();
        } catch (Exception e) {
            try { ViewGroup root = findViewById(android.R.id.content); if (root != null) root.removeView(v); } catch (Exception ignored) { }
        }
    }

    // انیمیشن تکان خوردن زنگوله / آیکون اعلان هنگام رسیدن اعلان
    void wiggle(final View v) { swingIcon(v, 0); }

    void swingIcon(final View v, final int step) {
        if (v == null) return;
        final float[] seq = {14f, -12f, 9f, -7f, 5f, -3f, 0f};
        if (step >= seq.length) { v.setRotation(0f); return; }
        v.animate().rotation(seq[step]).setDuration(60).withEndAction(new Runnable() {
            public void run() { swingIcon(v, step + 1); }
        }).start();
    }

    // انیمیشن بزرگ و کوچک شدن آیکون (برای نشانگر تعداد اعلان)
    void pulsePop(final View v) {
        if (v == null) return;
        v.setScaleX(1f); v.setScaleY(1f);
        v.animate().scaleX(1.28f).scaleY(1.28f).setDuration(140).withEndAction(new Runnable() {
            public void run() {
                v.animate().scaleX(1f).scaleY(1f).setDuration(180).start();
            }
        }).start();
    }

    // ==================== PART 3 : جست‌وجوی سراسری ====================

    View globalSearchOverlay = null;
    EditText globalSearchInput = null;

    // آیکون ذره‌بین هدر (در بخش ۴ کنار زنگوله قرار می‌گیرد)
    View makeHeaderSearchIcon() {
        FrameLayout w = new FrameLayout(this);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(0x26FFFFFF);
        w.setBackground(g);
        IconView ic = new IconView(this, "search", 0xFFFFFFFF);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(19), dp(19));
        lp.gravity = Gravity.CENTER;
        w.addView(ic, lp);
        click(w, new Runnable() { public void run() { openGlobalSearch(); } });
        return w;
    }

    void hideKeyboard() {
        try {
            android.view.inputmethod.InputMethodManager im = (android.view.inputmethod.InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (im != null && getCurrentFocus() != null) im.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        } catch (Exception ignored) { }
    }

    void showKeyboard(View v) {
        try {
            android.view.inputmethod.InputMethodManager im = (android.view.inputmethod.InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (im != null) im.showSoftInput(v, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
        } catch (Exception ignored) { }
    }

    // خط عمودی نتایج جست‌وجو
    LinearLayout searchRow(String icon, int color, String title, String sub, final Runnable onClick) {
        LinearLayout c = row();
        c.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable g = new GradientDrawable();
        g.setColor(isDarkMode ? 0xFF14223A : 0xFFFFFFFF);
        g.setCornerRadius(dp(14));
        g.setStroke(dp(1), isDarkMode ? 0x22FFFFFF : LINE);
        c.setBackground(g);

        FrameLayout iw = new FrameLayout(this);
        GradientDrawable ig = new GradientDrawable();
        ig.setShape(GradientDrawable.OVAL);
        ig.setColor((color & 0x00FFFFFF) | 0x33000000);
        iw.setBackground(ig);
        IconView ic = new IconView(this, icon, color);
        FrameLayout.LayoutParams ilp = new FrameLayout.LayoutParams(dp(17), dp(17));
        ilp.gravity = Gravity.CENTER;
        iw.addView(ic, ilp);

        LinearLayout txt = col();
        txt.addView(tv(title, 13, isDarkMode ? 0xFFF1F5F9 : TEXT, true));
        if (sub != null && sub.length() > 0) txt.addView(tv(sub, 11, isDarkMode ? 0xFF9FB3C8 : MUTED, false), mp(2));

        c.addView(iw, new LinearLayout.LayoutParams(dp(34), dp(34)));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, WRAP, 1f);
        tlp.setMargins(dp(10), 0, 0, 0);
        c.addView(txt, tlp);

        click(c, onClick);
        return c;
    }

    View searchSectionTitle(String title, int count) {
        LinearLayout r = row();
        r.setPadding(dp(4), dp(10), dp(4), dp(4));
        r.addView(tv(title, 13, 0xFFC69C3A, true), new LinearLayout.LayoutParams(0, WRAP, 1f));
        TextView cnt = tv(fa(String.valueOf(count)), 11, isDarkMode ? 0xFF9FB3C8 : MUTED, false);
        cnt.setPadding(dp(8), dp(2), dp(8), dp(2));
        cnt.setBackground(rd(isDarkMode ? 0x22FFFFFF : 0x14000000, 10));
        r.addView(cnt);
        return r;
    }

    void openGlobalSearch() {
        try {
            final ViewGroup root = findViewById(android.R.id.content);
            if (root == null || globalSearchOverlay != null) return;

            final FrameLayout overlay = new FrameLayout(this);
            overlay.setBackgroundColor(0x00000000);

            final View scrim = new View(this);
            scrim.setBackgroundColor(0xF20A1422);
            scrim.setAlpha(0f);
            click(scrim, new Runnable() { public void run() { closeGlobalSearch(); } });
            overlay.addView(scrim, new FrameLayout.LayoutParams(MATCH, MATCH));

            final LinearLayout panel = col();
            panel.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            panel.setPadding(dp(14), dp(16), dp(14), dp(6));

            // ===== نوار بالای جست‌وجو =====
            LinearLayout top = row();

            FrameLayout backWrap = new FrameLayout(this);
            GradientDrawable bgw = new GradientDrawable();
            bgw.setShape(GradientDrawable.OVAL);
            bgw.setColor(0x1FFFFFFF);
            backWrap.setBackground(bgw);
            IconView backIc = new IconView(this, "down", 0xFFFFFFFF);
            backIc.setRotation(90f);
            FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(dp(18), dp(18));
            blp.gravity = Gravity.CENTER;
            backWrap.addView(backIc, blp);
            click(backWrap, new Runnable() { public void run() { closeGlobalSearch(); } });

            final LinearLayout bar = row();
            bar.setPadding(dp(8), dp(4), dp(8), dp(4));
            GradientDrawable barg = new GradientDrawable();
            barg.setColor(0xFF132340);
            barg.setCornerRadius(dp(26));
            barg.setStroke(dp(1), 0x66C69C3A);
            bar.setBackground(barg);

            FrameLayout sic = new FrameLayout(this);
            IconView si = new IconView(this, "search", 0xFFC69C3A);
            FrameLayout.LayoutParams silp = new FrameLayout.LayoutParams(dp(18), dp(18));
            silp.gravity = Gravity.CENTER;
            sic.addView(si, silp);
            bar.addView(sic, new LinearLayout.LayoutParams(dp(30), dp(30)));

            final EditText input = new EditText(this);
            input.setHint("نام مشتری، شماره فاکتور، شماره چک...");
            input.setHintTextColor(0x88FFFFFF);
            input.setTextColor(0xFFFFFFFF);
            input.setTextSize(14);
            input.setSingleLine(true);
            input.setBackgroundColor(0x00000000);
            input.setPadding(dp(6), dp(8), dp(6), dp(8));
            input.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            input.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
            bar.addView(input, new LinearLayout.LayoutParams(0, WRAP, 1f));

            final TextView clearBtn = tv("✕", 15, 0xB3FFFFFF, true);
            clearBtn.setPadding(dp(10), dp(6), dp(10), dp(6));
            clearBtn.setVisibility(View.GONE);
            bar.addView(clearBtn);

            LinearLayout.LayoutParams barlp = new LinearLayout.LayoutParams(0, WRAP, 1f);
            barlp.setMargins(dp(8), 0, 0, 0);
            top.addView(bar, barlp);
            top.addView(backWrap, new LinearLayout.LayoutParams(dp(38), dp(38)));

            panel.addView(top);

            final LinearLayout resultBox = col();
            resultBox.setPadding(0, dp(8), 0, dp(20));
            ScrollView sc = new ScrollView(this);
            sc.setFillViewport(true);
            sc.addView(resultBox);
            panel.addView(sc, new LinearLayout.LayoutParams(MATCH, 0, 1f));

            overlay.addView(panel, new FrameLayout.LayoutParams(MATCH, MATCH));
            root.addView(overlay, new ViewGroup.LayoutParams(MATCH, MATCH));
            globalSearchOverlay = overlay;
            globalSearchInput = input;

            final Runnable refresh = new Runnable() {
                public void run() {
                    String q = val(input);
                    clearBtn.setVisibility(q.length() > 0 ? View.VISIBLE : View.GONE);
                    runGlobalSearch(q, resultBox);
                }
            };
            input.addTextChangedListener(new TextWatcher() {
                public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
                public void onTextChanged(CharSequence s, int start, int before, int count) { }
                public void afterTextChanged(Editable editable) { refresh.run(); }
            });
            click(clearBtn, new Runnable() {
                public void run() { input.setText(""); refresh.run(); input.requestFocus(); }
            });
            refresh.run();

            scrim.animate().alpha(1f).setDuration(200).start();
            panel.setAlpha(0f);
            panel.setTranslationY(-dp(18));
            bar.setScaleX(0.82f);
            bar.setAlpha(0.4f);
            panel.animate().alpha(1f).translationY(0f).setDuration(220).start();
            bar.animate().scaleX(1f).alpha(1f).setDuration(260).start();

            input.requestFocus();
            input.postDelayed(new Runnable() { public void run() { showKeyboard(input); } }, 180);
        } catch (Exception e) { toast("خطا در باز کردن جست‌وجو"); }
    }

    void closeGlobalSearch() {
        final View ov = globalSearchOverlay;
        globalSearchOverlay = null;
        globalSearchInput = null;
        hideKeyboard();
        if (ov == null) return;
        try {
            ov.animate().alpha(0f).setDuration(160).withEndAction(new Runnable() {
                public void run() {
                    try { ViewGroup root = findViewById(android.R.id.content); if (root != null) root.removeView(ov); } catch (Exception ignored) { }
                }
            }).start();
        } catch (Exception e) {
            try { ViewGroup root = findViewById(android.R.id.content); if (root != null) root.removeView(ov); } catch (Exception ignored) { }
        }
    }

    void searchGo(final Runnable action) {
        closeGlobalSearch();
        try { action.run(); } catch (Exception e) { toast("خطا در باز کردن مورد"); }
    }

    LinearLayout buildSearchResults;

    void runGlobalSearch(String query, final LinearLayout box) {
        try {
            box.removeAllViews();
            final String q = normalize(query).trim();
            if (q.length() == 0) {
                box.addView(empty("نام مشتری، شماره فاکتور، شماره چک یا هر عبارت دیگر را بنویسید"));
                return;
            }
            final String lq = "%" + q + "%";
            int total = 0;

            // ===== فاکتورها =====
            ArrayList<String[]> invs = rows("SELECT i.id,i.type,i.num,i.date,IFNULL(p.name,''),i.total FROM inv i LEFT JOIN party p ON p.id=i.party WHERE CAST(i.num AS TEXT) LIKE ? OR IFNULL(p.name,'') LIKE ? OR IFNULL(i.note,'') LIKE ? OR IFNULL(i.pay_method,'') LIKE ? ORDER BY i.id DESC LIMIT 25", lq, lq, lq, lq);
            if (invs.size() > 0) {
                box.addView(searchSectionTitle("فاکتورها", invs.size()));
                total += invs.size();
                for (final String[] r : invs) {
                    String sub = "شماره " + fa(r[2]) + " • " + fa(r[3]) + " • " + money(parseD(r[5])) + " ریال";
                    box.addView(searchRow("receipt", 0xFF3B82F6, typeName(r[1]) + (r[4].length() > 0 ? " — " + r[4] : ""), sub,
                            new Runnable() { public void run() { searchGo(new Runnable() { public void run() { invDetail(r[0]); } }); } }), mp(6));
                }
            }

            // ===== چک‌ها =====
            ArrayList<String[]> chqs = rows("SELECT id,IFNULL(chq_no,''),IFNULL(bank,''),amount,IFNULL(due_date,''),IFNULL(status,'0'),IFNULL(sayad,''),IFNULL(serial,'') FROM cheques WHERE IFNULL(chq_no,'') LIKE ? OR IFNULL(bank,'') LIKE ? OR IFNULL(sayad,'') LIKE ? OR IFNULL(serial,'') LIKE ? OR IFNULL(branch,'') LIKE ? ORDER BY id DESC LIMIT 25", lq, lq, lq, lq, lq);
            if (chqs.size() > 0) {
                box.addView(searchSectionTitle("چک‌ها", chqs.size()));
                total += chqs.size();
                for (final String[] r : chqs) {
                    String sub = money(parseD(r[3])) + " ریال • سررسید " + (r[4].length() > 0 ? fa(r[4]) : "—") + " • " + statusName(r[5]);
                    box.addView(searchRow("cheque", 0xFFC69C3A, "چک " + fa(r[1]) + (r[2].length() > 0 ? " — " + r[2] : ""), sub,
                            new Runnable() { public void run() { searchGo(new Runnable() { public void run() { show("chq"); } }); } }), mp(6));
                }
            }

            // ===== دریافت و پرداخت =====
            ArrayList<String[]> pays = rows("SELECT p.id,p.type,p.date,p.amount,IFNULL(pt.name,''),IFNULL(p.note,'') FROM pay p LEFT JOIN party pt ON pt.id=p.party WHERE IFNULL(pt.name,'') LIKE ? OR IFNULL(p.note,'') LIKE ? OR IFNULL(p.chq,'') LIKE ? ORDER BY p.id DESC LIMIT 25", lq, lq, lq);
            if (pays.size() > 0) {
                box.addView(searchSectionTitle("دریافت و پرداخت", pays.size()));
                total += pays.size();
                for (final String[] r : pays) {
                    boolean rec = r[1].equals("receive");
                    String sub = money(parseD(r[3])) + " ریال • " + fa(r[2]) + (r[5].length() > 0 ? " • " + r[5] : "");
                    box.addView(searchRow(rec ? "down" : "up", rec ? 0xFF10B981 : 0xFFEF4444,
                            (rec ? "دریافت" : "پرداخت") + (r[4].length() > 0 ? " — " + r[4] : ""), sub,
                            new Runnable() { public void run() {
                                searchGo(new Runnable() { public void run() { payTab = rec ? "receive" : "pay"; show("pay"); } });
                            } }), mp(6));
                }
            }

            // ===== مشتریان و همکاران =====
            ArrayList<String[]> parties = rows("SELECT id,name,IFNULL(phone,''),IFNULL(title,'') FROM party WHERE name LIKE ? OR IFNULL(phone,'') LIKE ? OR IFNULL(email,'') LIKE ? OR IFNULL(addr,'') LIKE ? ORDER BY name LIMIT 25", lq, lq, lq, lq);
            if (parties.size() > 0) {
                box.addView(searchSectionTitle("مشتریان و همکاران", parties.size()));
                total += parties.size();
                for (final String[] r : parties) {
                    String sub = (r[2].length() > 0 ? fa(r[2]) : "بدون شماره") + (r[3].length() > 0 ? " • " + r[3] : "");
                    box.addView(searchRow("users", 0xFF8B5CF6, r[1], sub,
                            new Runnable() { public void run() { searchGo(new Runnable() { public void run() { partyDetail(r[0]); } }); } }), mp(6));
                }
            }

            // ===== کالاها و خدمات =====
            ArrayList<String[]> prods = rows("SELECT id,name,IFNULL(code,''),kind FROM product WHERE name LIKE ? OR IFNULL(code,'') LIKE ? ORDER BY name LIMIT 25", lq, lq);
            if (prods.size() > 0) {
                box.addView(searchSectionTitle("کالاها و خدمات", prods.size()));
                total += prods.size();
                for (final String[] r : prods) {
                    String sub = (r[2].length() > 0 ? "کد " + fa(r[2]) : "بدون کد") + " • " + (r[3].equals("1") ? "خدمات" : "کالا");
                    box.addView(searchRow("box", 0xFF14B8A6, r[1], sub,
                            new Runnable() { public void run() { searchGo(new Runnable() { public void run() { productDetail(r[0]); } }); } }), mp(6));
                }
            }

            // ===== بانک‌ها و حساب‌ها =====
            ArrayList<String[]> banks = rows("SELECT id,name,IFNULL(owner,''),IFNULL(card,'') FROM bank WHERE name LIKE ? OR IFNULL(owner,'') LIKE ? OR IFNULL(card,'') LIKE ? OR IFNULL(no,'') LIKE ? OR IFNULL(sheba,'') LIKE ? OR IFNULL(branch,'') LIKE ? ORDER BY id LIMIT 25", lq, lq, lq, lq, lq, lq);
            if (banks.size() > 0) {
                box.addView(searchSectionTitle("بانک‌ها و حساب‌ها", banks.size()));
                total += banks.size();
                for (final String[] r : banks) {
                    String sub = (r[2].length() > 0 ? r[2] : "بدون نام صاحب حساب") + (r[3].length() > 0 ? " • " + fa(r[3]) : "");
                    box.addView(searchRow("bank", 0xFF0EA5E9, r[1], sub,
                            new Runnable() { public void run() { searchGo(new Runnable() { public void run() { bankDetail(r[0]); } }); } }), mp(6));
                }
            }

            // ===== پرسنل =====
            ArrayList<String[]> staffs = rows("SELECT id,fname,lname,IFNULL(phone,'') FROM staff WHERE fname LIKE ? OR lname LIKE ? OR IFNULL(phone,'') LIKE ? OR IFNULL(nid,'') LIKE ? ORDER BY id LIMIT 25", lq, lq, lq, lq);
            if (staffs.size() > 0) {
                box.addView(searchSectionTitle("پرسنل", staffs.size()));
                total += staffs.size();
                for (final String[] r : staffs) {
                    String nm = (r[1] + " " + r[2]).trim();
                    box.addView(searchRow("contact", 0xFFF59E0B, nm, r[3].length() > 0 ? fa(r[3]) : "بدون شماره",
                            new Runnable() { public void run() { searchGo(new Runnable() { public void run() { staffDetail(r[0]); } }); } }), mp(6));
                }
            }

            // ===== اسناد حسابداری =====
            ArrayList<String[]> docs = rows("SELECT id,IFNULL(descr,''),IFNULL(category,''),debit,credit FROM doc WHERE IFNULL(descr,'') LIKE ? OR IFNULL(category,'') LIKE ? OR IFNULL(kind,'') LIKE ? ORDER BY id DESC LIMIT 25", lq, lq, lq);
            if (docs.size() > 0) {
                box.addView(searchSectionTitle("اسناد حسابداری", docs.size()));
                total += docs.size();
                for (final String[] r : docs) {
                    String ttl = r[1].length() > 0 ? r[1] : (r[2].length() > 0 ? r[2] : "سند");
                    String sub = "بدهکار " + money(parseD(r[3])) + " • بستانکار " + money(parseD(r[4]));
                    box.addView(searchRow("doc", 0xFF6366F1, ttl, sub,
                            new Runnable() { public void run() { searchGo(new Runnable() { public void run() { docDetail(r[0]); } }); } }), mp(6));
                }
            }

            if (total == 0) {
                box.addView(empty("چیزی پیدا نشد"));
            } else {
                TextView sum = tv("مجموع " + fa(String.valueOf(total)) + " نتیجه", 12, isDarkMode ? 0xFF9FB3C8 : MUTED, false);
                sum.setGravity(Gravity.CENTER);
                sum.setPadding(0, dp(10), 0, dp(4));
                box.addView(sum);
            }
        } catch (Exception e) {
            box.removeAllViews();
            box.addView(empty("خطا در جست‌وجو"));
        }
    }

    // ==================== PART 4 : خانه شیشه‌ای، کیف کارت، انیمیشن اعداد ====================

    // پس‌زمینه شیشه‌ای (Glass 1)
    GradientDrawable glassBg(int radius, boolean stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(isDarkMode ? 0xE61A2436 : 0xE6FFFFFF);
        g.setCornerRadius(dp(radius));
        if (stroke) g.setStroke(dp(1), isDarkMode ? 0x33FFFFFF : LINE);
        return g;
    }

    // نوار پایین شیشه‌ای
    GradientDrawable glassNavBg() {
        int a = (NAVY & 0x00FFFFFF) | 0xE6000000;
        int b = (NAVY & 0x00FFFFFF) | 0xF2000000;
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{a, b});
        g.setCornerRadius(dp(28));
        g.setStroke(dp(1), 0x44FFFFFF);
        return g;
    }

    // انیمیشن غلتان شدن عدد (odometer)
    void countUp(final TextView target, final double value, final String suffix) {
        if (target == null) return;
        try {
            android.animation.ValueAnimator va = android.animation.ValueAnimator.ofFloat(0f, (float) value);
            va.setDuration(620);
            va.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
                public void onAnimationUpdate(android.animation.ValueAnimator a) {
                    Object v = a.getAnimatedValue();
                    float f = v == null ? 0f : (Float) v;
                    target.setText(money(f) + (suffix == null ? "" : suffix));
                }
            });
            va.start();
        } catch (Exception e) {
            target.setText(money(value) + (suffix == null ? "" : suffix));
        }
    }

    // انیمیشن خورشید / ماه و تغییر حالت شب و روز
    void toggleDayNightAnim(final View icon) {
        try {
            icon.animate().rotationBy(180f).alpha(0f).scaleX(0.55f).scaleY(0.55f).setDuration(260)
                    .withEndAction(new Runnable() {
                        public void run() {
                            pf.edit().putBoolean("dark_mode", !isDarkMode).putBoolean("skip_lock", true).apply();
                            recreate();
                        }
                    }).start();
        } catch (Exception e) {
            pf.edit().putBoolean("dark_mode", !isDarkMode).putBoolean("skip_lock", true).apply();
            recreate();
        }
    }

    // برچسب بیضی نام شرکت کنار عنوان برنامه
    View companyBadge(String name) {
        TextView cb = tv(name, 10, 0xFFFFFFFF, true);
        cb.setPadding(dp(10), dp(3), dp(10), dp(3));
        GradientDrawable cbg = new GradientDrawable();
        cbg.setColor(0x26FFFFFF);
        cbg.setCornerRadius(dp(12));
        cbg.setStroke(dp(1), TEAL2);
        cb.setBackground(cbg);
        return cb;
    }

    // دکمه گرد هدر (زنگوله / آیکون)
    FrameLayout headerRound(String iconName) {
        FrameLayout w = new FrameLayout(this);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(0x26FFFFFF);
        w.setBackground(g);
        IconView ic = new IconView(this, iconName, 0xFFFFFFFF);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(20), dp(20));
        lp.gravity = Gravity.CENTER;
        w.addView(ic, lp);
        return w;
    }

    void home() {
        ScrollView sv = new ScrollView(this);
        LinearLayout c = col();
        c.setBackgroundColor(BG);
        c.setPadding(0, 0, 0, dp(96));
        sv.addView(c);

        // ===== هدر بالا =====
        FrameLayout hd = new FrameLayout(this);
        GradientDrawable hg = new GradientDrawable(GradientDrawable.Orientation.TR_BL, new int[]{lighten(NAVY, 0.16f), NAVY2, NAVY});
        float hrr = dp(28);
        hg.setCornerRadii(new float[]{0, 0, 0, 0, hrr, hrr, hrr, hrr});
        hd.setBackground(hg);
        hd.setPadding(dp(18), dp(16), dp(18), dp(22));

        LinearLayout hrow = row();
        LinearLayout hright = col();
        LinearLayout titleRow = row();
        titleRow.addView(tv("حسابداری نورا", 20, 0xFFFFFFFF, true));
        String compName = pf.getString("company", "");
        if (compName != null && compName.trim().length() > 0) {
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(WRAP, WRAP);
            clp.setMargins(dp(8), 0, 0, 0);
            titleRow.addView(companyBadge(compName.trim()), clp);
        }
        hright.addView(titleRow);
        hright.addView(tv("امروز: " + fa(today()), 11, 0xB3FFFFFF, false), mp(3));
        hrow.addView(hright, new LinearLayout.LayoutParams(0, WRAP, 1f));

        // زنگوله اعلان‌ها با انیمیشن تکان خوردن
        final int badgeCount = dueBadgeCount();
        final FrameLayout bellWrap = headerRound("bell");
        if (badgeCount > 0) {
            TextView badge = ctr(tv(fa(String.valueOf(badgeCount)), 9, 0xFFFFFFFF, true));
            badge.setBackground(rd(0xFFEF4444, 9));
            FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(dp(17), dp(17));
            bp.gravity = Gravity.TOP | Gravity.END;
            bellWrap.addView(badge, bp);
        }
        click(bellWrap, new Runnable() {
            public void run() {
                wiggle(bellWrap);
                if (dueBadgeCount() > 0) toast("موارد سررسید شده: " + fa(String.valueOf(dueBadgeCount())));
                show("reminders");
            }
        });
        hrow.addView(bellWrap, new LinearLayout.LayoutParams(dp(38), dp(38)));

        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(dp(38), dp(38));
        slp.setMargins(dp(10), 0, 0, 0);
        hrow.addView(makeHeaderSearchIcon(), slp);

        final FrameLayout themeWrap = headerRound(isDarkMode ? "sun" : "moon");
        final View themeIcon = themeWrap.getChildAt(0);
        click(themeWrap, new Runnable() {
            public void run() { toggleDayNightAnim(themeIcon); }
        });
        LinearLayout.LayoutParams twlp = new LinearLayout.LayoutParams(dp(38), dp(38));
        twlp.setMargins(dp(10), 0, 0, 0);
        hrow.addView(themeWrap, twlp);

        hd.addView(hrow, new FrameLayout.LayoutParams(MATCH, WRAP));
        c.addView(hd);

        if (badgeCount > 0) {
            bellWrap.postDelayed(new Runnable() { public void run() { swingIcon(bellWrap, 0); } }, 450);
        }

        // ===== کیف کارت بانکی =====
        final ArrayList<String[]> banks = rows("SELECT id,name,no,owner,color,card,sheba FROM bank ORDER BY id");
        banks.add(0, new String[]{"0", "صندوق", "0", "مدیر سیستم", "#2563EB", "0", ""});

        final int[] cur = {0};
        final boolean[] balanceHidden = {true};
        final Runnable[] drawCardRef = new Runnable[1];

        final LinearLayout dotsRow = row();
        dotsRow.setGravity(Gravity.CENTER);
        dotsRow.setPadding(0, dp(12), 0, 0);

        LinearLayout holderWrap = row();
        holderWrap.setPadding(dp(14), dp(14), dp(14), 0);

        final LinearLayout cardHolder = col();
        holderWrap.addView(cardHolder, wt(1, 0, 0, 0, 0));

        final LinearLayout txBox = col();

        drawCardRef[0] = new Runnable() {
            public void run() {
                final MainActivity act = MainActivity.this;
                cardHolder.removeAllViews();
                dotsRow.removeAllViews();
                txBox.removeAllViews();

                final String[] b = banks.get(cur[0]);
                boolean isCash = b[0].equals("0");
                String hex = isCash ? "#2563EB" : (b[4] == null || b[4].length() == 0 ? "#2563EB" : b[4]);
                int c1;
                try { c1 = Color.parseColor(hex); } catch (Exception e) { c1 = 0xFF2563EB; }
                int c2 = lighten(c1, 0.38f);
                int halo = isCash ? 0xFF16A34A : bankHaloColor(b[1]);

                final FrameLayout card = new FrameLayout(act);
                GradientDrawable cb = new GradientDrawable(GradientDrawable.Orientation.BL_TR, new int[]{c2, c1});
                cb.setCornerRadius(dp(24));
                card.setBackground(cb);
                card.setClipToOutline(true);
                card.setElevation(dp(8));

                int bgRes = isCash ? 0 : getBankCardBgRes(b[1]);
                if (bgRes != 0) {
                    ImageView bgIv = new ImageView(act);
                    bgIv.setImageResource(bgRes);
                    bgIv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    card.addView(bgIv, new FrameLayout.LayoutParams(MATCH, MATCH));
                } else {
                    CardArtView art = new CardArtView(act, b[1], c1, c2);
                    card.addView(art, new FrameLayout.LayoutParams(MATCH, MATCH));
                }

                LinearLayout cc = new LinearLayout(act);
                cc.setOrientation(LinearLayout.VERTICAL);
                cc.setPadding(dp(16), dp(14), dp(16), dp(14));

                // ردیف ۱: لوگوی ثابت بانک + نام بانک
                LinearLayout r1 = new LinearLayout(act);
                r1.setOrientation(LinearLayout.HORIZONTAL);
                r1.setGravity(Gravity.CENTER_VERTICAL);
                FrameLayout logoWrap = new FrameLayout(act);
                GradientDrawable lgb = new GradientDrawable();
                lgb.setShape(GradientDrawable.OVAL);
                lgb.setColor(0xF5FFFFFF);
                logoWrap.setBackground(lgb);
                int logoRes = getBankLogoRes(b[1]);
                if (logoRes != 0) {
                    ImageView iv = new ImageView(act);
                    iv.setImageResource(logoRes);
                    iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                    iv.setPadding(dp(4), dp(4), dp(4), dp(4));
                    FrameLayout.LayoutParams llp = new FrameLayout.LayoutParams(dp(38), dp(38));
                    llp.gravity = Gravity.CENTER;
                    logoWrap.addView(iv, llp);
                } else {
                    BankLogoView logoV2 = new BankLogoView(act, b[1], halo);
                    FrameLayout.LayoutParams llp = new FrameLayout.LayoutParams(dp(34), dp(34));
                    llp.gravity = Gravity.CENTER;
                    logoWrap.addView(logoV2, llp);
                }
                r1.addView(logoWrap, new LinearLayout.LayoutParams(dp(44), dp(44)));

                LinearLayout nc = new LinearLayout(act);
                nc.setOrientation(LinearLayout.VERTICAL);
                TextView bn = tv(isCash ? "صندوق" : bankDisplayName(b[1]), 16, 0xFFFFFFFF, true);
                bn.setTypeface(bankFont(b[1]));
                nc.addView(bn);
                nc.addView(tv(isCash ? "حساب نقدی" : "شماره حساب: " + fa(b[2]), 11, 0xCCFFFFFF, false), mp(3));
                LinearLayout.LayoutParams nclp = new LinearLayout.LayoutParams(0, WRAP, 1f);
                nclp.setMargins(dp(10), 0, 0, 0);
                r1.addView(nc, nclp);
                cc.addView(r1);

                // ردیف ۲: چیپ
                LinearLayout r2 = new LinearLayout(act);
                r2.setOrientation(LinearLayout.HORIZONTAL);
                r2.setGravity(Gravity.CENTER_VERTICAL);
                r2.setPadding(0, dp(12), 0, 0);
                r2.addView(new ChipView(act), new LinearLayout.LayoutParams(dp(46), dp(33)));
                cc.addView(r2);

                // ردیف ۳: صاحب حساب + شماره کارت
                LinearLayout r3 = new LinearLayout(act);
                r3.setOrientation(LinearLayout.HORIZONTAL);
                r3.setPadding(0, dp(12), 0, 0);
                r3.addView(cardField("صاحب حساب", (b[3] == null || b[3].length() == 0) ? "—" : b[3], 13), new LinearLayout.LayoutParams(0, WRAP, 1f));
                r3.addView(cardField("شماره کارت", (b[5] == null || b[5].length() == 0) ? "—" : formatCardNo(b[5]), 13), new LinearLayout.LayoutParams(0, WRAP, 1.15f));
                cc.addView(r3);

                // ردیف ۴: شبا
                LinearLayout r4 = new LinearLayout(act);
                r4.setOrientation(LinearLayout.HORIZONTAL);
                r4.setPadding(0, dp(10), 0, 0);
                String shebaTxt = isCash ? "—" : (b[6] == null || b[6].length() == 0 ? "—" : b[6].toUpperCase());
                r4.addView(cardField("شماره شبا", shebaTxt, 10), new LinearLayout.LayoutParams(0, WRAP, 1f));
                cc.addView(r4);

                // ردیف ۵: موجودی + چشم + اشتراک‌گذاری
                LinearLayout balRow = new LinearLayout(act);
                balRow.setOrientation(LinearLayout.HORIZONTAL);
                balRow.setGravity(Gravity.CENTER_VERTICAL);
                balRow.setPadding(0, dp(14), 0, 0);

                final TextView balTv = tv(balanceHidden[0] ? "••••••••" : money(bankBal(b[0])) + " ریال", 17, 0xFFFFFFFF, true);
                balRow.addView(balTv, new LinearLayout.LayoutParams(0, WRAP, 1f));

                final IconView eye = new IconView(act, balanceHidden[0] ? "eye_off" : "eye", 0xFFFFFFFF);
                click(eye, new Runnable() {
                    public void run() {
                        balanceHidden[0] = !balanceHidden[0];
                        eye.name = balanceHidden[0] ? "eye_off" : "eye";
                        eye.invalidate();
                        if (balanceHidden[0]) balTv.setText("••••••••");
                        else countUp(balTv, bankBal(b[0]), " ریال");
                    }
                });
                balRow.addView(eye, new LinearLayout.LayoutParams(dp(22), dp(22)));

                IconView shareIc = new IconView(act, "share", 0xFFFFFFFF);
                click(shareIc, new Runnable() { public void run() { shareBankInfo(b); } });
                LinearLayout.LayoutParams shlp = new LinearLayout.LayoutParams(dp(22), dp(22));
                shlp.setMargins(dp(12), 0, 0, 0);
                balRow.addView(shareIc, shlp);
                cc.addView(balRow);

                LinearLayout bot = new LinearLayout(act);
                bot.setOrientation(LinearLayout.HORIZONTAL);
                bot.setGravity(Gravity.CENTER_VERTICAL);
                bot.setPadding(0, dp(12), 0, 0);
                TextView stmtBtn = ctr(tv("‹ صورت‌حساب", 12, 0xFFFFFFFF, true));
                click(stmtBtn, new Runnable() { public void run() { show("stmt"); } });
                bot.addView(stmtBtn, new LinearLayout.LayoutParams(0, WRAP, 1f));

                TextView detBtn = ctr(tv("جزئیات ⋮", 12, 0xFFFFFFFF, true));
                click(detBtn, new Runnable() {
                    public void run() { if (b[0].equals("0")) show("bank"); else bankDetail(b[0]); }
                });
                bot.addView(detBtn);
                cc.addView(bot);

                card.addView(cc, new FrameLayout.LayoutParams(MATCH, WRAP));
                cardHolder.addView(card, new LinearLayout.LayoutParams(MATCH, WRAP));

                // ورود نرم کارت
                card.setAlpha(0f);
                card.setTranslationX(dp(26));
                card.animate().alpha(1f).translationX(0f).setDuration(230).start();

                // نقطه‌ها + موجودی کل با انیمیشن عدد
                for (int i = 0; i < banks.size(); i++) {
                    TextView d = new TextView(act);
                    GradientDrawable dg = new GradientDrawable();
                    dg.setShape(GradientDrawable.OVAL);
                    dg.setColor(i == cur[0] ? TEAL : LINE);
                    d.setBackground(dg);
                    LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(i == cur[0] ? 18 : 8), dp(8));
                    dlp.setMargins(dp(4), 0, dp(4), 0);
                    dotsRow.addView(d, dlp);
                }
                final TextView sumTv = tv(balanceHidden[0] ? "••••" : money(sumBanks()) + " ریال", 12, MUTED, true);
                LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(WRAP, WRAP);
                vlp.setMargins(dp(10), 0, 0, 0);
                dotsRow.addView(sumTv, vlp);
                if (!balanceHidden[0]) countUp(sumTv, sumBanks(), " ریال");

                // ===== تراکنش‌های همین کارت =====
                txBox.addView(sectionHeader("تراکنش‌های " + (isCash ? "صندوق" : bankDisplayName(b[1])), "receipt"));
                ArrayList<String[]> tx = rows("SELECT p.date,p.type,p.amount,IFNULL(p.note,''),IFNULL(pt.name,'') FROM pay p LEFT JOIN party pt ON pt.id=p.party WHERE p.bank=? ORDER BY p.id DESC LIMIT 6", b[0]);
                if (tx.size() == 0) {
                    txBox.addView(empty("تراکنشی برای این حساب ثبت نشده"));
                } else {
                    for (final String[] t : tx) {
                        boolean rec = t[1].equals("receive");
                        String ttl = (rec ? "دریافت" : "پرداخت") + (t[4].length() > 0 ? " — " + t[4] : "");
                        String sub = fa(t[0]) + (t[3].length() > 0 ? " • " + t[3] : "");
                        txBox.addView(itemCard(ttl, sub, (rec ? "+" : "−") + money(parseD(t[2])), rec ? GREEN : RED, new Runnable() {
                            public void run() { payTab = t[1].equals("receive") ? "receive" : "pay"; show("pay"); }
                        }), mp(8));
                    }
                }
            }
        };

        // ورق زدن با کشیدن انگشت
        final float[] downX = {0};
        final boolean[] moved = {false};
        cardHolder.setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) { downX[0] = e.getX(); moved[0] = false; return true; }
                if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    float dx = e.getX() - downX[0];
                    if (Math.abs(dx) > dp(6)) moved[0] = true;
                    if (cardHolder.getChildCount() > 0) cardHolder.getChildAt(0).setTranslationX(dx * 0.35f);
                    return true;
                }
                if (e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL) {
                    float dx = e.getX() - downX[0];
                    if (dx > dp(50) && cur[0] < banks.size() - 1) {
                        cur[0]++;
                        if (drawCardRef[0] != null) drawCardRef[0].run();
                    } else if (dx < -dp(50) && cur[0] > 0) {
                        cur[0]--;
                        if (drawCardRef[0] != null) drawCardRef[0].run();
                    } else if (cardHolder.getChildCount() > 0) {
                        final View ch = cardHolder.getChildAt(0);
                        ch.animate().translationX(0f).setDuration(160).start();
                    }
                    return true;
                }
                return false;
            }
        });

        drawCardRef[0].run();

        c.addView(holderWrap);
        c.addView(dotsRow);
        c.addView(txBox);

        // ===== شبکه خدمات (۴ ستونی) =====
        c.addView(sectionHeader("خدمات", "star"));
        LinearLayout grid = col();
        grid.setPadding(dp(8), dp(2), dp(8), 0);

        String[][] tiles = {
                {"tag", "فروش", "#0E7490", "sale"},
                {"cart", "خرید", "#2563EB", "purchase"},
                {"swap", "دریافت و پرداخت", "#1D4ED8", "payall"},
                {"undo", "برگشت از فروش", "#B45309", "sale_return"},
                {"up", "پرداختی", "#C2410C", "pay"},
                {"down", "دریافتی", "#0F766E", "receive"},
                {"chart", "سود و زیان", "#7C3AED", "pl"},
                {"redo", "برگشت از خرید", "#A16207", "purchase_return"},
                {"scale", "راس‌گیری", "#6D28D9", "rasg"},
                {"doc", "صورت‌حساب", "#1D4ED8", "stmt"},
                {"list", "اسناد", "#B45309", "doc"},
                {"cheque", "چک‌ها", "#059669", "chq"},
                {"box", "کالا و انبار", "#0E7490", "prod"},
                {"gear", "تنظیمات", "#64748B", "settings"},
                {"archive", "انبارداری", "#0F766E", "wh"},
                {"bank", "بانک‌ها", "#1E3A8A", "bank"}
        };

        for (int i = 0; i < tiles.length; i += 4) {
            LinearLayout r = new LinearLayout(this);
            r.setOrientation(LinearLayout.HORIZONTAL);
            for (int j = 0; j < 4; j++) {
                if (i + j >= tiles.length) break;
                final String[] t = tiles[i + j];
                LinearLayout tile = col();
                tile.setGravity(Gravity.CENTER);
                tile.setPadding(dp(4), dp(10), dp(4), dp(10));
                GradientDrawable tg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                        new int[]{CARD_BG, lighten(Color.parseColor(t[2]), 0.90f)});
                tg.setCornerRadius(dp(18));
                tg.setStroke(dp(1), LINE);
                tile.setBackground(tg);
                tile.setElevation(dp(2));
                tile.addView(iconBox(t[0], Color.parseColor(t[2]), 34, 20, 12));
                TextView lb = ctr(tv(t[1], 10, TEXT, true));
                lb.setPadding(0, dp(6), 0, 0);
                lb.setMaxLines(2);
                lb.setLineSpacing(0f, 0.9f);
                tile.addView(lb);
                click(tile, new Runnable() {
                    public void run() {
                        String a = t[3];
                        if (a.equals("wh")) { prodTab = "wh"; show("prod"); }
                        else if (a.equals("payall")) { payTab = "receive"; show("pay"); }
                        else open(a);
                    }
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(88), 1f);
                lp.setMargins(dp(4), dp(4), dp(4), dp(4));
                r.addView(tile, lp);
            }
            grid.addView(r, mp(6));
        }
        c.addView(grid);

        frame = new FrameLayout(this);
        frame.addView(sv);
        end();
    }

    // ============================================================
    // بخش ۵ : ماژول کامل مدیریت چک‌ها
    // ============================================================
    String chqSort = "due_asc";
    boolean chqColsReady = false;

    void ensureChqCols() {
        if (chqColsReady) return;
        chqColsReady = true;
        String[] cols = {
                "ALTER TABLE cheques ADD COLUMN spend_pay INTEGER DEFAULT 0",
                "ALTER TABLE cheques ADD COLUMN spend_party INTEGER DEFAULT 0",
                "ALTER TABLE cheques ADD COLUMN spend_date TEXT DEFAULT ''",
                "ALTER TABLE cheques ADD COLUMN spend_note TEXT DEFAULT ''",
                "ALTER TABLE cheques ADD COLUMN status_at TEXT DEFAULT ''",
                "ALTER TABLE cheques ADD COLUMN back_at TEXT DEFAULT ''",
                "ALTER TABLE cheques ADD COLUMN cleared_bank INTEGER DEFAULT 0"
        };
        for (int i = 0; i < cols.length; i++) {
            try { db.execSQL(cols[i]); } catch (Exception ignored) { }
        }
    }

    int chqColor(int st) {
        if (st == 1) return GREEN;
        if (st == 2) return BLUE;
        if (st == 3) return RED;
        return TEAL;
    }

    String chqStatusTxt(int st) {
        if (st == 1) return "وصول شده";
        if (st == 2) return "خرج شده";
        if (st == 3) return "برگشتی";
        return "در جریان";
    }

    String chqSortLabel(String s) {
        if (s.equals("due_desc")) return "دورترین سررسید";
        if (s.equals("amount_desc")) return "بیشترین مبلغ";
        if (s.equals("amount_asc")) return "کمترین مبلغ";
        if (s.equals("new")) return "جدیدترین";
        return "نزدیک‌ترین سررسید";
    }

    String chqOrderBy(String s) {
        if (s.equals("due_desc")) return " ORDER BY c.due_date DESC, c.id DESC";
        if (s.equals("amount_desc")) return " ORDER BY c.amount DESC, c.id DESC";
        if (s.equals("amount_asc")) return " ORDER BY c.amount ASC, c.id DESC";
        if (s.equals("new")) return " ORDER BY c.id DESC";
        return " ORDER BY c.due_date ASC, c.id DESC";
    }

    String chqNow() {
        return today() + " " + new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
    }

    void chqV2() {
        ensureChqCols();
        LinearLayout b = begin("چک‌ها", true);

        b.addView(chipRow(new String[]{"همه", "در جریان", "وصول شده", "برگشتی", "خرج شده"},
                new String[]{"all", "0", "1", "3", "2"}, chqFilter, 4));

        String base = "SELECT c.id, IFNULL(c.chq_no,''), IFNULL(c.bank,''), IFNULL(c.branch,''), IFNULL(c.serial,'')," +
                " IFNULL(c.sayad,''), IFNULL(c.amount,0), IFNULL(c.due_date,''), IFNULL(c.status,0), IFNULL(c.pay_id,0)," +
                " COALESCE(p.name,'-'), IFNULL(c.spend_party,0) FROM cheques c" +
                " LEFT JOIN pay x ON x.id = c.pay_id LEFT JOIN party p ON p.id = x.party";
        ArrayList<String[]> list;
        if (chqFilter.equals("all")) list = rows(base + chqOrderBy(chqSort));
        else list = rows(base + " WHERE IFNULL(c.status,0)=? " + chqOrderBy(chqSort), chqFilter);

        LinearLayout sortRow = row();
        sortRow.setPadding(dp(4), dp(8), dp(4), 0);
        sortRow.addView(tv("تعداد: " + fa(String.valueOf(list.size())), 12, MUTED, true),
                new LinearLayout.LayoutParams(0, WRAP, 1f));
        TextView sb = ctr(tv("مرتب‌سازی: " + chqSortLabel(chqSort), 11, TEAL, true));
        sb.setPadding(dp(12), dp(6), dp(12), dp(6));
        sb.setBackground(rd(FIELD_BG, 14, LINE));
        click(sb, new Runnable() { public void run() { chqSortSheet(); } });
        sortRow.addView(sb);
        b.addView(sortRow, mp(8));

        double sum = 0;
        String ras = "";
        int rasNum = 0;
        for (String[] r : list) {
            sum += parseD(r[6]);
            int st = (int) parseD(r[8]);
            String d = r[7];
            if (d != null && d.length() > 0 && st != 1 && st != 2) {
                int n = dayNum(d);
                if (rasNum == 0 || n < rasNum) { rasNum = n; ras = d; }
            }
        }

        if (list.size() == 0) b.addView(empty("چکی برای نمایش وجود ندارد"));
        for (int i = 0; i < list.size(); i++) {
            b.addView(chqV2Row(list.get(i)), mp(8));
        }

        chqV2Bottom(sum, list.size(), ras);
        end();
    }

    View chqV2Row(final String[] r) {
        final String id = r[0];
        int st = (int) parseD(r[8]);
        int col = chqColor(st);

        LinearLayout c = row();
        c.setPadding(dp(12), dp(10), dp(12), dp(10));
        c.setBackground(rd(CARD_BG, 16, LINE));
        c.setElevation(dp(1));

        c.addView(makeBankLogoView(r[2], 42, bankHaloColor(r[2])));

        LinearLayout t = col();
        t.setPadding(dp(10), 0, 0, 0);
        t.addView(tv(bankDisplayName(r[2]), 14, TEXT, true));
        TextView s1 = tv("سررسید: " + fa(r[7]) + "  |  چک " + fa(r[1]), 11, MUTED, false);
        s1.setPadding(0, dp(3), 0, 0);
        t.addView(s1);
        c.addView(t, new LinearLayout.LayoutParams(0, WRAP, 1f));

        LinearLayout amtBox = col();
        amtBox.setGravity(Gravity.CENTER);
        amtBox.addView(ctr(tv(money(parseD(r[6])), 13, col, true)));
        TextView stv = ctr(tv(chqStatusTxt(st), 10, col, true));
        stv.setPadding(dp(8), dp(2), dp(8), dp(2));
        stv.setBackground(rd(lighten(col, 0.86f), 10));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(WRAP, WRAP);
        slp.topMargin = dp(4);
        amtBox.addView(stv, slp);
        c.addView(amtBox);

        IconView pen = new IconView(this, "pencil", BLUE);
        click(pen, new Runnable() { public void run() { chqV2Form(id); } });
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(dp(20), dp(20));
        plp.leftMargin = dp(10);
        c.addView(pen, plp);

        click(c, new Runnable() { public void run() { chqV2Detail(id); } });
        return c;
    }

    void chqV2Bottom(double sum, int count, String ras) {
        LinearLayout r = row();
        r.setPadding(dp(14), dp(6), dp(14), dp(8));
        LinearLayout pill = row();
        pill.setPadding(dp(16), dp(10), dp(16), dp(10));
        pill.setBackground(rd(0xFFDBEAFE, 18));

        LinearLayout c1 = col();
        c1.addView(tv("جمع چک‌ها (" + fa(String.valueOf(count)) + " فقره)", 11, BLUE, true));
        c1.addView(tv(money(sum) + " ریال", 14, BLUE, true), mp(2));
        pill.addView(c1, new LinearLayout.LayoutParams(0, WRAP, 1f));

        LinearLayout c2 = col();
        c2.setGravity(Gravity.CENTER);
        c2.addView(ctr(tv("رأس سررسید", 11, TEAL, true)));
        c2.addView(ctr(tv(ras.length() == 0 ? "-" : fa(ras), 13, TEAL, true)), mp(2));
        pill.addView(c2, new LinearLayout.LayoutParams(WRAP, WRAP));

        r.addView(pill, wt(1, 0, 0, 10, 0));

        TextView f = ctr(tv("+", 28, 0xFFFFFFFF, true));
        f.setBackground(rd(SAVE, 16));
        f.setElevation(dp(4));
        click(f, new Runnable() { public void run() { chqV2Form(null); } });
        r.addView(f, new LinearLayout.LayoutParams(dp(52), dp(52)));
        if (root != null) root.addView(r);
    }

    void chqSortSheet() {
        LinearLayout b = col();
        final String[] vals = {"due_asc", "due_desc", "amount_desc", "amount_asc", "new"};
        for (int i = 0; i < vals.length; i++) {
            final String v = vals[i];
            b.addView(btn(chqSortLabel(v), v.equals(chqSort) ? TEAL : NAVY2, new Runnable() {
                public void run() {
                    chqSort = v;
                    render();
                }
            }), mp(6));
        }
        sheet("مرتب‌سازی چک‌ها", b);
    }

    void chqV2Form(final String editId) {
        ensureChqCols();
        final boolean isEdit = editId != null && editId.length() > 0;
        String eNo = "", eBank = "", eBranch = "", eSerial = "", eSayad = "", eAmt = "", eDue = "";
        String eKind = "receive", eParty = "0";
        if (isEdit) {
            ArrayList<String[]> a = rows("SELECT IFNULL(c.chq_no,''),IFNULL(c.bank,''),IFNULL(c.branch,''),IFNULL(c.serial,'')," +
                    "IFNULL(c.sayad,''),IFNULL(c.amount,0),IFNULL(c.due_date,''),IFNULL(x.party,0),IFNULL(x.type,'receive')" +
                    " FROM cheques c LEFT JOIN pay x ON x.id=c.pay_id WHERE c.id=?", editId);
            if (a.size() == 0) { toast("چک یافت نشد"); return; }
            eNo = a.get(0)[0]; eBank = a.get(0)[1]; eBranch = a.get(0)[2]; eSerial = a.get(0)[3];
            eSayad = a.get(0)[4]; eAmt = a.get(0)[5]; eDue = a.get(0)[6];
            eParty = a.get(0)[7]; eKind = a.get(0)[8].equals("pay") ? "pay" : "receive";
        }

        LinearLayout b = col();
        final EditText no = field("شماره چک", false, eNo);
        no.setTag("ignore_grouping");
        limitDigits(no, 6);
        final EditText branch = field("کد شعبه", false, eBranch);
        branch.setTag("ignore_grouping");
        limitDigits(branch, 4);
        final EditText serial = field("شماره سریال", false, eSerial);
        serial.setTag("ignore_grouping");
        limitDigits(serial, 6);
        final EditText sayad = field("شناسه صیادی (۱۶ رقم)", false, eSayad);
        sayad.setTag("ignore_grouping");
        limitDigits(sayad, 16);
        final EditText amt = field("مبلغ (ریال)", true, eAmt);
        final EditText due = dateField("تاریخ سررسید", eDue.length() == 0 ? fa(today()) : fa(eDue));

        final ArrayList<String> bankNames = new ArrayList<String>();
        final ArrayList<String> bankIds = new ArrayList<String>();
        for (String[] r : rows("SELECT id,name FROM bank ORDER BY name")) {
            bankIds.add(r[0]);
            bankNames.add(r[1]);
        }

        final FrameLayout logoHolder = new FrameLayout(this);
        final Spinner spBank;
        final EditText bankTxt;
        final Runnable[] setLogo = new Runnable[1];

        if (bankNames.size() > 0) {
            int sel = bankNames.indexOf(eBank);
            spBank = styledSpinner(bankNames, sel < 0 ? 0 : sel);
            bankTxt = null;
            setLogo[0] = new Runnable() {
                public void run() {
                    int p = spBank.getSelectedItemPosition();
                    String nm = (p >= 0 && p < bankNames.size()) ? bankNames.get(p) : "";
                    logoHolder.removeAllViews();
                    logoHolder.addView(makeBankLogoView(nm, 44, bankHaloColor(nm)),
                            new FrameLayout.LayoutParams(dp(44), dp(44)));
                }
            };
            spBank.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { setLogo[0].run(); }
                public void onNothingSelected(AdapterView<?> p) { }
            });
        } else {
            spBank = null;
            bankTxt = field("نام بانک", false, eBank);
            setLogo[0] = new Runnable() {
                public void run() {
                    String nm = val(bankTxt);
                    logoHolder.removeAllViews();
                    logoHolder.addView(makeBankLogoView(nm, 44, bankHaloColor(nm)),
                            new FrameLayout.LayoutParams(dp(44), dp(44)));
                }
            };
            bankTxt.addTextChangedListener(new TextWatcher() {
                public void beforeTextChanged(CharSequence s, int a, int b2, int c) { }
                public void onTextChanged(CharSequence s, int a, int b2, int c) { }
                public void afterTextChanged(Editable s) { setLogo[0].run(); }
            });
        }

        LinearLayout bankRow = row();
        LinearLayout bankBody = col();
        bankBody.addView(spBank != null ? (View) spBank : (View) bankTxt);
        bankRow.addView(bankBody, new LinearLayout.LayoutParams(0, WRAP, 1f));
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(dp(44), dp(44));
        llp.leftMargin = dp(10);
        bankRow.addView(logoHolder, llp);

        final String[] kindVal = { eKind };
        final TextView kRec = ctr(tv("دریافتی", 12, TEXT, true));
        final TextView kPay = ctr(tv("پرداختی", 12, TEXT, true));
        kRec.setPadding(dp(14), dp(8), dp(14), dp(8));
        kPay.setPadding(dp(14), dp(8), dp(14), dp(8));
        final Runnable[] styleKind = new Runnable[1];
        styleKind[0] = new Runnable() {
            public void run() {
                boolean rc = kindVal[0].equals("receive");
                kRec.setTextColor(rc ? 0xFFFFFFFF : TEXT);
                kRec.setBackground(rd(rc ? TEAL : CARD_BG, 20, rc ? TEAL : LINE));
                kPay.setTextColor(!rc ? 0xFFFFFFFF : TEXT);
                kPay.setBackground(rd(!rc ? TEAL : CARD_BG, 20, !rc ? TEAL : LINE));
            }
        };
        click(kRec, new Runnable() { public void run() { kindVal[0] = "receive"; styleKind[0].run(); } });
        click(kPay, new Runnable() { public void run() { kindVal[0] = "pay"; styleKind[0].run(); } });
        styleKind[0].run();
        LinearLayout kindRow = row();
        kindRow.addView(kRec);
        LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(WRAP, WRAP);
        klp.leftMargin = dp(8);
        kindRow.addView(kPay, klp);

        final Opts po = partyOpts("بدون طرف حساب");
        final Spinner party = po.spin(eParty);

        b.addView(labeled("نوع چک", kindRow), mp(8));
        b.addView(labeled("شماره چک", no), mp(8));
        b.addView(labeled("بانک / شعبه", bankRow), mp(8));
        b.addView(row2(labeled("کد شعبه", branch), labeled("شماره سریال", serial)), mp(8));
        b.addView(labeled("شناسه صیادی", sayad), mp(8));
        b.addView(row2(labeled("مبلغ (ریال)", amt), labeled("تاریخ سررسید", due)), mp(8));
        b.addView(labeled("طرف حساب", party), mp(8));

        final Dialog d = sheet(isEdit ? "ویرایش چک" : "افزودن چک", b);

        b.addView(btn(isEdit ? "ذخیره تغییرات" : "ثبت چک", SAVE, new Runnable() {
            public void run() {
                String noV = val(no);
                String bankV = spBank != null ? (spBank.getSelectedItemPosition() >= 0
                        ? bankNames.get(spBank.getSelectedItemPosition()) : "") : val(bankTxt);
                if (noV.length() == 0) { toast("شماره چک را وارد کنید"); return; }
                if (bankV.trim().length() == 0) { toast("نام بانک را انتخاب یا وارد کنید"); return; }
                double amtV = parseD(val(amt));
                if (amtV <= 0) { toast("مبلغ چک را وارد کنید"); return; }
                if (val(due).trim().length() == 0) { toast("تاریخ سررسید را وارد کنید"); return; }
                if (val(sayad).length() > 0 && val(sayad).length() != 16) { toast("شناسه صیادی باید ۱۶ رقم باشد"); return; }
                if (val(serial).length() > 0 && val(serial).length() != 6) { toast("شماره سریال باید ۶ رقم باشد"); return; }
                if (val(branch).length() > 0 && val(branch).length() < 2) { toast("کد شعبه باید حداقل ۲ رقم باشد"); return; }

                String dupSql = "SELECT id FROM cheques WHERE chq_no=? AND bank=?";
                ArrayList<String[]> dup;
                if (isEdit) dup = rows(dupSql + " AND id<>?", noV, bankV, editId);
                else dup = rows(dupSql, noV, bankV);
                if (dup.size() > 0) { toast("این شماره چک برای همین بانک قبلاً ثبت شده است"); return; }
                if (val(sayad).length() == 16) {
                    ArrayList<String[]> dup2;
                    if (isEdit) dup2 = rows("SELECT id FROM cheques WHERE sayad=? AND id<>?", val(sayad), editId);
                    else dup2 = rows("SELECT id FROM cheques WHERE sayad=?", val(sayad));
                    if (dup2.size() > 0) { toast("این شناسه صیادی قبلاً ثبت شده است"); return; }
                }

                String partyId = po.get(party);
                long bankId = 0;
                int bIdx = bankIds.indexOf(bankV);
                if (bIdx >= 0) bankId = (long) parseD(bankIds.get(bIdx));
                String dueV = normalize(val(due));
                String kind = kindVal[0];

                if (!isEdit) {
                    ContentValues pv = new ContentValues();
                    pv.put("type", kind);
                    pv.put("date", today());
                    pv.put("party", (long) parseD(partyId));
                    pv.put("amount", amtV);
                    pv.put("bank", bankId);
                    pv.put("note", "چک شماره " + noV);
                    pv.put("method", "cheque");
                    pv.put("chq", noV);
                    pv.put("due", dueV);
                    pv.put("status", 0);
                    long payId = db.insert("pay", null, pv);

                    ContentValues cc = new ContentValues();
                    cc.put("pay_id", payId);
                    cc.put("chq_no", noV);
                    cc.put("bank", bankV);
                    cc.put("branch", val(branch));
                    cc.put("serial", val(serial));
                    cc.put("sayad", val(sayad));
                    cc.put("amount", amtV);
                    cc.put("due_date", dueV);
                    cc.put("status", 0);
                    cc.put("status_at", chqNow());
                    db.insert("cheques", null, cc);
                    logAction((kind.equals("receive") ? "ثبت چک دریافتی " : "ثبت چک پرداختی ") + noV);
                } else {
                    ContentValues cc = new ContentValues();
                    cc.put("chq_no", noV);
                    cc.put("bank", bankV);
                    cc.put("branch", val(branch));
                    cc.put("serial", val(serial));
                    cc.put("sayad", val(sayad));
                    cc.put("amount", amtV);
                    cc.put("due_date", dueV);
                    db.update("cheques", cc, "id=?", new String[]{editId});

                    ArrayList<String[]> pr = rows("SELECT IFNULL(pay_id,0) FROM cheques WHERE id=?", editId);
                    if (pr.size() > 0) {
                        String pid = pr.get(0)[0];
                        if (!pid.equals("0")) {
                            ContentValues pv = new ContentValues();
                            pv.put("type", kind);
                            pv.put("party", (long) parseD(partyId));
                            pv.put("amount", amtV);
                            pv.put("bank", bankId);
                            pv.put("chq", noV);
                            pv.put("due", dueV);
                            pv.put("note", "چک شماره " + noV);
                            db.update("pay", pv, "id=?", new String[]{pid});
                        }
                    }
                    logAction("ویرایش چک " + noV);
                }
                d.dismiss();
                toast(isEdit ? "تغییرات ذخیره شد" : "چک ثبت شد");
                render();
            }
        }), mp(12));
    }

    void chqV2Detail(final String id) {
        ensureChqCols();
        ArrayList<String[]> a = rows("SELECT IFNULL(c.chq_no,''),IFNULL(c.bank,''),IFNULL(c.branch,''),IFNULL(c.serial,'')," +
                "IFNULL(c.sayad,''),IFNULL(c.amount,0),IFNULL(c.due_date,''),IFNULL(c.status,0),IFNULL(c.pay_id,0)," +
                "COALESCE(p.name,'-'),IFNULL(x.date,''),IFNULL(x.type,'receive'),IFNULL(c.spend_party,0)," +
                "IFNULL(c.spend_date,''),IFNULL(c.cleared_date,''),IFNULL(c.cleared_note,'')" +
                " FROM cheques c LEFT JOIN pay x ON x.id=c.pay_id LEFT JOIN party p ON p.id=x.party WHERE c.id=?", id);
        if (a.size() == 0) { toast("چک یافت نشد"); return; }
        final String[] r = a.get(0);
        final int st = (int) parseD(r[7]);

        LinearLayout b = col();

        LinearLayout head = row();
        head.addView(makeBankLogoView(r[1], 52, bankHaloColor(r[1])));
        LinearLayout ht = col();
        ht.setPadding(dp(10), 0, 0, 0);
        ht.addView(tv(bankDisplayName(r[1]), 16, TEXT, true));
        TextView stv = tv(chqStatusTxt(st), 12, chqColor(st), true);
        stv.setPadding(0, dp(3), 0, 0);
        ht.addView(stv);
        head.addView(ht, new LinearLayout.LayoutParams(0, WRAP, 1f));
        b.addView(head, mp(6));

        b.addView(tv("مبلغ: " + money(parseD(r[5])) + " ریال", 15, SAVE, true), mp(12));
        b.addView(tv("تاریخ سررسید: " + fa(r[6]), 13, TEXT, false), mp(8));
        b.addView(tv("شماره چک: " + fa(r[0]), 13, TEXT, false), mp(4));
        if (r[2].length() > 0) b.addView(tv("کد شعبه: " + fa(r[2]), 13, TEXT, false), mp(4));
        if (r[3].length() > 0) b.addView(tv("شماره سریال: " + fa(r[3]), 13, TEXT, false), mp(4));
        if (r[4].length() > 0) b.addView(tv("شناسه صیادی: " + fa(r[4]), 13, TEXT, false), mp(4));
        b.addView(tv("طرف حساب: " + r[9], 13, TEXT, false), mp(4));
        if (r[11].equals("pay")) b.addView(tv("نوع: چک پرداختی", 12, MUTED, false), mp(4));
        else b.addView(tv("نوع: چک دریافتی", 12, MUTED, false), mp(4));
        if (r[14].length() > 0) b.addView(tv("تاریخ وصول: " + fa(r[14]) + (r[15].length() > 0 ? " (" + r[15] + ")" : ""), 12, GREEN, true), mp(4));
        if (parseD(r[12]) > 0) b.addView(tv("خرج شده برای: " + chqPartyName(r[12]) + " در " + fa(r[13]), 12, BLUE, true), mp(4));

        final Dialog[] dd = new Dialog[1];

        b.addView(btn("شبیه‌ساز چک", TEAL, new Runnable() {
            public void run() { dd[0].dismiss(); chqSimSheet(id); }
        }), mp(12));

        b.addView(btn("ویرایش", NAVY2, new Runnable() {
            public void run() { dd[0].dismiss(); chqV2Form(id); }
        }), mp(8));

        if (st == 0 && r[11].equals("receive")) {
            b.addView(btn("خرج کردن چک (پرداخت به شخص دیگر)", BLUE, new Runnable() {
                public void run() { dd[0].dismiss(); chqV2Spend(id); }
            }), mp(8));
            b.addView(btn("وصول شد", GREEN, new Runnable() {
                public void run() { dd[0].dismiss(); chqV2Clear(id); }
            }), mp(8));
            b.addView(btn("برگشت چک", RED, new Runnable() {
                public void run() { dd[0].dismiss(); chqV2SetStatus(id, 3, "برگشت چک"); }
            }), mp(8));
        }
        if (st == 2) {
            b.addView(btn("بازگرداندن چک به حالت در جریان", NAVY2, new Runnable() {
                public void run() { dd[0].dismiss(); chqV2CancelSpend(id); }
            }), mp(8));
        }

        b.addView(btn("حذف چک", RED, new Runnable() {
            public void run() {
                dd[0].dismiss();
                confirm("این چک حذف شود؟", new Runnable() { public void run() { chqV2Delete(id); } });
            }
        }), mp(8));

        dd[0] = sheet("جزئیات چک", b);
    }

    String chqPartyName(String pid) {
        ArrayList<String[]> p = rows("SELECT name FROM party WHERE id=?", pid);
        return p.size() > 0 ? p.get(0)[0] : "-";
    }

    void chqV2Clear(final String id) {
        LinearLayout b = col();
        final Opts bo = bankOpts();
        final Spinner sp = bo.spin("0");
        b.addView(tv("این چک در کدام حساب وصول شد؟", 13, TEXT, true), mp(4));
        b.addView(labeled("حساب / کارت بانکی", sp), mp(10));
        final Dialog d = sheet("ثبت وصول چک", b);
        b.addView(btn("ثبت وصول", GREEN, new Runnable() {
            public void run() {
                String bankId = bo.get(sp);
                ArrayList<String[]> pr = rows("SELECT IFNULL(pay_id,0) FROM cheques WHERE id=?", id);
                exec("UPDATE cheques SET status=1, cleared_date=?, cleared_note=?, cleared_bank=?, status_at=? WHERE id=?",
                        today(), "وصول شد", (long) parseD(bankId), chqNow(), id);
                if (pr.size() > 0 && !pr.get(0)[0].equals("0")) {
                    exec("UPDATE pay SET status=1, bank=? WHERE id=?", (long) parseD(bankId), pr.get(0)[0]);
                }
                logAction("ثبت وصول چک");
                d.dismiss();
                toast("چک وصول شد");
                render();
            }
        }), mp(12));
    }

    void chqV2SetStatus(final String id, final int newStatus, final String why) {
        ArrayList<String[]> pr = rows("SELECT IFNULL(pay_id,0) FROM cheques WHERE id=?", id);
        String pid = pr.size() > 0 ? pr.get(0)[0] : "0";
        exec("UPDATE cheques SET status=?, status_at=?, back_at=? WHERE id=?",
                newStatus, chqNow(), newStatus == 3 ? chqNow() : "", id);
        if (!pid.equals("0")) {
            if (newStatus == 3) exec("UPDATE pay SET status=3 WHERE id=?", pid);
            else if (newStatus == 0) exec("UPDATE pay SET status=0 WHERE id=?", pid);
        }
        logAction(why);
        toast(why);
        render();
    }

    void chqV2CancelSpend(final String id) {
        ArrayList<String[]> a = rows("SELECT IFNULL(spend_pay,0) FROM cheques WHERE id=?", id);
        String sp = a.size() > 0 ? a.get(0)[0] : "0";
        if (!sp.equals("0")) {
            exec("DELETE FROM pay WHERE id=?", sp);
        }
        exec("UPDATE cheques SET status=0, spend_pay=0, spend_party=0, spend_date='', spend_note='', status_at=? WHERE id=?", chqNow(), id);
        logAction("بازگرداندن چک خرج‌شده به حالت در جریان");
        toast("چک به حالت در جریان برگشت");
        render();
    }

    void chqV2Delete(final String id) {
        ArrayList<String[]> pr = rows("SELECT IFNULL(pay_id,0) FROM cheques WHERE id=?", id);
        String pid = pr.size() > 0 ? pr.get(0)[0] : "0";
        exec("DELETE FROM cheques WHERE id=?", id);
        if (!pid.equals("0")) {
            ArrayList<String[]> rest = rows("SELECT COUNT(*) FROM cheques WHERE pay_id=?", pid);
            if (rest.size() > 0 && parseD(rest.get(0)[0]) == 0) exec("DELETE FROM pay WHERE id=?", pid);
        }
        logAction("حذف چک");
        toast("چک حذف شد");
        render();
    }

    void chqV2Spend(final String id) {
        ArrayList<String[]> a = rows("SELECT IFNULL(chq_no,''),IFNULL(bank,''),IFNULL(amount,0),IFNULL(due_date,'') FROM cheques WHERE id=?", id);
        if (a.size() == 0) return;
        final String[] r = a.get(0);

        LinearLayout b = col();
        b.addView(tv("چک " + fa(r[0]) + " - " + bankDisplayName(r[1]), 14, TEXT, true));
        b.addView(tv("مبلغ: " + money(parseD(r[2])) + " ریال", 13, SAVE, true), mp(6));

        final Opts po = partyOpts("انتخاب شخص");
        final Spinner party = po.spin("0");
        final EditText date = dateField("تاریخ پرداخت", fa(today()));
        final EditText note = field("توضیحات", false, "");

        b.addView(labeled("پرداخت به", party), mp(10));
        b.addView(labeled("تاریخ پرداخت", date), mp(8));
        b.addView(labeled("توضیحات", note), mp(8));

        final Dialog d = sheet("خرج کردن چک", b);
        b.addView(btn("ثبت پرداخت با این چک", BLUE, new Runnable() {
            public void run() {
                String partyId = po.get(party);
                if (partyId.equals("0")) { toast("شخص دریافت‌کننده را انتخاب کنید"); return; }
                ContentValues pv = new ContentValues();
                pv.put("type", "pay");
                pv.put("date", normalize(val(date)));
                pv.put("party", (long) parseD(partyId));
                pv.put("amount", parseD(r[2]));
                pv.put("bank", -1);
                pv.put("note", "پرداخت با چک شماره " + r[0] + (val(note).length() > 0 ? " - " + val(note) : ""));
                pv.put("method", "cheque");
                pv.put("chq", r[0]);
                pv.put("due", r[3]);
                pv.put("status", 0);
                long payId = db.insert("pay", null, pv);

                ContentValues cc = new ContentValues();
                cc.put("status", 2);
                cc.put("spend_pay", payId);
                cc.put("spend_party", (long) parseD(partyId));
                cc.put("spend_date", normalize(val(date)));
                cc.put("spend_note", val(note));
                cc.put("status_at", chqNow());
                db.update("cheques", cc, "id=?", new String[]{id});

                logAction("خرج کردن چک " + r[0]);
                d.dismiss();
                toast("چک خرج شد و در حساب شخص ثبت شد");
                render();
            }
        }), mp(12));
    }

    // ============================================================
    // بخش ۶ : شبیه‌ساز تصویری چک + استعلام چک
    // ============================================================

    View buildChequeSim(String chqNo, String bank, String sayad, String dueDate,
                        String owner, double amount, String serial) {
        int accent = bankHaloColor(bank);
        LinearLayout card = col();
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFFDFBF4);
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(2), accent);
        card.setBackground(bg);
        card.setElevation(dp(2));

        // سربرگ چک
        LinearLayout head = row();
        LinearLayout left = col();
        left.addView(tv("تاریخ سررسید", 10, MUTED, false));
        left.addView(tv(fa(dueDate), 13, TEXT, true), mp(2));
        head.addView(left, new LinearLayout.LayoutParams(0, WRAP, 1f));

        LinearLayout right = row();
        right.setGravity(Gravity.LEFT);
        right.addView(makeBankLogoView(bank, 40, accent));
        LinearLayout bn = col();
        bn.setPadding(dp(8), 0, 0, 0);
        bn.addView(tv(bankDisplayName(bank), 13, TEXT, true));
        bn.addView(tv("شماره چک: " + fa(chqNo), 11, MUTED, false), mp(2));
        right.addView(bn);
        head.addView(right);
        card.addView(head);

        View line = new View(this);
        line.setBackgroundColor(accent);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(MATCH, dp(2));
        llp.setMargins(0, dp(10), 0, dp(10));
        card.addView(line, llp);

        // مبلغ به حروف (میانه چک)
        TextView words = tv(numberToWords(amount) + " ریال", 12, TEXT, true);
        words.setGravity(Gravity.CENTER);
        words.setPadding(dp(8), dp(10), dp(8), dp(10));
        words.setBackground(rd(0xFFF4EFE1, 10, lighten(accent, 0.5f)));
        card.addView(words);

        // ردیف پایین: مبلغ به عدد (چپ) و شناسه صیادی
        LinearLayout mid = row();
        mid.setPadding(0, dp(10), 0, 0);
        LinearLayout amtBox = col();
        amtBox.addView(tv("مبلغ به عدد (ریال)", 10, MUTED, false));
        amtBox.addView(tv(money(amount), 15, accent, true), mp(2));
        mid.addView(amtBox, new LinearLayout.LayoutParams(0, WRAP, 1f));

        LinearLayout sy = col();
        sy.setGravity(Gravity.LEFT);
        sy.addView(tv("شناسه صیادی (۱۶ رقم)", 10, MUTED, false));
        sy.addView(tv(fa(sayad.length() == 0 ? "-----------" : sayad), 12, TEXT, true), mp(2));
        mid.addView(sy);
        card.addView(mid);

        // پایین: صاحب حساب و سریال
        LinearLayout foot = row();
        foot.setPadding(0, dp(10), 0, 0);
        foot.addView(tv("صاحب حساب: " + (owner == null || owner.length() == 0 ? "-" : owner), 11, TEXT, true),
                new LinearLayout.LayoutParams(0, WRAP, 1f));
        if (serial != null && serial.length() > 0)
            foot.addView(tv("سریال: " + fa(serial), 11, MUTED, false));
        card.addView(foot);

        return card;
    }

    void chqSimSheet(final String id) {
        ArrayList<String[]> a = rows("SELECT IFNULL(chq_no,''),IFNULL(bank,''),IFNULL(branch,''),IFNULL(serial,'')," +
                "IFNULL(sayad,''),IFNULL(amount,0),IFNULL(due_date,''),IFNULL(status,0),IFNULL(spend_party,0)," +
                "IFNULL(cleared_note,'') FROM cheques WHERE id=?", id);
        if (a.size() == 0) { toast("چک یافت نشد"); return; }
        final String[] r = a.get(0);
        String owner = pf.getString("company", "");
        String partyOwner = "";
        ArrayList<String[]> pr = rows("SELECT COALESCE(p.name,'') FROM cheques c LEFT JOIN pay x ON x.id=c.pay_id " +
                "LEFT JOIN party p ON p.id=x.party WHERE c.id=?", id);
        if (pr.size() > 0) partyOwner = pr.get(0)[0];

        LinearLayout b = col();
        b.addView(buildChequeSim(r[0], r[1], r[4], r[6], partyOwner.length() > 0 ? partyOwner : owner, parseD(r[5]), r[3]), mp(6));
        final Dialog d = sheet("شبیه‌ساز چک", b);
        b.addView(btn("استعلام چک", BLUE, new Runnable() {
            public void run() { chqInquiry(id, d); }
        }), mp(12));
        b.addView(btn("بستن", NAVY2, new Runnable() {
            public void run() { d.dismiss(); }
        }), mp(8));
    }

    void chqInquiry(final String id, final Dialog parent) {
        final String provider = pf.getString("inquiry_provider", "finnotech");
        final String key = pf.getString("inquiry_key", "");
        final String client = pf.getString("inquiry_client", "");
        if (key.trim().length() == 0) {
            toast("کلید استعلام در تنظیمات ثبت نشده است");
            showInquirySettings();
            return;
        }
        ArrayList<String[]> a = rows("SELECT IFNULL(sayad,''),IFNULL(chq_no,'') FROM cheques WHERE id=?", id);
        if (a.size() == 0) return;
        final String sayad = a.get(0)[0];
        if (sayad.length() != 16) { toast("شناسه صیادی باید ۱۶ رقم باشد"); return; }
        toast("در حال استعلام...");
        new Thread(new Runnable() {
            public void run() {
                String result = "";
                try {
                    java.net.HttpURLConnection conn;
                    if (provider.equals("ehrazino")) {
                        java.net.URL url = new java.net.URL("https://ehrazino.com/api/v1/sayad-check/");
                        conn = (java.net.HttpURLConnection) url.openConnection();
                        conn.setRequestMethod("POST");
                        conn.setDoOutput(true);
                        conn.setRequestProperty("Content-Type", "application/json");
                        conn.setRequestProperty("Authorization", "Bearer " + key);
                        String body = "{\"sayadId\":\"" + sayad + "\"}";
                        conn.getOutputStream().write(body.getBytes("UTF-8"));
                    } else {
                        String u = "https://api.finnotech.ir/credit/v2/clients/" + client +
                                "/sayadSerialInquiry?sayadId=" + sayad;
                        conn = (java.net.HttpURLConnection) new java.net.URL(u).openConnection();
                        conn.setRequestMethod("GET");
                        conn.setRequestProperty("Authorization", "Bearer " + key);
                    }
                    conn.setConnectTimeout(15000);
                    conn.setReadTimeout(15000);
                    int code = conn.getResponseCode();
                    java.io.InputStream is = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
                    if (is == null) result = "خطا " + code;
                    else {
                        java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(is, "UTF-8"));
                        StringBuilder sb = new StringBuilder();
                        String l;
                        while ((l = br.readLine()) != null) sb.append(l);
                        br.close();
                        result = sb.toString();
                    }
                } catch (Exception e) {
                    result = "خطا: " + e.getMessage();
                }
                final String out = result;
                runOnUiThread(new Runnable() {
                    public void run() { showInquiryResult(out); }
                });
            }
        }).start();
    }

    void showInquiryResult(String raw) {
        LinearLayout b = col();
        String txt = raw == null ? "" : raw;
        if (txt.length() > 4000) txt = txt.substring(0, 4000);
        TextView tvv = tv(txt.length() == 0 ? "پاسخی دریافت نشد" : txt, 12, TEXT, false);
        tvv.setPadding(dp(10), dp(10), dp(10), dp(10));
        tvv.setBackground(rd(FIELD_BG, 12, LINE));
        ScrollView sv = new ScrollView(this);
        sv.addView(tvv);
        b.addView(sv, new LinearLayout.LayoutParams(MATCH, dp(300)));
        sheet("نتیجه استعلام چک", b);
    }

    void showInquirySettings() {
        LinearLayout b = col();
        final ArrayList<String> prov = toList("فینوتک (Finnotech)", "احرازینو (Ehrazino)");
        int sel = pf.getString("inquiry_provider", "finnotech").equals("ehrazino") ? 1 : 0;
        final Spinner sp = styledSpinner(prov, sel);
        final EditText key = field("کلید API", false, pf.getString("inquiry_key", ""));
        final EditText client = field("Client ID (فینوتک)", false, pf.getString("inquiry_client", ""));
        b.addView(labeled("سرویس‌دهنده", sp), mp(8));
        b.addView(labeled("کلید API", key), mp(8));
        b.addView(labeled("Client ID", client), mp(8));
        final Dialog d = sheet("تنظیمات استعلام چک", b);
        b.addView(btn("ذخیره", SAVE, new Runnable() {
            public void run() {
                pf.edit().putString("inquiry_provider", sp.getSelectedItemPosition() == 1 ? "ehrazino" : "finnotech")
                        .putString("inquiry_key", val(key))
                        .putString("inquiry_client", val(client)).apply();
                d.dismiss();
                toast("ذخیره شد");
            }
        }), mp(12));
    }

    // ============================================================
    // بخش ۷ : سوابق + حذف موقت + حذف خودکار + فیلتر
    // ============================================================

    String[] SOFT_TABLES = {"party", "product", "inv", "pay", "doc", "cheques", "bank", "staff", "reminder"};
    boolean softColsReady = false;

    void ensureSoftCols() {
        if (softColsReady) return;
        softColsReady = true;
        for (int i = 0; i < SOFT_TABLES.length; i++) {
            try { db.execSQL("ALTER TABLE " + SOFT_TABLES[i] + " ADD COLUMN deleted_at TEXT DEFAULT ''"); }
            catch (Exception ignored) { }
        }
    }

    void softDeleteRow(String table, String id, String descr) {
        ensureSoftCols();
        try {
            exec("UPDATE " + table + " SET deleted_at=? WHERE id=?", today(), id);
            ContentValues cv = new ContentValues();
            cv.put("ts", today());
            cv.put("kind", "delete");
            cv.put("descr", "حذف " + descr);
            cv.put("extra", table + "|" + id);
            db.insert("logs", null, cv);
            toast("به سطل حذف منتقل شد");
        } catch (Exception e) { toast("خطا در حذف"); }
    }

    void restoreRow(String table, String id, String descr) {
        ensureSoftCols();
        try {
            exec("UPDATE " + table + " SET deleted_at='' WHERE id=?", id);
            logAction("بازیابی " + descr);
            toast("بازیابی شد");
        } catch (Exception e) { toast("خطا در بازیابی"); }
    }

    void autoPurgeTrash() {
        ensureSoftCols();
        int days = pf.getInt("trash_days", 0);
        if (days <= 0) return;
        String limit = dayStr(dayNum(today()) - days);
        for (int i = 0; i < SOFT_TABLES.length; i++) {
            try { exec("DELETE FROM " + SOFT_TABLES[i] + " WHERE deleted_at<>'' AND deleted_at < ?", limit); }
            catch (Exception ignored) { }
        }
    }

    void trashSheet() {
        ensureSoftCols();
        LinearLayout b = col();
        int total = 0;
        for (int i = 0; i < SOFT_TABLES.length; i++) {
            ArrayList<String[]> list;
            try { list = rows("SELECT id FROM " + SOFT_TABLES[i] + " WHERE deleted_at<>''"); }
            catch (Exception e) { continue; }
            for (final String[] r : list) {
                total++;
                LinearLayout c = row();
                c.setPadding(dp(10), dp(8), dp(10), dp(8));
                c.setBackground(rd(FIELD_BG, 10, LINE));
                c.addView(tv(softTableName(SOFT_TABLES[i]) + " #" + fa(r[0]), 12, TEXT, true),
                        new LinearLayout.LayoutParams(0, WRAP, 1f));
                TextView rb = tv("بازیابی", 12, GREEN, true);
                final String tb = SOFT_TABLES[i];
                final String rid = r[0];
                click(rb, new Runnable() { public void run() { restoreRow(tb, rid, softTableName(tb)); } });
                c.addView(rb);
                b.addView(c, mp(4));
            }
        }
        if (total == 0) b.addView(empty("مورد حذف‌شده‌ای وجود ندارد"));
        sheet("موارد حذف‌شده", b);
    }

    String softTableName(String t) {
        if (t.equals("party")) return "طرف حساب";
        if (t.equals("product")) return "کالا";
        if (t.equals("inv")) return "فاکتور";
        if (t.equals("pay")) return "دریافت/پرداخت";
        if (t.equals("doc")) return "سند";
        if (t.equals("cheques")) return "چک";
        if (t.equals("bank")) return "بانک";
        if (t.equals("staff")) return "پرسنل";
        if (t.equals("reminder")) return "یادآوری";
        return t;
    }

    void showLogsV2() {
        ensureSoftCols();
        autoPurgeTrash();
        LinearLayout b = begin("سوابق", true);

        final EditText search = field("جستجو در سوابق...", false, "");
        b.addView(search, mp(6));

        final String[] filters = {"همه", "ثبت", "ویرایش", "حذف", "بازیابی", "ورود به بخش"};
        final int[] cur = {0};
        LinearLayout fr = row();
        for (int i = 0; i < filters.length; i++) {
            final int idx = i;
            TextView c = chip(filters[i], cur[0] == i, new Runnable() { public void run() { cur[0] = idx; render(); } });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(WRAP, WRAP);
            lp.setMargins(dp(3), dp(2), dp(3), dp(2));
            fr.addView(c, lp);
        }
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.addView(fr);
        b.addView(hs, mp(6));

        LinearLayout actions = row();
        TextView trashBtn = tv("موارد حذف‌شده", 12, BLUE, true);
        click(trashBtn, new Runnable() { public void run() { trashSheet(); } });
        actions.addView(trashBtn, new LinearLayout.LayoutParams(0, WRAP, 1f));

        final int curDays = pf.getInt("trash_days", 0);
        TextView autoBtn = tv("حذف خودکار: " + (curDays == 0 ? "خاموش" : fa(String.valueOf(curDays)) + " روز"), 12, TEAL, true);
        click(autoBtn, new Runnable() { public void run() { autoDeleteSheet(); } });
        actions.addView(autoBtn);
        b.addView(actions, mp(8));

        ArrayList<String[]> list = rows("SELECT id,ts,kind,descr,extra FROM logs ORDER BY id DESC LIMIT 400");
        if (list.size() == 0) b.addView(empty("سابقه‌ای ثبت نشده است"));
        for (final String[] r : list) {
            if (cur[0] > 0 && !r[3].contains(filters[cur[0]])) continue;
            if (val(search).length() > 0 && !r[3].contains(val(search)) && !r[1].contains(val(search))) continue;
            LinearLayout card = row();
            card.setPadding(dp(12), dp(10), dp(12), dp(10));
            card.setBackground(rd(CARD_BG, 14, LINE));
            LinearLayout t = col();
            t.addView(tv(r[3], 13, TEXT, true));
            t.addView(tv(fa(r[1]), 11, MUTED, false), mp(2));
            card.addView(t, new LinearLayout.LayoutParams(0, WRAP, 1f));
            if (r[2].equals("delete")) {
                TextView restore = ctr(tv("بازیابی", 12, GREEN, true));
                click(restore, new Runnable() {
                    public void run() {
                        try {
                            exec(r[4]);
                            logAction("بازیابی: " + r[3]);
                            toast("بازیابی شد");
                            render();
                        } catch (Exception e) { toast("امکان بازیابی نیست"); }
                    }
                });
                card.addView(restore);
            }
            b.addView(card, mp(6));
        }
        end();
    }

    void autoDeleteSheet() {
        LinearLayout b = col();
        final int[] days = {0, 2, 4, 6, 8};
        final String[] names = {"خاموش", "۲ روز", "۴ روز", "۶ روز", "۸ روز"};
        for (int i = 0; i < days.length; i++) {
            final int d = days[i];
            b.addView(btn(names[i], pf.getInt("trash_days", 0) == d ? TEAL : NAVY2, new Runnable() {
                public void run() {
                    pf.edit().putInt("trash_days", d).apply();
                    autoPurgeTrash();
                    toast("تنظیم شد");
                    render();
                }
            }), mp(6));
        }
        sheet("حذف خودکار اطلاعات حذف‌شده", b);
    }

    // ============================================================
    // بخش ۸ : خروجی اکسل (xlsx) + پشتیبان‌گیری
    // ============================================================

    void exportExcel(String fileName, String[] headers, ArrayList<String[]> data) {
        try {
            File dir = getExternalFilesDir(null);
            File f = new File(dir, fileName + ".xlsx");
            java.util.zip.ZipOutputStream zos = new java.util.zip.ZipOutputStream(new FileOutputStream(f));

            StringBuilder sheet = new StringBuilder();
            sheet.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
            sheet.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><sheetData>");
            sheet.append(rowXml(1, headers));
            for (int i = 0; i < data.size(); i++) sheet.append(rowXml(i + 2, data.get(i)));
            sheet.append("</sheetData></worksheet>");

            zipPut(zos, "[Content_Types].xml",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                    "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">" +
                    "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>" +
                    "<Default Extension=\"xml\" ContentType=\"application/xml\"/>" +
                    "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>" +
                    "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>" +
                    "</Types>");
            zipPut(zos, "_rels/.rels",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                    "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
                    "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>" +
                    "</Relationships>");
            zipPut(zos, "xl/workbook.xml",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                    "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" " +
                    "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">" +
                    "<sheets><sheet name=\"Sheet1\" sheetId=\"1\" r:id=\"rId1\"/></sheets></workbook>");
            zipPut(zos, "xl/_rels/workbook.xml.rels",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                    "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
                    "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>" +
                    "</Relationships>");
            zipPut(zos, "xl/worksheets/sheet1.xml", sheet.toString());
            zos.close();

            toast("فایل اکسل ذخیره شد: " + f.getName());
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            share.putExtra(Intent.EXTRA_STREAM, Uri.fromFile(f));
            startActivity(Intent.createChooser(share, "اشتراک فایل اکسل"));
        } catch (Exception e) { toast("خطا در ساخت اکسل"); }
    }

    String rowXml(int r, String[] cells) {
        StringBuilder sb = new StringBuilder();
        sb.append("<row r=\"").append(r).append("\">");
        for (int c = 0; c < cells.length; c++) {
            String v = cells[c] == null ? "" : cells[c].replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
            sb.append("<c r=\"").append((char) ('A' + (c % 26))).append(r)
                    .append("\" t=\"inlineStr\"><is><t>").append(v).append("</t></is></c>");
        }
        sb.append("</row>");
        return sb.toString();
    }

    void zipPut(java.util.zip.ZipOutputStream zos, String name, String content) throws Exception {
        zos.putNextEntry(new java.util.zip.ZipEntry(name));
        zos.write(content.getBytes("UTF-8"));
        zos.closeEntry();
    }

    void excelMenu() {
        LinearLayout b = col();
        b.addView(btn("فاکتورهای فروش", BLUE, new Runnable() { public void run() { excelSection("invoices_sale"); } }), mp(6));
        b.addView(btn("فاکتورهای خرید", NAVY2, new Runnable() { public void run() { excelSection("invoices_purchase"); } }), mp(6));
        b.addView(btn("چک‌ها", TEAL, new Runnable() { public void run() { excelSection("cheques"); } }), mp(6));
        b.addView(btn("دریافت‌ها و پرداخت‌ها", GREEN, new Runnable() { public void run() { excelSection("pays"); } }), mp(6));
        b.addView(btn("مشتریان (با مانده)", SAVE, new Runnable() { public void run() { excelSection("parties"); } }), mp(6));
        b.addView(btn("کالاها (با موجودی)", 0xFF6D28D9, new Runnable() { public void run() { excelSection("products"); } }), mp(6));
        b.addView(btn("سوابق", MUTED, new Runnable() { public void run() { excelSection("logs"); } }), mp(6));
        sheet("خروجی اکسل", b);
    }

    void excelSection(String sec) {
        if (sec.equals("invoices_sale") || sec.equals("invoices_purchase")) {
            String type = sec.equals("invoices_sale") ? "sale" : "purchase";
            ArrayList<String[]> d = new ArrayList<String[]>();
            for (String[] r : rows("SELECT i.num,i.date,COALESCE(p.name,'-'),IFNULL(i.total,0),IFNULL(i.note,'') " +
                    "FROM inv i LEFT JOIN party p ON p.id=i.party WHERE i.type=? ORDER BY i.id DESC", type))
                d.add(new String[]{r[0], r[1], r[2], r[3], r[4]});
            exportExcel(sec, new String[]{"شماره فاکتور", "تاریخ", "طرف حساب", "مبلغ", "توضیحات"}, d);
        } else if (sec.equals("cheques")) {
            ArrayList<String[]> d = new ArrayList<String[]>();
            for (String[] r : rows("SELECT chq_no,bank,IFNULL(branch,''),IFNULL(serial,''),IFNULL(sayad,''),IFNULL(amount,0),IFNULL(due_date,''),IFNULL(status,0) FROM cheques ORDER BY id DESC"))
                d.add(new String[]{r[0], r[1], r[2], r[3], r[4], r[5], r[6], chqStatusTxt((int) parseD(r[7]))});
            exportExcel("cheques", new String[]{"شماره چک", "بانک", "کد شعبه", "سریال", "صیادی", "مبلغ", "سررسید", "وضعیت"}, d);
        } else if (sec.equals("pays")) {
            ArrayList<String[]> d = new ArrayList<String[]>();
            for (String[] r : rows("SELECT type,date,COALESCE(p.name,'-'),IFNULL(amount,0),IFNULL(note,'') " +
                    "FROM pay x LEFT JOIN party p ON p.id=x.party ORDER BY x.id DESC"))
                d.add(new String[]{r[0].equals("receive") ? "دریافت" : "پرداخت", r[1], r[2], r[3], r[4]});
            exportExcel("pays", new String[]{"نوع", "تاریخ", "طرف حساب", "مبلغ", "توضیحات"}, d);
        } else if (sec.equals("parties")) {
            ArrayList<String[]> d = new ArrayList<String[]>();
            for (String[] r : rows("SELECT id,name,IFNULL(phone,'') FROM party ORDER BY name"))
                d.add(new String[]{r[1], r[2], money(balance(r[0]))});
            exportExcel("parties", new String[]{"نام", "تلفن", "مانده (ریال)"}, d);
        } else if (sec.equals("products")) {
            ArrayList<String[]> d = new ArrayList<String[]>();
            for (String[] r : rows("SELECT name,IFNULL(code,''),IFNULL(price,0),IFNULL(stock0,0) FROM product ORDER BY name"))
                d.add(new String[]{r[0], r[1], r[2], r[3]});
            exportExcel("products", new String[]{"نام کالا", "کد", "قیمت", "موجودی اولیه"}, d);
        } else {
            ArrayList<String[]> d = new ArrayList<String[]>();
            for (String[] r : rows("SELECT ts,descr FROM logs ORDER BY id DESC LIMIT 500"))
                d.add(new String[]{r[0], r[1]});
            exportExcel("logs", new String[]{"تاریخ", "شرح"}, d);
        }
    }

    // ============================================================
    // بخش ۹ : تم فاکتور، اعلان هوشمند، سود و زیان ماهانه، رتبه‌بندی
    // ============================================================

    final int[] INV_THEME_ACCENTS = {
            0xFF132340, 0xFF1E3A5F, 0xFFB8860B, 0xFF16A34A, 0xFF0EA5E9, 0xFF6D28D9,
            0xFFDC2626, 0xFF0891B2, 0xFFEA580C, 0xFF4F46E5, 0xFF059669, 0xFF64748B
    };
    final String[] INV_THEME_NAMES = {
            "پیش‌فرض", "تراز", "سرمایه", "آرام", "رشد", "ارزش",
            "امید", "تمرکز", "انرژی", "آغاز", "افق", "ساده"
    };

    int invAccent() {
        int idx = pf.getInt("inv_theme", 0);
        if (idx < 0 || idx >= INV_THEME_ACCENTS.length) idx = 0;
        return INV_THEME_ACCENTS[idx];
    }

    void invThemeSheet() {
        LinearLayout b = col();
        for (int i = 0; i < INV_THEME_NAMES.length; i++) {
            final int idx = i;
            LinearLayout r = row();
            r.setPadding(dp(12), dp(10), dp(12), dp(10));
            r.setBackground(rd(pf.getInt("inv_theme", 0) == i ? lighten(INV_THEME_ACCENTS[i], 0.85f) : FIELD_BG, 12, LINE));
            View sw = new View(this);
            sw.setBackground(rd(INV_THEME_ACCENTS[i], 8));
            r.addView(sw, new LinearLayout.LayoutParams(dp(22), dp(22)));
            TextView t = tv(INV_THEME_NAMES[i], 13, TEXT, true);
            t.setPadding(dp(10), 0, 0, 0);
            r.addView(t, new LinearLayout.LayoutParams(0, WRAP, 1f));
            click(r, new Runnable() {
                public void run() {
                    pf.edit().putInt("inv_theme", idx).apply();
                    toast("تم فاکتور: " + INV_THEME_NAMES[idx]);
                    render();
                }
            });
            b.addView(r, mp(6));
        }
        sheet("رنگ فاکتور", b);
    }

    void plV2() {
        final int[] offset = {0};
        LinearLayout b = begin("سود و زیان", true);

        final int[][] monthRange = monthRange(offset[0]);
        double sales = invT("sale", null) - invT("sale_return", null);
        double purchases = invT("purchase", null) - invT("purchase_return", null);
        double cost = expenses();
        double result = sales - purchases - cost;
        b.addView(statCard("فروش ماه", money(sales) + " ریال", GREEN), mp(8));
        b.addView(statCard("خرید ماه", money(purchases) + " ریال", RED), mp(8));
        b.addView(statCard("هزینه‌های ماه", money(cost) + " ریال", RED), mp(8));
        b.addView(statCard(result >= 0 ? "سود ماه" : "زیان ماه", money(Math.abs(result)) + " ریال", result >= 0 ? GREEN : RED), mp(8));

        b.addView(sectionTitle("نمودار مقایسه‌ای ماه"));
        BarChartView chart = new BarChartView(this);
        chart.values = new double[]{sales, purchases, cost, Math.abs(result)};
        chart.labels = new String[]{"فروش", "خرید", "هزینه", "سود/زیان"};
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(MATCH, dp(190));
        clp.topMargin = dp(10);
        b.addView(chart, clp);

        b.addView(sectionTitle("مشتریان بیشترین خرید"));
        ArrayList<String[]> topCust = rows("SELECT COALESCE(p.name,'-'),IFNULL(SUM(i.total),0) FROM inv i " +
                "LEFT JOIN party p ON p.id=i.party WHERE i.type='sale' GROUP BY i.party ORDER BY 2 DESC LIMIT 5");
        BarChartView cc = new BarChartView(this);
        cc.values = new double[topCust.size()];
        cc.labels = new String[topCust.size()];
        for (int i = 0; i < topCust.size(); i++) {
            cc.values[i] = parseD(topCust.get(i)[1]);
            cc.labels[i] = topCust.get(i)[0];
        }
        if (topCust.size() > 0) b.addView(cc, new LinearLayout.LayoutParams(MATCH, dp(180)));

        b.addView(sectionTitle("کالاهای پرفروش"));
        ArrayList<String[]> topProd = rows("SELECT COALESCE(it.name,'-'),IFNULL(SUM(it.qty),0) FROM item it " +
                "JOIN inv i ON i.id=it.inv WHERE i.type='sale' GROUP BY it.name ORDER BY 2 DESC LIMIT 5");
        BarChartView pc = new BarChartView(this);
        pc.values = new double[topProd.size()];
        pc.labels = new String[topProd.size()];
        for (int i = 0; i < topProd.size(); i++) {
            pc.values[i] = parseD(topProd.get(i)[1]);
            pc.labels[i] = topProd.get(i)[0];
        }
        if (topProd.size() > 0) b.addView(pc, new LinearLayout.LayoutParams(MATCH, dp(180)));

        end();
    }

    int[][] monthRange(int back) {
        int[][] r = new int[2][3];
        Calendar c = Calendar.getInstance();
        c.add(Calendar.MONTH, -back);
        int y = c.get(Calendar.YEAR), m = c.get(Calendar.MONTH) + 1;
        r[0][0] = y; r[0][1] = m;
        return r;
    }

    void custRanking() {
        LinearLayout b = begin("رتبه‌بندی مشتریان", true);
        ArrayList<String[]> list = rows("SELECT p.id,p.name,IFNULL(SUM(i.total),0) AS t FROM party p " +
                "LEFT JOIN inv i ON i.party=p.id AND i.type='sale' GROUP BY p.id ORDER BY t DESC LIMIT 20");
        String[] medals = {"🥇", "🥈", "🥉"};
        for (int i = 0; i < list.size(); i++) {
            String[] r = list.get(i);
            String rank = i < 3 ? medals[i] : fa(String.valueOf(i + 1));
            LinearLayout c = row();
            c.setPadding(dp(12), dp(10), dp(12), dp(10));
            c.setBackground(rd(i == 0 ? 0xFFFFF7E0 : CARD_BG, 14, LINE));
            c.addView(tv(rank, 16, i == 0 ? SAVE : MUTED, true), new LinearLayout.LayoutParams(dp(34), WRAP));
            LinearLayout t = col();
            t.addView(tv(r[1], 13, TEXT, true));
            t.addView(tv("گردش فروش: " + money(parseD(r[2])) + " ریال", 11, MUTED, false), mp(2));
            c.addView(t, new LinearLayout.LayoutParams(0, WRAP, 1f));
            b.addView(c, mp(6));
        }
        if (list.size() == 0) b.addView(empty("مشتری‌ای ثبت نشده است"));
        end();
    }

    void debtorAlerts(LinearLayout b) {
        b.addView(sectionTitle("مشتریان بدهکار بدون فعالیت (بیش از ۱۰ روز)"));
        ArrayList<String[]> list = rows("SELECT p.id,p.name,IFNULL(p.debit0,0)-IFNULL(p.credit0,0) FROM party p");
        int cnt = 0;
        for (final String[] r : list) {
            double bal = balance(r[0]);
            if (bal <= 0) continue;
            String lastAct = "";
            ArrayList<String[]> la = rows("SELECT MAX(d) FROM (" +
                    "SELECT MAX(date) AS d FROM inv WHERE party=? UNION ALL SELECT MAX(date) AS d FROM pay WHERE party=?)", r[0], r[0]);
            if (la.size() > 0 && la.get(0)[0] != null) lastAct = la.get(0)[0];
            int daysIdle = lastAct.length() == 0 ? 999 : dayNum(today()) - dayNum(lastAct);
            if (daysIdle < 10) continue;
            cnt++;
            b.addView(itemCard(r[1], fa(String.valueOf(daysIdle)) + " روز بدون فعالیت | بدهی: " + money(bal) + " ریال", "صورت‌حساب", BLUE, new Runnable() {
                public void run() { fv[2] = r[0]; show("stmt"); }
            }), mp(6));
        }
        if (cnt == 0) b.addView(empty("مشتری بدهکار بدون فعالیتی نیست"));
    }

} // پایان کلاس MainActivity
