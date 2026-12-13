package io.github.eat_ram.cntrafficsymbols.v0d0.client.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.ObjIntConsumer;

import io.github.eat_ram.cntrafficsymbols.core.client.gui.DropdownWidget;
import io.github.eat_ram.cntrafficsymbols.core.client.gui
       .NumericTextFieldWidget;
import io.github.eat_ram.cntrafficsymbols.v0d0.block.be
       .MultiFuncSignBlockEntity;
import io.github.eat_ram.cntrafficsymbols.v0d0.block.be
       .MultiFuncSignBlockEntity.DestData;
import io.github.eat_ram.cntrafficsymbols.v0d0.block.be
       .MultiFuncSignBlockEntity.DistData;
import io.github.eat_ram.cntrafficsymbols.v0d0.block.be
       .MultiFuncSignBlockEntity.HeaderData;
import io.github.eat_ram.cntrafficsymbols.v0d0.network
       .UpdateTrafficSignPayload;
import it.unimi.dsi.fastutil.bytes.Byte2ObjectArrayMap;
import it.unimi.dsi.fastutil.bytes.Byte2ObjectMap;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import static io.github.eat_ram.cntrafficsymbols.core.client.helper.I18nHelper
              .tagTr;
import static io.github.eat_ram.cntrafficsymbols.v0d0.block.be
              .MultiFuncSignBlockEntity.MODE_DEST;
import static io.github.eat_ram.cntrafficsymbols.v0d0.block.be
              .MultiFuncSignBlockEntity.MODE_DIST;
import static io.github.eat_ram.cntrafficsymbols.v0d0.block.be
              .MultiFuncSignBlockEntity.MODE_EMPTY;
import static io.github.eat_ram.cntrafficsymbols.v0d0.block.be
              .MultiFuncSignBlockEntity.MODE_HEADER;
import static io.github.eat_ram.cntrafficsymbols.v0d0.block.be
              .MultiFuncSignBlockEntity.MODE_ROUTE;

public class MultiFuncSignEditScreen extends Screen {
    public record LabelEntry(@NotNull String key, int x, int y) {}

    public record ModeEntry(
        @NotNull String labelKey,
        @NotNull ObjIntConsumer<? super MultiFuncSignEditScreen> builder
    ) {}

    private static final int DEFAULT_TEXT_COLOR = 0xFFFFFFFF;
    private static final int DEFAULT_BG_COLOR = 0xFFE00000;

    private static final Byte2ObjectMap<@NotNull ModeEntry> MODES =
    new Byte2ObjectArrayMap<>();

    static {
        MODES.defaultReturnValue(new ModeEntry(
            "gui.cntrafficsymbols_0d0.mf_mode_empty", (s, cx) -> {}
        ));
        MODES.put(MODE_HEADER, new ModeEntry(
            "gui.cntrafficsymbols_0d0.mf_mode_header",
            MultiFuncSignEditScreen::buildHeaderMode
        ));
        MODES.put(MODE_ROUTE, new ModeEntry(
            "gui.cntrafficsymbols_0d0.mf_mode_route",
            MultiFuncSignEditScreen::buildRouteMode
        ));
        MODES.put(MODE_DEST, new ModeEntry(
            "gui.cntrafficsymbols_0d0.mf_mode_dest",
            MultiFuncSignEditScreen::buildDestMode
        ));
        MODES.put(MODE_DIST, new ModeEntry(
            "gui.cntrafficsymbols_0d0.mf_mode_dist",
            MultiFuncSignEditScreen::buildDistMode
        ));
    }

    @Contract(pure = true)
    private static String toHex(int argb) {
        return String.format("#%06X", argb & 0xFFFFFF);
    }

