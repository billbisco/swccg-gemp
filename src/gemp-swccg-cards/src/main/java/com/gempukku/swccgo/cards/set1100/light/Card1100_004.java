package com.gempukku.swccgo.cards.set1100.light;

import com.gempukku.swccgo.cards.AbstractDefensiveShield;
import com.gempukku.swccgo.cards.set4.light.Card4_021o;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.modifiers.LostInterruptModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Set: Defensive Shields
 * Type: Defensive Shield
 * Title: Do, Or Do Not
 * The face prints no uniqueness dot: the shield is placed on the Dagobah Effect, whose title has none (the
 * Players Committee made that Effect unique later, by 2017), and virtual cards keep the uniqueness of the card
 * under them (PC Advanced Rules 1.7.1, 2007). Only the margin and the sheet heading of later prints have a dot.
 * <p>
 * The cumulative rule still applies, as on the printed Effect (4_21o): two copies do not make a player lose 2 Force twice
 * for one successful Sense or Alter destiny draw.
 */
public class Card1100_004 extends AbstractDefensiveShield {
    public Card1100_004() {
        this(ExpansionSet.VIRTUAL_ORIGINAL_SHIELDS);
    }

    /** The same shield as a later sheet printed it (Virtual Shields 1200_29). */
    protected Card1100_004(ExpansionSet expansionSet) {
        super(Side.LIGHT, 4, PlayCardZoneOption.YOUR_SIDE_OF_TABLE, Title.Do_Or_Do_Not, expansionSet, Rarity.V);
        setUniqueness(Uniqueness.UNRESTRICTED);
        setVirtualSuffix(true);
        setLore("A Jedi may choose to intervene in the natural course of events, but must accept responsibility for the consequences.");
        setGameText("Plays on table. Sense and Alter are Lost Interrupts. When any player makes a successful destiny draw for Sense or Alter, that player loses 2 Force.");
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new LostInterruptModifier(self, Filters.or(Filters.Sense, Filters.Alter)));
        return modifiers;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        for (PhysicalCard other : Filters.filterActive(game, self, Filters.and(Filters.title(Title.Do_Or_Do_Not), Filters.not(self)))) {
            // The printed Effect (4_21o) gives way to this shield; of two such shields only the first one counts
            if (!(other.getBlueprint() instanceof Card4_021o)
                    && (!(other.getBlueprint() instanceof Card1100_004) || other.getCardId() < self.getCardId())) {
                return null;
            }
        }

        // Check condition(s)
        if (TriggerConditions.senseOrAlterDestinyDrawSuccessful(game, effectResult)) {
            final String playerId = effectResult.getPerformingPlayerId();

            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            action.setText("Make " + playerId + " lose 2 Force");
            // Perform result(s)
            action.appendEffect(
                    new LoseForceEffect(action, playerId, 2));
            return Collections.singletonList(action);
        }
        return null;
    }
}
