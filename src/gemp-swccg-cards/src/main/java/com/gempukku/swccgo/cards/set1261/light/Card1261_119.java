package com.gempukku.swccgo.cards.set1261.light;

import com.gempukku.swccgo.cards.AbstractNormalEffect;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerBattleEffect;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.ResetDestinyEffect;
import com.gempukku.swccgo.logic.effects.RetrieveCardEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Block 6.1
 * Type: Effect
 * Title: Rebel Fleet (V)
 * Printed only on the first copy of the release sheet (2009-09-04, card #83). The Players Committee blanked it on
 * 2009-09-21 and never printed it again, so it is banned in Legacy and in every period format; Anything Goes allows it.
 */
public class Card1261_119 extends AbstractNormalEffect {
    public Card1261_119() {
        super(Side.LIGHT, 3, PlayCardZoneOption.YOUR_SIDE_OF_TABLE, "Rebel Fleet", Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_BLOCK_6_1, Rarity.V);
        setVirtualSuffix(true);
        setLore("To avoid unnecessary Imperial entanglements, the Rebel fleet is continuously on the move.");
        setGameText("Deploy on table. While all your ability on table is provided by Rebels, Rebel starships, or Jedi: if you just drew a Rebel for destiny, may make that destiny = 3, and, once per battle, if you just drew a Rebel for destiny may retrieve a Rebel starship (or vice versa). (Immune to Alter.)");
        addIcons(Icon.SPECIAL_EDITION);
        addImmuneToCardTitle(Title.Alter);
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(String playerId, SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        List<OptionalGameTextTriggerAction> actions = new LinkedList<OptionalGameTextTriggerAction>();

        // Check condition(s)
        if (!TriggerConditions.isDestinyJustDrawnBy(game, effectResult, playerId)
                || !GameConditions.isAllAbilityOnTableProvidedBy(game, self, playerId, Filters.or(Filters.Rebel, Filters.Rebel_starship, Filters.Jedi)))
            return actions;

        boolean drewRebel = GameConditions.isDestinyCardMatchTo(game, Filters.Rebel);
        boolean drewRebelStarship = GameConditions.isDestinyCardMatchTo(game, Filters.Rebel_starship);

        GameTextActionId gameTextActionId = GameTextActionId.OTHER_CARD_ACTION_1;
        if (drewRebel) {
            OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Make destiny = 3");
            action.setActionMsg("Make just drawn destiny = 3");
            // Perform result(s)
            action.appendEffect(
                    new ResetDestinyEffect(action, 3));
            actions.add(action);
        }

        gameTextActionId = GameTextActionId.OTHER_CARD_ACTION_2;
        if ((drewRebel || drewRebelStarship)
                && GameConditions.isOncePerBattle(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.hasLostPile(game, playerId)) {
            String toRetrieve = drewRebel ? "a Rebel starship" : "a Rebel";
            OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Retrieve " + toRetrieve);
            action.setActionMsg("Retrieve " + toRetrieve);
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerBattleEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new RetrieveCardEffect(action, playerId, drewRebel ? Filters.Rebel_starship : Filters.Rebel));
            actions.add(action);
        }
        return actions;
    }
}
