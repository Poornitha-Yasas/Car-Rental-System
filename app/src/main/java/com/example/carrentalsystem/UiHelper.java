package com.example.carrentalsystem;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public final class UiHelper {

    public static final String DATE_PATTERN = "yyyy-MM-dd";

    private UiHelper() {
    }

    public static void bindBackButton(final Activity activity) {
        if (activity == null) {
            return;
        }
        View back = activity.findViewById(R.id.backBtn);
        if (back != null) {
            back.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    activity.finish();
                }
            });
        }
    }

    public static String safe(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }

    public static String formatPrice(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "Price on request";
        }
        String trimmed = raw.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.contains("rs") || lower.contains("lkr") || trimmed.contains("$")) {
            return trimmed;
        }
        return "Rs. " + trimmed;
    }

    public static boolean isPositiveNumber(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        try {
            return Double.parseDouble(raw.trim()) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static long calculateDaysBetween(String startDateStr, String endDateStr) {
        if (startDateStr == null || endDateStr == null) {
            return -1;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_PATTERN, Locale.US);
        sdf.setLenient(false);
        try {
            Date start = sdf.parse(startDateStr.trim());
            Date end = sdf.parse(endDateStr.trim());
            if (start == null || end == null) {
                return -1;
            }
            long diffMs = end.getTime() - start.getTime();
            if (diffMs < 0) {
                return -1;
            }
            long days = TimeUnit.MILLISECONDS.toDays(diffMs);
            return Math.max(1, days);
        } catch (ParseException e) {
            return -1;
        }
    }

    public static boolean isDateRangeValid(String startDateStr, String endDateStr) {
        if (startDateStr == null || endDateStr == null) {
            return false;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_PATTERN, Locale.US);
        sdf.setLenient(false);
        try {
            Date start = sdf.parse(startDateStr.trim());
            Date end = sdf.parse(endDateStr.trim());
            if (start == null || end == null) {
                return true;
            }
            return end.getTime() >= start.getTime();
        } catch (ParseException e) {
            // Allow legacy non-ISO date strings already stored in Firebase
            return true;
        }
    }

    public static void attachDatePicker(final Activity activity, final EditText target, final Runnable onDateSelected) {
        if (activity == null || target == null) {
            return;
        }
        target.setFocusable(false);
        target.setClickable(true);
        target.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (activity.isFinishing() || activity.isDestroyed()) {
                    return;
                }
                Calendar cal = Calendar.getInstance();
                String existing = target.getText().toString().trim();
                if (!existing.isEmpty()) {
                    SimpleDateFormat sdf = new SimpleDateFormat(DATE_PATTERN, Locale.US);
                    sdf.setLenient(false);
                    try {
                        Date parsed = sdf.parse(existing);
                        if (parsed != null) {
                            cal.setTime(parsed);
                        }
                    } catch (ParseException ignored) {
                        // Fall back to today
                    }
                }
                DatePickerDialog dialog = new DatePickerDialog(
                        activity,
                        new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                                String formatted = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                                target.setText(formatted);
                                target.setError(null);
                                if (onDateSelected != null) {
                                    onDateSelected.run();
                                }
                            }
                        },
                        cal.get(Calendar.YEAR),
                        cal.get(Calendar.MONTH),
                        cal.get(Calendar.DAY_OF_MONTH)
                );
                dialog.show();
            }
        });
    }
}
