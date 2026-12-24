package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.modifiers.AddsPowerToPilotedBySelfModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotCloakModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set 1: Melas (V)
 * Text state: o (as first published) (docs/legacy-versions.md "Text states")
 */
public class Card201_003o extends Card201_003 {
    public Card201_003o() {
        super();
        setGameText("[Pilot] 2. Opponent's starships here may not 'cloak.' Smoke Screen is a Used Interrupt when targeting Melas.");
        setTextState(new TextState("201_3", "Printed",
                "PC card image by 8 July 2018 (Holotable 022435b)",
                LocalDate.of(2018, 7, 8), LocalDate.of(2024, 12, 30)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new AddsPowerToPilotedBySelfModifier(self, 2));
        modifiers.add(new MayNotCloakModifier(self, Filters.and(Filters.opponents(self), Filters.starship, Filters.here(self))));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredBeforeTriggers(SwccgGame game, Effect effect, PhysicalCard self, int gameTextSourceCardId) {
        // Smoke Screen is a Used Interrupt when targeting Melas.
        if (TriggerConditions.isPlayingCardTargeting(game, effect, Filters.Smoke_Screen, self)
                && effect.getAction() instanceof PlayInterruptAction) {
            final PlayInterruptAction smokeScreen = (PlayInterruptAction) effect.getAction();
            if (smokeScreen.getPlayedAsSubtype() != CardSubtype.USED) {
                RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
                action.setText("Make Smoke Screen a Used Interrupt");
                action.appendEffect(
                        new PassthruEffect(action) {
                            @Override
                            protected void doPlayEffect(SwccgGame game) {
                                smokeScreen.setPlayedAsSubtype(CardSubtype.USED);
                            }
                        });
                return Collections.singletonList(action);
            }
        }
        return null;
    }
}
