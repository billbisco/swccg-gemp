package com.gempukku.swccgo.cards.set1105.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfTurnModifierEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;
import com.gempukku.swccgo.logic.modifiers.SpecialFlagModifier;
import com.gempukku.swccgo.logic.timing.Action;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Shoo! Shoo! (V)
 * Text state: o (Original Virtual Set 5 slip (30 May 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Fourth option: your character weapons may be used during an attack this turn.
 */
public class Card1105_020o extends Card1105_020 {
    public Card1105_020o() {
        super();
        setGameText("During any move phase, initiate an attack against a creature. OR Immediately move one of opponent's 'ferocious' creatures to a related location (habitat permitting). OR Your character weapons may be used during an attack this turn. OR Cancel one attempt by Reegesk to steal a card; Reegesk is then lost. [Immune to Sense]");
        setTextState(new TextState("1105_20", "Printed",
                "Original Virtual Set 5 slip (30 May 2003)",
                LocalDate.of(2003, 5, 30), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self) {
        List<PlayInterruptAction> actions = new LinkedList<>(super.getGameTextTopLevelActions(playerId, game, self));
        if (!game.getModifiersQuerying().hasFlagActive(game.getGameState(), ModifierFlag.CHARACTERS_MAY_FIRE_CHARACTER_WEAPONS_DURING_ATTACK_AT_SAME_SITE, playerId)) {
            final PlayInterruptAction action = new PlayInterruptAction(game, self);
            action.setText("Use character weapons during attacks");
            action.allowResponses("Allow character weapons to be used during an attack this turn",
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            action.appendEffect(
                                    new AddUntilEndOfTurnModifierEffect(action,
                                            new SpecialFlagModifier(self, ModifierFlag.CHARACTERS_MAY_FIRE_CHARACTER_WEAPONS_DURING_ATTACK_AT_SAME_SITE, playerId),
                                            "Allows character weapons to be used during an attack"));
                        }
                    });
            actions.add(action);
        }
        return actions;
    }
}
