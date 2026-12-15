package io.github.florinmuscalu.gui;

import android.graphics.Color;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.util.ArrayList;
import java.util.Calendar;

/**
 * Stacked bar chart of the last 7 days: green = correct answers, red = wrong answers.
 */
public final class DailyBarChart {
    public static final int DAYS = 7;
    private static final int GRAY = Color.rgb(155, 155, 155);

    private DailyBarChart() {
    }

    /**
     * @param correct correct answers per day, oldest first, today last. Length must be {@link #DAYS}.
     * @param wrong   wrong answers per day, same order and length.
     */
    public static void show(BarChart chart, float[] correct, float[] wrong) {
        if (correct.length != DAYS || wrong.length != DAYS)
            throw new IllegalArgumentException("DailyBarChart needs exactly " + DAYS + " values per series");

        chart.getDescription().setText("");
        Legend legend = chart.getLegend();
        legend.setEnabled(true);
        legend.setTextColor(GRAY);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTextSize(10f);
        xAxis.setDrawAxisLine(true);
        xAxis.setDrawGridLines(false);
        xAxis.setTextColor(GRAY);
        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                if (value == 0f) return chart.getContext().getString(R.string.gui_chart_today);
                Calendar cal = Calendar.getInstance();
                cal.add(Calendar.DATE, (int) value);
                return cal.get(Calendar.DAY_OF_MONTH) + " " + cal.getDisplayName(Calendar.MONTH, Calendar.SHORT,
                        chart.getContext().getResources().getConfiguration().getLocales().get(0));
            }
        });

        YAxis leftAxis = chart.getAxisLeft();
        leftAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.valueOf((int) value);
            }
        });
        leftAxis.setTextSize(10f);
        leftAxis.setDrawLabels(true);
        leftAxis.setDrawAxisLine(true);
        leftAxis.setDrawGridLines(true);
        leftAxis.setTextColor(GRAY);
        leftAxis.setSpaceBottom(0);
        leftAxis.setSpaceTop(0);
        leftAxis.setAxisMinimum(0f);

        chart.getAxisRight().setEnabled(false);

        ArrayList<BarEntry> entries = new ArrayList<>();
        for (int i = 0; i < DAYS; i++)
            entries.add(new BarEntry(i - (DAYS - 1), new float[]{correct[i], wrong[i]}));

        BarDataSet set = new BarDataSet(entries, "");
        set.setColors(Color.rgb(120, 200, 120), Color.rgb(214, 69, 111));
        set.setStackLabels(new String[]{
                chart.getContext().getString(R.string.gui_chart_correct),
                chart.getContext().getString(R.string.gui_chart_wrong)});
        set.setDrawValues(false);

        BarData data = new BarData(set);
        chart.setData(data);
        data.setBarWidth(0.7f);

        chart.setFitBars(true);
        chart.invalidate();
        chart.setScaleEnabled(false);
        chart.setDoubleTapToZoomEnabled(false);
        chart.setBackgroundResource(R.drawable.chart_card);
        chart.animateXY(500, 500);
        chart.setDrawBorders(false);
        chart.setDrawValueAboveBar(true);
    }
}