    @Contract(pure = true)
    private static int parseHex(@NotNull String s, int fallback) {
        String clean = s.trim();
        if (clean.startsWith("#")) {
            clean = clean.substring(1);
        } else if (clean.startsWith("0x") || clean.startsWith("0X")) {
            clean = clean.substring(2);
        }
        try {
            return Integer.parseInt(clean, 16) | 0xFF000000;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static Text modeText(byte mode) {
        return tagTr(MODES.get(mode).labelKey());
    }

    private final MultiFuncSignBlockEntity be;
    private byte rowMode;
    private boolean arrowRight;

    private DropdownWidget<Byte> modeDropdown;
    private ButtonWidget doneButton;
    private ButtonWidget cancelButton;
    private final List<@NotNull ClickableWidget> modeWidgets =
    new ArrayList<>();
    private final List<@NotNull LabelEntry> modeLabels = new ArrayList<>();
    private Consumer<NbtCompound> modeSaver = nbt -> {};

    public MultiFuncSignEditScreen(MultiFuncSignBlockEntity be) {
        super(tagTr("gui.cntrafficsymbols_0d0.edit_multifunc_sign"));
        this.be = be;
        this.rowMode = be.getRowMode();
        this.arrowRight =
        !(be.getData() instanceof DistData d) || d.arrowRight();
    }

    private Text arrowLabel() {
        return tagTr(
            this.arrowRight ?
            "gui.cntrafficsymbols_0d0.interchange_arrow_right" :
            "gui.cntrafficsymbols_0d0.interchange_arrow_left"
        );
    }

    private <T extends ClickableWidget> T addModeWidget(T widget) {
        this.modeWidgets.add(widget);
        return this.addDrawableChild(widget);
    }

    private <T extends TextFieldWidget> T
    initModeField(T field, String value, int maxLen, String labelKey) {
        this.modeLabels
        .add(new LabelEntry(labelKey, field.getX(), field.getY() - 12));
        field.setText(value);
        field.setMaxLength(maxLen);
        return this.addModeWidget(field);
    }

    private TextFieldWidget addModeField(
        int x, int y, int w, int h, String key, String value, int maxLen
    ) {
        return this.initModeField(new TextFieldWidget(
            this.textRenderer, x, y, w, h, tagTr(key)
        ), value, maxLen, key);
    }

    private TextFieldWidget
    addModeField(int cx, int y, String key, String value, int maxLen) {
        return this.addModeField(cx - 100, y, 200, 20, key, value, maxLen);
    }

    private void buildHeaderMode(int cx) {
        Object data = this.be.getData();
        String initText =
        data instanceof HeaderData h ? h.text() : "\u56FD\u5BB6\u9AD8\u901F";
        int fbTc =
        data instanceof HeaderData h ? h.textColor() : DEFAULT_TEXT_COLOR;
        int fbBc =
        data instanceof HeaderData h ? h.bgColor() : DEFAULT_BG_COLOR;
        TextFieldWidget tf = this.addModeField(
            cx, 74, "gui.cntrafficsymbols_0d0.interchange_header_text",
            initText, 64
        );
        TextFieldWidget tc = this.addModeField(
            cx, 110, "gui.cntrafficsymbols_0d0.interchange_text_color",
            toHex(fbTc), 8
        );
        TextFieldWidget bc = this.addModeField(
            cx, 146, "gui.cntrafficsymbols_0d0.interchange_bg_color",
            toHex(fbBc), 8
        );
        this.modeSaver = nbt -> {
            nbt.putString("Text", tf.getText());
            nbt.putInt("TextColor", parseHex(tc.getText(), fbTc));
            nbt.putInt("BgColor", parseHex(bc.getText(), fbBc));
        };
    }

    private void buildRouteMode(int cx) {
        String initText = this.be.getData() instanceof String r ? r : "";
        TextFieldWidget tf = this.addModeField(
            cx, 74, "gui.cntrafficsymbols_0d0.interchange_route", initText, 64
        );
        this.modeSaver = nbt -> nbt.putString("Text", tf.getText());
    }

    private void buildDestMode(int cx) {
        Object data = this.be.getData();
        TextFieldWidget tf = this.addModeField(
            cx, 74, "gui.cntrafficsymbols_0d0.interchange_dest_text",
            data instanceof DestData d ? d.text() : "", 64
        );
        TextFieldWidget sf = this.addModeField(
            cx, 110, "gui.cntrafficsymbols_0d0.interchange_dest_subtext",
            data instanceof DestData d ? d.subText() : "", 64
        );
        this.modeSaver = nbt -> {
            nbt.putString("Text", tf.getText());
            nbt.putString("SubText", sf.getText());
        };
    }

    private void buildDistMode(int cx) {
        short initMeters =
        this.be.getData() instanceof DistData d ? d.meters() : 0;
        NumericTextFieldWidget mf = this.initModeField(
            new NumericTextFieldWidget(
                this.textRenderer, cx - 100, 74, 200, 20,
                tagTr("gui.cntrafficsymbols_0d0.interchange_meters"), false
            ), String.valueOf(initMeters), 6,
            "gui.cntrafficsymbols_0d0.interchange_meters"
        );
        this.addModeWidget(ButtonWidget.builder(this.arrowLabel(), b -> {
            this.arrowRight = !this.arrowRight;
            b.setMessage(this.arrowLabel());
        }).dimensions(cx - 100, 104, 200, 20).build());
        this.modeSaver = nbt -> {
            short meters = 0;
            try {
                int v = Integer.parseInt(mf.getText().trim());
                meters = (short)Math.max(0, Math.min(Short.MAX_VALUE, v));
            } catch (NumberFormatException ignored) {}
            nbt.putShort("Meters", meters);
            nbt.putBoolean("ArrowRight", this.arrowRight);
        };
    }

    private void rebuildModeWidgets(int cx) {
        this.modeWidgets.forEach(this::remove);
        this.modeWidgets.clear();
        this.modeLabels.clear();
        this.modeSaver = nbt -> {};
        MODES.get(this.rowMode).builder().accept(this, cx);
        int bottomY = 58;
        for (ClickableWidget w : this.modeWidgets) {
            bottomY = Math.max(bottomY, w.getY() + w.getHeight());
        }
        int btnY = bottomY + 14;
        this.doneButton.setY(btnY);
        this.cancelButton.setY(btnY);
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        this.modeDropdown = this.addDrawableChild(new DropdownWidget<>(
            cx - 100, 38, 200, 20,
            List.of(MODE_EMPTY, MODE_HEADER, MODE_ROUTE, MODE_DEST, MODE_DIST),
            this.rowMode, MultiFuncSignEditScreen::modeText, m -> {
                this.rowMode = m;
                this.rebuildModeWidgets(cx);
            }
        ));
        this.doneButton = this.addDrawableChild(ButtonWidget.builder(
            ScreenTexts.DONE, b -> this.saveAndClose()
        ).dimensions(cx - 105, 0, 100, 20).build());
        this.cancelButton = this.addDrawableChild(ButtonWidget.builder(
            ScreenTexts.CANCEL, b -> this.close()
        ).dimensions(cx + 5, 0, 100, 20).build());
        this.rebuildModeWidgets(cx);
        this.setInitialFocus(this.modeDropdown);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        return (this.modeDropdown.isOpen &&
                this.modeDropdown.mouseClicked(click, doubled)) ||
               super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(
        double mouseX, double mouseY,
        double horizontalAmount, double verticalAmount
    ) {
        return (this.modeDropdown.isOpen &&
                this.modeDropdown
                .handleMouseScrolled(mouseX, mouseY, verticalAmount)) ||
               super.mouseScrolled(
            mouseX, mouseY, horizontalAmount, verticalAmount
        );
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (super.keyPressed(input)) {
            return true;
        }
        if (input.isEnter()) {
            this.saveAndClose();
            return true;
        }
        return false;
    }

    private void saveAndClose() {
        NbtCompound nbt = new NbtCompound();
        nbt.putByte("RowMode", this.rowMode);
        this.modeSaver.accept(nbt);
        ClientPlayNetworking
        .send(new UpdateTrafficSignPayload(this.be.getPos(), nbt));
        this.close();
    }

    @Override
    public void
    render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int cx = this.width / 2;
        context.drawCenteredTextWithShadow(
            this.textRenderer, this.title, cx, 16, 0xFFFFFFFF
        );
        for (LabelEntry label : this.modeLabels) {
            context.drawTextWithShadow(
                this.textRenderer, tagTr(label.key()), label.x(), label.y(),
                0xFFA0A0A0
            );
        }
        if (this.modeDropdown.isOpen) {
            this.modeDropdown.renderPopup(context, mouseX, mouseY, delta);
        }
    }
}
