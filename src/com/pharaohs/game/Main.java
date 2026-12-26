package com.pharaohs.game;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.view.MotionEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

public class Main extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.parseColor("#101820"));
        setContentView(new CalculatorView(this));
    }

    private static class CalculatorView extends View {
        private final String[] buttons = {
                "C", "±", "%", "÷",
                "7", "8", "9", "×",
                "4", "5", "6", "−",
                "1", "2", "3", "+",
                "0", ".", "⌫", "="
        };
        private final RectF[] buttonRects = new RectF[buttons.length];
        private final Paint backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint displayPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint expressionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint buttonPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint accentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private String display = "0";
        private String expression = "";
        private String firstNumber = "";
        private String pendingOperation = "";
        private boolean startNewNumber = true;

        public CalculatorView(Context context) {
            super(context);
            setFocusable(true);
            backgroundPaint.setColor(Color.parseColor("#101820"));
            displayPaint.setColor(Color.parseColor("#182531"));
            expressionPaint.setColor(Color.parseColor("#93A2AF"));
            buttonPaint.setColor(Color.parseColor("#243645"));
            accentPaint.setColor(Color.parseColor("#F59E0B"));
            textPaint.setColor(Color.WHITE);
            textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int width = getWidth();
            int height = getHeight();
            canvas.drawRect(0, 0, width, height, backgroundPaint);

            float margin = dp(20);
            float gap = dp(10);
            float displayHeight = Math.min(dp(210), height * 0.30f);
            RectF displayRect = new RectF(margin, dp(24), width - margin, displayHeight);
            canvas.drawRoundRect(displayRect, dp(24), dp(24), displayPaint);

            expressionPaint.setTextSize(dp(22));
            expressionPaint.setTextAlign(Paint.Align.RIGHT);
            canvas.drawText(expression, displayRect.right - dp(22), displayRect.top + dp(54), expressionPaint);

            textPaint.setTextSize(dp(52));
            textPaint.setTextAlign(Paint.Align.RIGHT);
            canvas.drawText(display, displayRect.right - dp(22), displayRect.bottom - dp(28), textPaint);

            float gridTop = displayHeight + dp(12);
            float gridHeight = height - gridTop - dp(20);
            float buttonWidth = (width - margin * 2 - gap * 3) / 4f;
            float buttonHeight = (gridHeight - gap * 4) / 5f;

            for (int i = 0; i < buttons.length; i++) {
                int row = i / 4;
                int col = i % 4;
                float left = margin + col * (buttonWidth + gap);
                float top = gridTop + row * (buttonHeight + gap);
                RectF rect = new RectF(left, top, left + buttonWidth, top + buttonHeight);
                buttonRects[i] = rect;

                String label = buttons[i];
                Paint paint = isAccent(label) ? accentPaint : buttonPaint;
                if (label.equals("C")) paint = PaintForUtility();
                canvas.drawRoundRect(rect, dp(18), dp(18), paint);

                textPaint.setTextSize(dp(25));
                textPaint.setTextAlign(Paint.Align.CENTER);
                canvas.drawText(label, rect.centerX(), rect.centerY() + dp(9), textPaint);
            }
        }

        private Paint PaintForUtility() {
            Paint paint = new Paint(accentPaint);
            paint.setAlpha(235);
            return paint;
        }

        private boolean isAccent(String label) {
            return label.equals("÷") || label.equals("×") || label.equals("−")
                    || label.equals("+") || label.equals("=");
        }

        private float dp(float value) {
            return value * getResources().getDisplayMetrics().density;
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getAction() != MotionEvent.ACTION_UP) return true;
            for (int i = 0; i < buttonRects.length; i++) {
                RectF rect = buttonRects[i];
                if (rect != null && rect.contains(event.getX(), event.getY())) {
                    press(buttons[i]);
                    invalidate();
                    performClick();
                    break;
                }
            }
            return true;
        }

        @Override
        public boolean performClick() {
            super.performClick();
            return true;
        }

        private void press(String button) {
            if (button.equals("C")) {
                display = "0";
                expression = "";
                firstNumber = "";
                pendingOperation = "";
                startNewNumber = true;
                return;
            }
            if (button.equals("⌫")) {
                if (startNewNumber) return;
                if (display.length() > 1) display = display.substring(0, display.length() - 1);
                else display = "0";
                return;
            }
            if (button.equals("±")) {
                if (!display.equals("0")) {
                    if (display.startsWith("-")) display = display.substring(1);
                    else display = "-" + display;
                }
                return;
            }
            if (button.equals("%")) {
                try {
                    BigDecimal value = new BigDecimal(display).divide(BigDecimal.valueOf(100));
                    display = format(value);
                    startNewNumber = true;
                } catch (Exception ignored) {
                    display = "خطأ";
                }
                return;
            }
            if (button.equals(".")) {
                if (startNewNumber) {
                    display = "0.";
                    startNewNumber = false;
                } else if (!display.contains(".")) {
                    display += ".";
                }
                return;
            }
            if (isDigit(button)) {
                if (startNewNumber || display.equals("خطأ")) {
                    display = button;
                    startNewNumber = false;
                } else if (display.equals("0")) {
                    display = button;
                } else if (display.replace("-", "").replace(".", "").length() < 12) {
                    display += button;
                }
                return;
            }
            if (button.equals("=")) {
                calculate();
                return;
            }
            chooseOperation(button);
        }

        private boolean isDigit(String value) {
            return value.length() == 1 && Character.isDigit(value.charAt(0));
        }

        private void chooseOperation(String operation) {
            if (!display.equals("خطأ")) {
                if (!pendingOperation.isEmpty() && !startNewNumber) calculate();
                firstNumber = display;
                pendingOperation = operation;
                expression = display + " " + operation;
                startNewNumber = true;
            }
        }

        private void calculate() {
            if (pendingOperation.isEmpty() || firstNumber.isEmpty()) return;
            try {
                BigDecimal a = new BigDecimal(firstNumber);
                BigDecimal b = new BigDecimal(display);
                BigDecimal result;

                if (pendingOperation.equals("+")) result = a.add(b);
                else if (pendingOperation.equals("−")) result = a.subtract(b);
                else if (pendingOperation.equals("×")) result = a.multiply(b);
                else if (pendingOperation.equals("÷")) {
                    if (b.compareTo(BigDecimal.ZERO) == 0) throw new ArithmeticException();
                    result = a.divide(b, 10, RoundingMode.HALF_UP).stripTrailingZeros();
                } else result = b;

                expression = firstNumber + " " + pendingOperation + " " + display + " =";
                display = format(result);
            } catch (Exception ignored) {
                display = "خطأ";
                expression = "لا يمكن القسمة على صفر";
            }
            firstNumber = "";
            pendingOperation = "";
            startNewNumber = true;
        }

        private String format(BigDecimal value) {
            if (value.compareTo(BigDecimal.ZERO) == 0) return "0";
            value = value.stripTrailingZeros();
            if (value.precision() > 12) value = value.round(new java.math.MathContext(12));
            String result = value.toPlainString();
            if (result.length() > 18) {
                return String.format(Locale.US, "%.8g", value.doubleValue());
            }
            return result;
        }
    }
}