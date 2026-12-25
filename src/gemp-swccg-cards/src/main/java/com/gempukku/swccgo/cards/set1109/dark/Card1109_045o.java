package com.gempukku.swccgo.cards.set1109.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.CancelDestinyEffect;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;
import com.gempukku.swccgo.logic.modifiers.SpecialFlagModifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Pinned Down (V)
 * Text state: o (Original Virtual Set 9 slip (May 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Opponent may not use the game text of Effects to ignore battle damage, and draws no battle destiny at a site without total ability > 3 there from characters or vehicles. Nothing about Tusken Breath Mask.
 */
public class Card1109_045o extends Card1109_045 {
    public Card1109_045o() {
        super();
        setGameText("Deploy on table. Opponent may not use Effect game text to ignore battle damage. When opponent draws battle destiny at a site, unless they have total ability > 3 provided by characters or vehicles there, cancel the destiny draw(s). May place Effect in your Used Pile to cancel a 'react'.");
        setTextState(new TextState("1109_45", "Printed",
                "Original Virtual Set 9 slip (May 2005)",
                LocalDate.of(2005, 5, 1), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new SpecialFlagModifier(self, ModifierFlag.LEGACY__EFFECTS_MAY_NOT_IGNORE_BATTLE_DAMAGE, opponent));
        return modifiers;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(final SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<RequiredGameTextTriggerAction> actions = new LinkedList<RequiredGameTextTriggerAction>();
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        GameTextActionId id1 = GameTextActionId.OTHER_CARD_ACTION_1;
        if (TriggerConditions.isBattleDestinyJustDrawnBy(game, effectResult, opponent) && GameConditions.isDuringBattleAt(game, Filters.site) && abilityFromCharactersAndVehicles(game, self, opponent) <= 3 && GameConditions.canCancelDestiny(game, playerId)) {
            final RequiredGameTextTriggerAction action1 = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, id1);
            action1.setText("Cancel battle destiny");
            action1.appendEffect(
                    new CancelDestinyEffect(action1));
            actions.add(action1);
        }
        return actions;
    }

    private static float abilityFromCharactersAndVehicles(SwccgGame game, PhysicalCard self, String playerId) {
        float total = 0;
        for (PhysicalCard card : Filters.filterActive(game, self, Filters.and(Filters.owner(playerId), Filters.or(Filters.character, Filters.vehicle), Filters.at(Filters.battleLocation)))) {
            total += game.getModifiersQuerying().getAbility(game.getGameState(), card, true);
        }
        return total;
    }
}
