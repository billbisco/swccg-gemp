package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.cards.conditions.PresentAtScompLink;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.modifiers.ImmuneToTitleModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.List;

/**
 * Set 1: R2-D2 (Artoo-Detoo) (V)
 * Text state: o3 (PC-E4; "present with a Scomp link", no destiny modifier) (docs/legacy-versions.md "Text states")
 */
public class Card201_006o3 extends Card201_006 {
    public Card201_006o3() {
        super();
        setGameText("While aboard a starfighter, adds 2 to power, maneuver, and hyperspeed. While present with a Scomp link, adds one [Light Side] icon here. Immune to Fire Extinguisher and Restraining Bolt.");
        setTextState(new TextState("201_6", "PC-E4",
                "Players Committee \"Current Rulings and Errata\", 21 September 2021; the card image is of 27 November 2021",
                LocalDate.of(2021, 9, 21), LocalDate.of(2024, 12, 30)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = Card201_006o2.modifiers(self, new PresentAtScompLink(self));
        modifiers.add(new ImmuneToTitleModifier(self, Title.Restraining_Bolt));
        return modifiers;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }
}
