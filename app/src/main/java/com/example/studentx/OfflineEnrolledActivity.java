package com.example.studentx;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class OfflineEnrolledActivity extends AppCompatActivity {

    private static final String TAG = "OfflineEnrolledActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details_enrolled_students_offline);


        // Link views
        TextView tvStudentName = findViewById(R.id.tvStudentName);
        TextView tvStudentEmail = findViewById(R.id.tvStudentEmail);
        TextView tvStudentPhone = findViewById(R.id.tvStudentPhone);
        TextView tvStudentCollege = findViewById(R.id.tvStudentCollege);
        TextView tvStudentRoll = findViewById(R.id.tvStudentRoll);

        TextView tvCourseId = findViewById(R.id.tvCourseId);
        TextView tvCourseTitle = findViewById(R.id.tvCourseTitle);
        TextView tvCourseDomain = findViewById(R.id.tvCourseDomain);
        TextView tvCourseDuration = findViewById(R.id.tvCourseDuration);
        TextView tvCoursePrice = findViewById(R.id.tvCoursePrice);

        TextView tvReceiptNo = findViewById(R.id.tvReceiptNo);
        TextView tvPaidAmount = findViewById(R.id.tvPaidAmount);
        TextView tvDueAmount = findViewById(R.id.tvDueAmount);
        TextView tvEnrollmentDate = findViewById(R.id.tvEnrollmentDate);
        Button btnShareReceipt = findViewById(R.id.btnShareReceipt);
        Button btnBackDashboard = findViewById(R.id.btnBackDashboard);
        Enrollment enrollment = (Enrollment) getIntent().getSerializableExtra("enrollment");

        tvStudentName.setText("Name: " + safe(enrollment != null ? enrollment.getStudentName() : getIntent().getStringExtra("studentName")));
        tvStudentEmail.setText("Email: " + safe(enrollment != null ? enrollment.getStudentEmail() : getIntent().getStringExtra("studentEmail")));
        tvStudentPhone.setText("Phone: " + safe(enrollment != null ? enrollment.getStudentPhone() : getIntent().getStringExtra("studentPhone")));
        tvStudentCollege.setText("College: " + safe(enrollment != null ? enrollment.getStudentCollege() : getIntent().getStringExtra("studentCollege")));
        tvStudentRoll.setText("Roll No: " + safe(enrollment != null ? enrollment.getStudentRoll() : getIntent().getStringExtra("studentRoll")));

        tvCourseId.setText("Course ID: " + safe(enrollment != null ? enrollment.getCourseId() : getIntent().getStringExtra("courseId")));
        tvCourseTitle.setText("Course Title: " + safe(enrollment != null ? enrollment.getCourseTitle() : getIntent().getStringExtra("courseTitle")));
        tvCourseDomain.setText("Domain: " + safe(enrollment != null ? enrollment.getCourseDomain() : getIntent().getStringExtra("courseDomain")));
        tvCourseDuration.setText("Duration: " + safe(enrollment != null ? enrollment.getCourseDuration() : getIntent().getStringExtra("courseDuration")));
        tvCoursePrice.setText("Price: " + formatCurrencyString(enrollment != null ? enrollment.getCoursePrice() : getIntent().getStringExtra("coursePrice")));

        tvReceiptNo.setText("Receipt No: " + safe(getIntent().getStringExtra("receiptNo")));
        tvPaidAmount.setText("Paid: " + formatCurrencyString(getIntent().getStringExtra("paidAmount")));
        tvDueAmount.setText("Due: " + formatCurrencyString(getIntent().getStringExtra("dueAmount")));

        String dateStr = enrollment != null ? enrollment.getEnrollmentDate() : getIntent().getStringExtra("enrollmentDate");
        long timestamp = parseDateToMillis(dateStr);
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        tvEnrollmentDate.setText("Enrollment Date: " + sdf.format(new Date(timestamp)));

        btnShareReceipt.setOnClickListener(v -> {
            File pdfFile = generatePdfFromXml();
            if (pdfFile != null) {
                shareReceipt(pdfFile); // ✅ use this, not sharePdf()
            } else {
                Toast.makeText(this, "Failed to generate receipt PDF", Toast.LENGTH_SHORT).show();
            }
        });


        btnBackDashboard.setOnClickListener(v -> finish());
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }

    private String extractFromEnrollment(Object enrollment, String... possibleMethodNames) {
        if (enrollment == null) return null;
        for (String methodName : possibleMethodNames) {
            try {
                Object val = enrollment.getClass().getMethod(methodName).invoke(enrollment);
                if (val != null) return String.valueOf(val);
            } catch (Exception ignored) {}
        }
        return null;
    }

    private File generatePdfFromXml() {
        try {
            LayoutInflater inflater = LayoutInflater.from(this);
            View receiptView = inflater.inflate(R.layout.activity_receipt, null);

            Enrollment enrollment = (Enrollment) getIntent().getSerializableExtra("enrollment");

            String receiptNo = getIntent().getStringExtra("receiptNo");
            String paidAmount = getIntent().getStringExtra("paidAmount");
            String dueAmount = getIntent().getStringExtra("dueAmount");

            if (enrollment != null) {
                if (receiptNo == null) receiptNo = extractFromEnrollment(enrollment,
                        "getReceiptNo", "getReceiptId", "getUniqueId", "getUniqueNo", "getId");
                if (paidAmount == null) paidAmount = extractFromEnrollment(enrollment,
                        "getPaidAmount", "getPaid", "getAmountPaid", "getPaidAmt");
                if (dueAmount == null) dueAmount = extractFromEnrollment(enrollment,
                        "getDueAmount", "getDue", "getPendingAmount", "getDueAmt");
            }

            if (receiptNo == null) receiptNo = "N/A";
            if (paidAmount == null) paidAmount = "0";
            if (dueAmount == null) dueAmount = "0";

            ((TextView) receiptView.findViewById(R.id.tvStudentName))
                    .setText("Name: " + safe(enrollment != null ? enrollment.getStudentName() : getIntent().getStringExtra("studentName")));
            ((TextView) receiptView.findViewById(R.id.tvStudentEmail))
                    .setText("Email: " + safe(enrollment != null ? enrollment.getStudentEmail() : getIntent().getStringExtra("studentEmail")));
            ((TextView) receiptView.findViewById(R.id.tvStudentPhone))
                    .setText("Phone: " + safe(enrollment != null ? enrollment.getStudentPhone() : getIntent().getStringExtra("studentPhone")));
            ((TextView) receiptView.findViewById(R.id.tvStudentCollege))
                    .setText("College: " + safe(enrollment != null ? enrollment.getStudentCollege() : getIntent().getStringExtra("studentCollege")));
            ((TextView) receiptView.findViewById(R.id.tvStudentRoll))
                    .setText("Roll No: " + safe(enrollment != null ? enrollment.getStudentRoll() : getIntent().getStringExtra("studentRoll")));

            ((TextView) receiptView.findViewById(R.id.tvCourseId))
                    .setText(safe(enrollment != null ? enrollment.getCourseId() : getIntent().getStringExtra("courseId")));
            ((TextView) receiptView.findViewById(R.id.tvCourseTitle))
                    .setText(safe(enrollment != null ? enrollment.getCourseTitle() : getIntent().getStringExtra("courseTitle")));
            ((TextView) receiptView.findViewById(R.id.tvCourseDomain))
                    .setText(safe(enrollment != null ? enrollment.getCourseDomain() : getIntent().getStringExtra("courseDomain")));
            ((TextView) receiptView.findViewById(R.id.tvCourseDuration))
                    .setText(safe(enrollment != null ? enrollment.getCourseDuration() : getIntent().getStringExtra("courseDuration")));
            ((TextView) receiptView.findViewById(R.id.tvCoursePrice))
                    .setText(safe(enrollment != null ? enrollment.getCoursePrice() : getIntent().getStringExtra("coursePrice")));

            ((TextView) receiptView.findViewById(R.id.tvReceiptNo)).setText(receiptNo);
            ((TextView) receiptView.findViewById(R.id.tvPaidAmount)).setText(formatCurrencyString(paidAmount));
            ((TextView) receiptView.findViewById(R.id.tvDueAmount)).setText(formatCurrencyString(dueAmount));

            String dateStr = enrollment != null ? enrollment.getEnrollmentDate() : getIntent().getStringExtra("enrollmentDate");
            long timestamp = parseDateToMillis(dateStr);
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            ((TextView) receiptView.findViewById(R.id.tvEnrollmentDate))
                    .setText(sdf.format(new Date(timestamp)));

            // High-res bitmap
            final int pageWidth = 2480;
            final int pageHeight = 3508;
            receiptView.measure(View.MeasureSpec.makeMeasureSpec(pageWidth, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            int contentWidth = receiptView.getMeasuredWidth();
            int contentHeight = receiptView.getMeasuredHeight();
            receiptView.layout(0, 0, contentWidth, contentHeight);

            Bitmap fullBitmap = Bitmap.createBitmap(contentWidth, contentHeight, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(fullBitmap);

            // Add shadow effect
            Paint shadowPaint = new Paint();
            shadowPaint.setShadowLayer(8, 5, 5, Color.GRAY);
            canvas.save();
            canvas.drawBitmap(fullBitmap, 0, 0, shadowPaint);
            canvas.restore();

            // Draw main content
            receiptView.draw(canvas);

            // Draw watermark
            Paint watermark = new Paint();
            watermark.setColor(Color.parseColor("#22CCCCCC"));
            watermark.setTextSize(120);
            watermark.setAntiAlias(true);
            watermark.setTextAlign(Paint.Align.CENTER);
            watermark.setStyle(Paint.Style.FILL);
            watermark.setShadowLayer(2, 2, 2, Color.DKGRAY);

            int centerX = fullBitmap.getWidth() / 2;
            int centerY = fullBitmap.getHeight() / 2;
            canvas.save();
            canvas.rotate(-45, centerX, centerY); // diagonal watermark
            canvas.drawText("ANSH INFOTECH", centerX, centerY, watermark);
            canvas.restore();

            // Create PDF pages
            PdfDocument document = new PdfDocument();
            int yPos = 0;
            int pageNumber = 1;
            while (yPos < fullBitmap.getHeight()) {
                int sliceHeight = Math.min(pageHeight, fullBitmap.getHeight() - yPos);
                PdfDocument.PageInfo pageInfo =
                        new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create();
                PdfDocument.Page page = document.startPage(pageInfo);
                Canvas pdfCanvas = page.getCanvas();

                pdfCanvas.drawBitmap(fullBitmap,
                        new android.graphics.Rect(0, yPos, contentWidth, yPos + sliceHeight),
                        new android.graphics.Rect(0, 0, pageWidth, sliceHeight), null);

                document.finishPage(page);
                yPos += sliceHeight;
                pageNumber++;
            }

            File outFile = new File(getCacheDir(), "EnrollmentReceipt_A4.pdf");
            FileOutputStream fos = new FileOutputStream(outFile);
            document.writeTo(fos);
            document.close();
            fos.close();
            fullBitmap.recycle();

            return outFile;

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error generating PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    private long parseDateToMillis(String dateStr) {
        if (dateStr == null) return System.currentTimeMillis();
        try { return Long.parseLong(dateStr); } catch (Exception e) {}
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date d = sdf.parse(dateStr);
            if (d != null) return d.getTime();
        } catch (Exception ignored) {}
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
            Date d = sdf.parse(dateStr);
            if (d != null) return d.getTime();
        } catch (Exception ignored) {}
        return System.currentTimeMillis();
    }

    private String formatCurrencyString(String amt) {
        if (amt == null) return "₹ 0";
        try {
            double v = Double.parseDouble(amt.replaceAll(",", ""));
            long rounded = Math.round(v);
            return "₹ " + rounded;
        } catch (Exception e) {
            return "₹ " + amt;
        }
    }

    private void sharePdf(File pdfFile) {
        try {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("application/pdf");
            intent.putExtra(Intent.EXTRA_STREAM,
                    androidx.core.content.FileProvider.getUriForFile(
                            this,
                            getPackageName() + ".fileprovider",
                            pdfFile
                    ));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Share Receipt via"));
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Unable to share PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }


    private void shareReceipt(File pdfFile) {
        // --- 1️⃣ Get student details ---
        Enrollment enrollment = (Enrollment) getIntent().getSerializableExtra("enrollment");
        String studentEmail = null;
        String studentPhone = null;

        if (enrollment != null) {
            studentEmail = enrollment.getStudentEmail();
            studentPhone = enrollment.getStudentPhone();
        }

        // If Enrollment object is null or missing data, use Intent extras
        if (studentEmail == null || studentEmail.isEmpty()) {
            studentEmail = getIntent().getStringExtra("studentEmail");
        }
        if (studentPhone == null || studentPhone.isEmpty()) {
            studentPhone = getIntent().getStringExtra("studentPhone");
        }

        // --- 2️⃣ Validate file existence ---
        if (pdfFile == null || !pdfFile.exists()) {
            Toast.makeText(this, "Receipt file not found!", Toast.LENGTH_SHORT).show();
            return;
        }

        Uri pdfUri = FileProvider.getUriForFile(
                this,
                getPackageName() + ".provider",
                pdfFile
        );

        // --- 3️⃣ Share via WhatsApp ---
        if (studentPhone != null && !studentPhone.isEmpty()) {
            try {
                String cleanNumber = studentPhone.replace("+", "").replace(" ", "");
                Intent whatsappIntent = new Intent(Intent.ACTION_SEND);
                whatsappIntent.setType("application/pdf");
                whatsappIntent.putExtra(Intent.EXTRA_STREAM, pdfUri);
                whatsappIntent.putExtra(Intent.EXTRA_TEXT, "Hello " + enrollment.getStudentName() +
                        ",\n\nHere’s your enrollment receipt from Ansh Infotech.");
                whatsappIntent.putExtra("jid", "91" + cleanNumber + "@s.whatsapp.net");
                whatsappIntent.setPackage("com.whatsapp");
                whatsappIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivity(whatsappIntent);
            } catch (Exception e) {
                Toast.makeText(this, "WhatsApp not installed or failed to send.", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "No valid phone number to send WhatsApp message.", Toast.LENGTH_SHORT).show();
        }

        // --- 4️⃣ Share via Gmail ---
        if (studentEmail != null && !studentEmail.isEmpty()) {
            try {
                Intent emailIntent = new Intent(Intent.ACTION_SEND);
                emailIntent.setType("application/pdf");
                emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{studentEmail});
                emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Ansh Infotech - Enrollment Receipt");
                emailIntent.putExtra(Intent.EXTRA_TEXT, "Hello " + enrollment.getStudentName() +
                        ",\n\nPlease find attached your enrollment receipt.\n\n- Ansh Infotech");
                emailIntent.putExtra(Intent.EXTRA_STREAM, pdfUri);
                emailIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                emailIntent.setPackage("com.google.android.gm");
                startActivity(emailIntent);
            } catch (Exception e) {
                Toast.makeText(this, "Gmail not installed or failed to send.", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "No email address found for this student.", Toast.LENGTH_SHORT).show();
        }
    }


}
