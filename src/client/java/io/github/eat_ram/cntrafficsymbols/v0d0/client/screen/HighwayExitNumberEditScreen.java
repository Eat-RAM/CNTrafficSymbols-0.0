package io.github.eat_ram.cntrafficsymbols.v0d0.client.screen;

import io.github.eat_ram.cntrafficsymbols.v0d0.block.be
       .HighwayExitNumberBlockEntity;
import io.github.eat_ram.cntrafficsymbols.v0d0.network
       .UpdateTrafficSignPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.ScreenTexts;

import static io.github.eat_ram.cntrafficsymbols.core.client.helper.I18nHelper
              .tagTr;

public class HighwayExitNumberEditScreen extends Screen {
    private final HighwayExitNumberBlockEntity be;
    private TextFieldWidget line1Field;
    private TextFieldWidget line2Field;
    private TextFieldWidget exitNumField;

    public HighwayExitNumberEditScreen(HighwayExitNumberBlockEntity be) {
        super(tagTr("gui.cntrafficsymbols_0d0.edit_highway_exit_number"));
        this.be = be;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = 60;

        this.line1Field = new TextFieldWidget(
            this.textRenderer, cx - 100, y, 200, 20,
            tagTr("gui.cntrafficsymbols_0d0.exit_number_line1")
        );
        this.line1Field.setText(this.be.getLine1());
        this.line1Field.setMaxLength(16);
        this.addDrawableChild(this.line1Field);

        y += 36;
        this.line2Field = new TextFieldWidget(
            this.textRenderer, cx - 100, y, 200, 20,
            tagTr("gui.cntrafficsymbols_0d0.exit_number_line2")
        );
        this.line2Field.setText(this.be.getLine2());
        this.line2Field.setMaxLength(16);
        this.addDrawableChild(this.line2Field);

        y += 36;
        this.exitNumField = new TextFieldWidget(
            this.textRenderer, cx - 100, y, 200, 20,
            tagTr("gui.cntrafficsymbols_0d0.exit_number")
        );
        this.exitNumField.setText(this.be.getExitNumber());
        this.exitNumField.setMaxLength(16);
        this.addDrawableChild(this.exitNumField);

        y += 34;
        this.addDrawableChild(ButtonWidget.builder(
            ScreenTexts.DONE, b -> this.saveAndClose()
        ).dimensions(cx - 105, y, 100, 20).build());
        this.addDrawableChild(ButtonWidget.builder(
            ScreenTexts.CANCEL, b -> this.close()
        ).dimensions(cx + 5, y, 100, 20).build());

        this.setInitialFocus(this.line1Field);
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
        nbt.putString("Line1", this.line1Field.getText());
        nbt.putString("Line2", this.line2Field.getText());
        nbt.putString("ExitNumber", this.exitNumField.getText());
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
            this.textRenderer, this.title, cx, 20, 0xFFFFFFFF
        );
        context.drawTextWithShadow(this.textRenderer, tagTr(
            "gui.cntrafficsymbols_0d0.exit_number_line1"
        ), cx - 100, 48, 0xFFA0A0A0);
        context.drawTextWithShadow(this.textRenderer, tagTr(
            "gui.cntrafficsymbols_0d0.exit_number_line2"
        ), cx - 100, 84, 0xFFA0A0A0);
        context.drawTextWithShadow(this.textRenderer, tagTr(
            "gui.cntrafficsymbols_0d0.exit_number"
        ), cx - 100, 120, 0xFFA0A0A0);
    }
}
