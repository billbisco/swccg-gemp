package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.DeathStarPowerShutDownCondition;
import com.gempukku.swccgo.cards.conditions.OccupiesCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import com.gempukku.swccgo.logic.modifiers.ForceDrainModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.MoveCostFromLocationModifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set 15: Death Star: Central Core
 * Text state: o (as first published; the playtest image of 22 June 2021 and the images PC-E1 and PC-E2 of 2022 print the same words) (docs/legacy-versions.md "Text states")
 */
public class Card215_006o extends Card215_006 {
    public Card215_006o() {
        super();
        setLocationLightSideGameText("If A Power Loss 'shut down' this game, Force drain +1 here and Death Star Tractor Beam lost.");
        setLocationDarkSideGameText("If you occupy, opponent must first use 1 Force to move a character from here.");
        setTextState(new TextState("215_6", "Printed",
                "PC card image, 23 June 2021 (same words on the playtest image, 22 June 2021, and on PC-E1 and PC-E2, 2022)",
                LocalDate.of(2021, 6, 23), LocalDate.of(2026, 3, 9)));
    }

    @Override
    protected List<Modifier> getGameTextLightSideWhileActiveModifiers(String playerOnLightSideOfLocation, SwccgGame game, PhysicalCard self) {
        return Collections.singletonList(new ForceDrainModifier(self, self, new DeathStarPowerShutDownCondition(), 1, playerOnLightSideOfLocation));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextLightSideRequiredAfterTriggers(String playerOnLightSideOfLocation, SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        if (TriggerConditions.isTableChanged(game, effectResult)
                && GameConditions.isDeathStarPowerShutDown(game)) {
            PhysicalCard tractorBeam = Filters.findFirstActive(game, self, Filters.Death_Star_Tractor_Beam);
            if (tractorBeam != null) {
                RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
                action.setPerformingPlayer(playerOnLightSideOfLocation);
                action.setSingletonTrigger(true);
                action.setText("Make Death Star Tractor Beam lost");
                action.appendEffect(
                        new LoseCardFromTableEffect(action, tractorBeam));
                return Collections.singletonList(action);
            }
        }
        return null;
    }

    @Override
    protected List<Modifier> getGameTextDarkSideWhileActiveModifiers(String playerOnDarkSideOfLocation, SwccgGame game, PhysicalCard self) {
        return Collections.singletonList(new MoveCostFromLocationModifier(self, Filters.and(Filters.opponents(playerOnDarkSideOfLocation), Filters.character),
                new OccupiesCondition(playerOnDarkSideOfLocation, self), 1, self));
    }
}
