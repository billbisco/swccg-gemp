package com.gempukku.swccgo.cards.set1109.light;

import com.gempukku.swccgo.cards.effects.CancelWeaponTargetingEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.PlaceCardInLostPileFromTableEffect;
import com.gempukku.swccgo.logic.timing.Effect;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Title: I Wonder Who They Found (V)
 * Text state: o1 (Players Committee errata post (9 November 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Goes to Lost Pile (not Used Pile) and cancels the targeting of a character weapon only.
 */
public class Card1109_011o1 extends Card1109_011o {
    public Card1109_011o1() {
        super();
        setGameText("Deploy on Han or Back Door. Immediately draw two cards from Reserve Deck. Rebels are defense value +2 and are immune to attrition < 4. Imperials deploy +1 here. May place Effect in Lost Pile to cancel the targeting of a character weapon.");
        setTextState(new TextState("1109_11", "PC-E1",
                "Players Committee errata post (9 November 2005)",
                LocalDate.of(2005, 11, 9), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalBeforeTriggers(final String playerId, SwccgGame game, final Effect effect, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__I_WONDER_WHO_THEY_FOUND_V__CANCEL_WEAPON;

        if (TriggerConditions.isTargetedByWeapon(game, effect, Filters.any, Filters.character_weapon)) {
            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Place in Lost Pile to cancel weapon targeting");
            action.appendCost(
                    new PlaceCardInLostPileFromTableEffect(action, self));
            action.appendEffect(
                    new CancelWeaponTargetingEffect(action));
            return Collections.singletonList(action);
        }
        return null;
    }
}
