package com.gempukku.swccgo.cards.set1107.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.ModifyDestinyEffect;
import com.gempukku.swccgo.logic.modifiers.ImmunityToAttritionChangeModifier;
import com.gempukku.swccgo.logic.modifiers.KeywordModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ResetArmorModifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Set 7: Shadows Of The Empire
 * Title: Mercenary Armor (V)
 * Text state: o (first slip, 16 July 2004; docs/legacy-versions.md "Text states")
 * <p>
 * "You may add 1 to your destiny draws": the player chooses for each draw. On the 2006 card every draw is +1.
 */
public class Card1107_007o extends Card1107_007 {
    public Card1107_007o() {
        super();
        setGameText("Deploys for free on a Rebel or alien without armor. Character gains spy skill, armor = 4, and adds 2 to immunity to attrition. Once per turn, you may [upload] Undercover. While opponent has a Black Sun agent, thief, spy, smuggler, or gangster on table, you may add 1 to your destiny draws.");
        setTextState(new TextState("1107_7", "Printed",
                "Original Virtual Set 7 slip (16 July 2004)",
                LocalDate.of(2004, 7, 16), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        Filter hasAttached = Filters.hasAttached(self);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new KeywordModifier(self, hasAttached, Keyword.SPY));
        modifiers.add(new ResetArmorModifier(self, hasAttached, 4));
        modifiers.add(new ImmunityToAttritionChangeModifier(self, hasAttached, 2));
        return modifiers;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(String playerId, SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        if (TriggerConditions.isDestinyJustDrawnBy(game, effectResult, playerId)
                && GameConditions.canSpot(game, self, Filters.and(Filters.opponents(self), Filters.or(Filters.Black_Sun_agent, Filters.thief, Filters.spy, Filters.smuggler, Filters.gangster)))) {
            OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId);
            action.setText("Add 1 to destiny");
            action.appendEffect(
                    new ModifyDestinyEffect(action, 1));
            return Collections.singletonList(action);
        }
        return null;
    }
}
