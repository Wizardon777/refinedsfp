package com.wizardon007.refinedsfp.client;

import com.refinedmods.refinedstorage.common.support.amount.AbstractAmountScreen;
import com.refinedmods.refinedstorage.common.support.amount.ActionButton;
import com.wizardon007.refinedsfp.RefinedSemiconductorFabricationPlant;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.OptionalDouble;

@EventBusSubscriber(modid = RefinedSemiconductorFabricationPlant.MODID, value = Dist.CLIENT)
public class AmountMathCalculator {
    private static Field amountFieldRef;
    private static Field confirmButtonRef;

    private static EditBox getAmountField(AbstractAmountScreen<?, ?> screen) {
        try {
            if (amountFieldRef == null) {
                amountFieldRef = AbstractAmountScreen.class.getDeclaredField("amountField");
                amountFieldRef.setAccessible(true);
            }
            return (EditBox) amountFieldRef.get(screen);
        } catch (Exception e) {
            return null;
        }
    }

    private static ActionButton getConfirmButton(AbstractAmountScreen<?, ?> screen) {
        try {
            if (confirmButtonRef == null) {
                confirmButtonRef = AbstractAmountScreen.class.getDeclaredField("confirmButton");
                confirmButtonRef.setAccessible(true);
            }
            return (ActionButton) confirmButtonRef.get(screen);
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean isMathExpression(String text) {
        if (text == null) return false;
        String s = text.trim();
        if (s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '+' || c == '*' || c == '/' || c == '(' || c == ')' || c == 'k' || c == 'K' || c == 'm' || c == 'M' || c == 's' || c == 'S') {
                return true;
            }
            if (c == '-' && i > 0) {
                return true;
            }
        }
        return false;
    }

    public static String formatResult(double val, boolean allowDecimal) {
        if (Double.isNaN(val) || Double.isInfinite(val) || val < 0) return "0";
        if (!allowDecimal || Math.abs(val - Math.rint(val)) < 1e-6) {
            return Long.toString(Math.round(val));
        }
        return BigDecimal.valueOf(val).setScale(3, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    private static boolean applyEvaluation(AbstractAmountScreen<?, ?> screen, EditBox field) {
        String raw = field.getValue();
        if (!isMathExpression(raw)) return false;
        OptionalDouble eval = evaluate(raw);
        if (eval.isEmpty() || eval.getAsDouble() < 0) return false;
        boolean allowDecimal = raw.contains(".") || raw.contains("/");
        String formatted = formatResult(eval.getAsDouble(), allowDecimal);
        field.setValue(formatted);
        field.moveCursorToEnd(false);
        return true;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onKeyPressed(ScreenEvent.KeyPressed.Pre event) {
        if (!(event.getScreen() instanceof AbstractAmountScreen<?, ?> screen)) return;
        EditBox field = getAmountField(screen);
        if (field == null) return;
        int key = event.getKeyCode();
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER || key == GLFW.GLFW_KEY_EQUAL) {
            if (applyEvaluation(screen, field)) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onMouseClicked(ScreenEvent.MouseButtonPressed.Pre event) {
        if (!(event.getScreen() instanceof AbstractAmountScreen<?, ?> screen)) return;
        EditBox field = getAmountField(screen);
        if (field == null || !isMathExpression(field.getValue())) return;
        ActionButton confirm = getConfirmButton(screen);
        if (confirm != null && confirm.isMouseOver(event.getMouseX(), event.getMouseY())) {
            applyEvaluation(screen, field);
        }
    }

    @SubscribeEvent
    public static void onScreenRender(ScreenEvent.Render.Post event) {
        if (!(event.getScreen() instanceof AbstractAmountScreen<?, ?> screen)) return;
        EditBox field = getAmountField(screen);
        if (field == null) return;
        String raw = field.getValue();
        if (!isMathExpression(raw)) return;

        GuiGraphicsExtractor gfx = event.getGuiGraphics();
        var font = Minecraft.getInstance().font;
        OptionalDouble res = evaluate(raw);
        String label;
        int textColor;
        if (res.isPresent() && res.getAsDouble() >= 0) {
            boolean allowDecimal = raw.contains(".") || raw.contains("/");
            label = "= " + formatResult(res.getAsDouble(), allowDecimal);
            textColor = 0xFF55FF99;
        } else {
            label = "= ?";
            textColor = 0xFFFF7777;
        }

        int tw = font.width(label);
        int bx = field.getX() + 2;
        int by = field.getY() + field.getHeight() + 2;
        gfx.fill(bx - 2, by - 1, bx + tw + 3, by + 10, 0xE0181D22);
        gfx.fill(bx - 2, by - 1, bx + tw + 3, by, 0xFF4A5560);
        gfx.fill(bx - 2, by + 9, bx + tw + 3, by + 10, 0xFF4A5560);
        gfx.fill(bx - 2, by - 1, bx - 1, by + 10, 0xFF4A5560);
        gfx.fill(bx + tw + 2, by - 1, bx + tw + 3, by + 10, 0xFF4A5560);
        gfx.text(font, label, bx, by + 1, textColor, true);
    }

    // Recursive-descent math expression parser supporting +, -, *, /, (), and AE2 suffixes k, m, s
    public static OptionalDouble evaluate(String expr) {
        try {
            Parser p = new Parser(expr.replace(" ", ""));
            double v = p.parseExpression();
            if (p.pos != p.s.length() || Double.isNaN(v) || Double.isInfinite(v)) {
                return OptionalDouble.empty();
            }
            return OptionalDouble.of(v);
        } catch (Exception e) {
            return OptionalDouble.empty();
        }
    }

    private static final class Parser {
        final String s;
        int pos = 0;

        Parser(String s) { this.s = s; }

        double parseExpression() {
            double x = parseTerm();
            while (pos < s.length()) {
                char c = s.charAt(pos);
                if (c == '+') { pos++; x += parseTerm(); }
                else if (c == '-') { pos++; x -= parseTerm(); }
                else break;
            }
            return x;
        }

        double parseTerm() {
            double x = parseFactor();
            while (pos < s.length()) {
                char c = s.charAt(pos);
                if (c == '*') { pos++; x *= parseFactor(); }
                else if (c == '/') {
                    pos++;
                    double d = parseFactor();
                    if (d == 0) throw new ArithmeticException("div0");
                    x /= d;
                } else break;
            }
            return x;
        }

        double parseFactor() {
            if (pos < s.length() && s.charAt(pos) == '+') { pos++; return parseFactor(); }
            if (pos < s.length() && s.charAt(pos) == '-') { pos++; return -parseFactor(); }
            double x;
            if (pos < s.length() && s.charAt(pos) == '(') {
                pos++;
                x = parseExpression();
                if (pos >= s.length() || s.charAt(pos) != ')') throw new IllegalArgumentException("unclosed");
                pos++;
            } else {
                int start = pos;
                while (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) {
                    pos++;
                }
                if (start == pos) throw new IllegalArgumentException("expected number");
                x = Double.parseDouble(s.substring(start, pos));
            }
            while (pos < s.length()) {
                char c = s.charAt(pos);
                if (c == 'k' || c == 'K') { pos++; x *= 1_000d; }
                else if (c == 'm' || c == 'M') { pos++; x *= 1_000_000d; }
                else if (c == 's' || c == 'S') { pos++; x *= 64d; }
                else break;
            }
            return x;
        }
    }
}
