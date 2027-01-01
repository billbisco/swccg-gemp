package com.gempukku.swccgo.cards.set210.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextModifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 10
 * Type: Effect
 * Title: Insignificant Rebellion (V)
 * Text state: o (Printed, 1 January 2021; docs/legacy-versions.md "Text states")
 * <p>
 * As first published: forfeit values are not modified by Do They Have A Code Clearance?, and your Lost Interrupts
 * are not placed out of play (PC-E1, 11 December 2022).
 * Superseded by the Players Committee errata sheet (12 December 2022).
 */
public class Card210_047o extends Card210_047 {
    public Card210_047o() {
        super();
        setGameText("If Ralltiir Operations on table, deploy on table. Forfeit values are not modified by Do They Have A Code Clearance?. Once per battle, when you draw battle destiny, may exchange a card in hand with a card of same card type in Lost Pile. [Immune to Alter.]");
        setTextState(new TextState("210_47", "Printed",
                "PC card image, 1 January 2021 (first PC image of the card)",
                LocalDate.of(2021, 1, 1), LocalDate.of(2022, 12, 12)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new ModifyGameTextModifier(self, Filters.Do_They_Have_A_Code_Clearance, ModifyGameTextType.DO_THEY_HAVE_A_CODE_CLEARANCE__DOESNT_MODIFY_FORFEIT));
        return modifiers;
    }
}
