package com.gempukku.swccgo.cards.set1109.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.PutCardFromLostPileInUsedPileEffect;
import com.gempukku.swccgo.logic.modifiers.DestinyModifier;
import com.gempukku.swccgo.logic.modifiers.EachWeaponDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.FireWeaponFiredAtCostModifier;
import com.gempukku.swccgo.logic.modifiers.MayBeTargetedByWeaponsModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.LostFromTableResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Quick Draw (V)
 * Text state: o (Original Virtual Set 9 slip (May 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Lightsabers target vehicles for 2 Force and -1 to each draw; once each turn any lost character weapon goes to Used Pile for free.
 */
public class Card1109_017o extends Card1109_017 {
    public Card1109_017o() {
        super();
        setGameText("Deploy on table. Once per game, may [download] Sai'Torr Kal Fas. Your lightsabers are destiny +2 and may target vehicles for 2 Force (-1 to each destiny draw). Once per turn, if you just lost a character weapon, you may place that weapon in Used Pile. [Immune to Alter]");
        setTextState(new TextState("1109_17", "Printed",
                "Original Virtual Set 9 slip (May 2005)",
                LocalDate.of(2005, 5, 1), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new DestinyModifier(self, Filters.and(Filters.your(self), Filters.lightsaber), 2));
        modifiers.add(new MayBeTargetedByWeaponsModifier(self, Filters.and(Filters.your(self), Filters.lightsaber), Filters.and(Filters.opponents(self), Filters.vehicle)));
        modifiers.add(new EachWeaponDestinyModifier(self, Filters.and(Filters.your(self), Filters.lightsaber), Filters.any, -1, Filters.and(Filters.opponents(self), Filters.vehicle)));
        modifiers.add(new FireWeaponFiredAtCostModifier(self, Filters.and(Filters.your(self), Filters.lightsaber), 2, Filters.and(Filters.your(self), Filters.lightsaber), Filters.and(Filters.opponents(self), Filters.vehicle)));
        return modifiers;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        if (TriggerConditions.justLost(game, effectResult, Filters.and(Filters.your(self), Filters.character_weapon))
                && GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId)) {
            final PhysicalCard justLostCard = ((LostFromTableResult) effectResult).getCard();
            if (justLostCard != null) {
                final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId);
                action.setText("Place weapon in Used Pile");
                action.setActionMsg("Place " + GameUtils.getCardLink(justLostCard) + " in Used Pile");
                action.appendUsage(
                        new OncePerTurnEffect(action));
                action.appendEffect(
                        new PutCardFromLostPileInUsedPileEffect(action, playerId, justLostCard, true));
                return Collections.singletonList(action);
            }
        }
        return null;
    }
}
