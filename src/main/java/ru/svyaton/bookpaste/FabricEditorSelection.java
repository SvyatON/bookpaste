package ru.svyaton.bookpaste;

//? if >=26.1 {
/*import net.minecraft.client.gui.components.MultilineTextField;
import net.minecraft.client.gui.components.Whence;*/
//?} else if >=1.21.6 {
import net.minecraft.client.gui.EditBox;
import net.minecraft.client.input.CursorMovement;
//?}

public final class FabricEditorSelection {
    private FabricEditorSelection() {
    }

    public static EditorSelection multiline(Object widget) {
        //? if >=26.1 {
        /*MultilineTextField editor = widget instanceof MultilineTextField ? (MultilineTextField) widget : EditorSelection.field(widget, MultilineTextField.class);
        return EditorSelection.of(editor::cursor, () -> EditorSelection.readInt(editor, "selectCursor"), (cursor, anchor) -> {
            editor.setSelecting(false);
            editor.seekCursor(Whence.ABSOLUTE, anchor);
            editor.setSelecting(true);
            editor.seekCursor(Whence.ABSOLUTE, cursor);
            editor.setSelecting(false);
        });*/
        //?} else if >=1.21.6 {
        EditBox editor = widget instanceof EditBox ? (EditBox) widget : EditorSelection.field(widget, EditBox.class);
        return EditorSelection.of(editor::getCursor, () -> EditorSelection.readInt(editor, "selectionEnd", "field_39517"), (cursor, anchor) -> {
            editor.setSelecting(false);
            editor.moveCursor(CursorMovement.ABSOLUTE, anchor);
            editor.setSelecting(true);
            editor.moveCursor(CursorMovement.ABSOLUTE, cursor);
            editor.setSelecting(false);
        });
        //?} else {
        /*return null;*/
        //?}
    }
}
