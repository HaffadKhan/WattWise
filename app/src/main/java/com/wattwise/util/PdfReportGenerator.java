package com.wattwise.util;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;

import com.wattwise.model.Appliance;
import com.wattwise.model.BillSummary;
import com.wattwise.model.MeterReading;
import com.wattwise.model.Tariff;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Generates an A4 one-page monthly electricity report as a PDF using PdfDocument.
 */
public class PdfReportGenerator {

    // A4 size in points (72 dpi)
    private static final int PAGE_WIDTH = 595;
    private static final int PAGE_HEIGHT = 842;

    public File generate(Context context, String userName, String city, String meterNo,
                         String monthLabel, double unitsUsed, BillSummary bill,
                         double prevMonthUnits, List<MeterReading> monthReadings,
                         List<Appliance> appliances, List<String> savingTips) throws IOException {

        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo =
                new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);

        Canvas canvas = page.getCanvas();

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.BLACK);

        int y = 40;

        // Header
        paint.setTextSize(20);
        paint.setFakeBoldText(true);
        canvas.drawText("WattWise", 30, y, paint);
        paint.setTextSize(11);
        paint.setFakeBoldText(false);
        canvas.drawText("Monthly electricity report", 30, y + 16, paint);

        String generatedDate = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US)
                .format(new Date());
        paint.setTextSize(9);
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(monthLabel + " | Generated: " + generatedDate, PAGE_WIDTH - 30, y, paint);
        paint.setTextAlign(Paint.Align.LEFT);

        y += 40;

        // User info
        paint.setTextSize(10);
        canvas.drawText("User: " + userName + "  |  City: " + city + "  |  Meter: " + meterNo,
                30, y, paint);
        y += 8;

        // Divider
        paint.setColor(Color.LTGRAY);
        canvas.drawLine(30, y, PAGE_WIDTH - 30, y, paint);
        paint.setColor(Color.BLACK);
        y += 24;

        // Summary boxes
        int boxWidth = 165;
        int boxHeight = 55;
        int gap = 15;
        int boxX = 30;

        drawSummaryBox(canvas, paint, boxX, y, boxWidth, boxHeight, "Units used",
                String.format(Locale.US, "%.0f kWh", unitsUsed));
        boxX += boxWidth + gap;
        drawSummaryBox(canvas, paint, boxX, y, boxWidth, boxHeight, "Estimated bill",
                String.format(Locale.US, "Rs %,.0f", bill.getPayableAmount()));
        boxX += boxWidth + gap;

        double diffPct = prevMonthUnits > 0
                ? ((unitsUsed - prevMonthUnits) / prevMonthUnits) * 100.0 : 0;
        drawSummaryBox(canvas, paint, boxX, y, boxWidth, boxHeight, "vs last month",
                String.format(Locale.US, "%+.1f%%", diffPct));

        y += boxHeight + 24;

        // Daily consumption bar chart
        paint.setTextSize(11);
        paint.setFakeBoldText(true);
        canvas.drawText("Daily consumption", 30, y, paint);
        paint.setFakeBoldText(false);
        y += 8;

        int chartHeight = 100;
        int chartWidth = PAGE_WIDTH - 60;
        int chartBottom = y + chartHeight;

        if (monthReadings != null && !monthReadings.isEmpty()) {
            double maxUnits = 1;
            for (MeterReading r : monthReadings) {
                if (r.getUnitsSinceLast() > maxUnits) maxUnits = r.getUnitsSinceLast();
            }

            int barCount = monthReadings.size();
            int barWidth = Math.max(2, chartWidth / Math.max(barCount, 1) - 2);

            for (int i = 0; i < barCount; i++) {
                double u = monthReadings.get(i).getUnitsSinceLast();
                int barHeight = (int) ((u / maxUnits) * (chartHeight - 10));
                int left = 30 + i * (barWidth + 2);
                paint.setColor(Color.parseColor("#4A90E2"));
                canvas.drawRect(left, chartBottom - barHeight, left + barWidth, chartBottom, paint);
            }
        }
        paint.setColor(Color.LTGRAY);
        canvas.drawLine(30, chartBottom, PAGE_WIDTH - 30, chartBottom, paint);
        paint.setColor(Color.BLACK);

        y = chartBottom + 24;

        // Two-column section: Bill breakdown + Top appliances
        int colWidth = (PAGE_WIDTH - 60 - 20) / 2;
        int leftX = 30;
        int rightX = 30 + colWidth + 20;

        paint.setTextSize(11);
        paint.setFakeBoldText(true);
        canvas.drawText("Bill breakdown", leftX, y, paint);
        canvas.drawText("Top appliances", rightX, y, paint);
        paint.setFakeBoldText(false);

        int rowY = y + 18;
        paint.setTextSize(9);

        // Bill breakdown rows
        drawRow(canvas, paint, leftX, rowY, colWidth, "Fixed",
                String.format(Locale.US, "%.2f", bill.getFixedCharges()));
        rowY += 14;
        drawRow(canvas, paint, leftX, rowY, colWidth, "Energy",
                String.format(Locale.US, "%.2f", bill.getEnergyCharges()));
        rowY += 14;
        drawRow(canvas, paint, leftX, rowY, colWidth, "Quarterly adj.",
                String.format(Locale.US, "%.2f", bill.getUqaCharges()));
        rowY += 14;
        drawRow(canvas, paint, leftX, rowY, colWidth, "FCA",
                String.format(Locale.US, "%.2f", bill.getFcaCharges()));
        rowY += 14;
        drawRow(canvas, paint, leftX, rowY, colWidth, "PHL surcharge",
                String.format(Locale.US, "%.2f", bill.getPhlCharges()));
        rowY += 14;
        drawRow(canvas, paint, leftX, rowY, colWidth, "Duty",
                String.format(Locale.US, "%.2f", bill.getDuty()));
        rowY += 14;
        drawRow(canvas, paint, leftX, rowY, colWidth, "Sales tax",
                String.format(Locale.US, "%.2f", bill.getSalesTax()));
        rowY += 14;
        drawRow(canvas, paint, leftX, rowY, colWidth, "MUCT",
                String.format(Locale.US, "%.2f", bill.getMuct()));

        // Top appliances rows
        int appY = y + 18;
        if (appliances != null) {
            int count = Math.min(appliances.size(), 7);
            for (int i = 0; i < count; i++) {
                Appliance a = appliances.get(i);
                drawRow(canvas, paint, rightX, appY, colWidth,
                        a.getName(),
                        String.format(Locale.US, "%.0f kWh", a.getMonthlyKwh()));
                appY += 14;
            }
        }

        // Green saving tips strip
        int stripY = Math.max(rowY, appY) + 20;
        paint.setColor(Color.parseColor("#E8F5D0"));
        canvas.drawRect(30, stripY, PAGE_WIDTH - 30, stripY + 32, paint);
        paint.setColor(Color.parseColor("#2E5A10"));
        paint.setTextSize(9);
        String tipText = (savingTips != null && !savingTips.isEmpty())
                ? "Saving tip: " + savingTips.get(0)
                : "Saving tip: Track daily usage and stay below the next slab.";
        canvas.drawText(tipText, 38, stripY + 20, paint);

        // Footer
        paint.setColor(Color.GRAY);
        paint.setTextSize(8);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Estimates only. Your official bill may differ. Page 1 of 1",
                PAGE_WIDTH / 2f, PAGE_HEIGHT - 20, paint);
        paint.setTextAlign(Paint.Align.LEFT);

        document.finishPage(page);

        // Save file to external-files/reports
        File dir = new File(context.getExternalFilesDir(null), "reports");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String fileName = "WattWise_report_" + new SimpleDateFormat("yyyyMMdd_HHmm", Locale.US)
                .format(new Date()) + ".pdf";
        File file = new File(dir, fileName);

        FileOutputStream fos = new FileOutputStream(file);
        document.writeTo(fos);
        fos.close();
        document.close();

        return file;
    }

    private void drawSummaryBox(Canvas canvas, Paint paint, int x, int y,
                                int width, int height, String label, String value) {
        paint.setColor(Color.parseColor("#F0F0F0"));
        canvas.drawRect(x, y, x + width, y + height, paint);
        paint.setColor(Color.DKGRAY);
        paint.setTextSize(9);
        canvas.drawText(label, x + 10, y + 18, paint);
        paint.setColor(Color.BLACK);
        paint.setTextSize(14);
        paint.setFakeBoldText(true);
        canvas.drawText(value, x + 10, y + 40, paint);
        paint.setFakeBoldText(false);
    }

    private void drawRow(Canvas canvas, Paint paint, int x, int y,
                         int width, String label, String value) {
        canvas.drawText(label, x, y, paint);
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(value, x + width, y, paint);
        paint.setTextAlign(Paint.Align.LEFT);
    }
}