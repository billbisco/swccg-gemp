package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfTurnModifierEffect;
import com.gempukku.swccgo.logic.effects.PlaceCardOutOfPlayFromTableEffect;
import com.gempukku.swccgo.logic.effects.ShowCardOnScreenEffect;
import com.gempukku.swccgo.logic.effects.ShutDownDeathStarPowerEffect;
import com.gempukku.swccgo.logic.modifiers.ForceDrainsMayNotBeModifiedByModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.MovesFreeFromLocationToLocationModifier;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set 15: A Power Loss
 * Text state: o (as first published) (docs/legacy-versions.md "Text states")
 * Superseded by the Players Committee errata sheet (30 December 2024).
 */
public class Card215_002o extends Card215_002 {
    public Card215_002o() {
        super();
        setGameText("Deploy on Central Core. Leia may not modify Force drains. Once per game, opponent may stack up to two cards from hand face-down here. Allow The Ship To Leave: If you just won a battle at a Death Star site (or initiated a Force drain here), place a card stacked here in owner's Lost Pile. That Old Man Did It!: If you occupy this site and another Death Star site while no cards stacked here, power 'shut down' (place this card out of play; your movement between Death Star locations is free this turn).");
        removeIcon(Icon.A_NEW_HOPE);
        setTextState(new TextState("215_2", "Printed",
                "PC card image, 22 June 2021 (same words on PC-E1, 20 April 2022)",
                LocalDate.of(2021, 6, 22), LocalDate.of(2024, 12, 30)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new ForceDrainsMayNotBeModifiedByModifier(self, Filters.Leia, playerId));
        modifiers.add(new ForceDrainsMayNotBeModifiedByModifier(self, Filters.Leia, game.getOpponent(playerId)));
        return modifiers;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredBeforeTriggers(SwccgGame game, Effect effect, PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(final SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        String playerId = self.getOwner();

        // That Old Man Did It!
        if (TriggerConditions.isTableChanged(game, effectResult)
                && !GameConditions.isDeathStarPowerShutDown(game)
                && !GameConditions.hasStackedCards(game, self)
                && GameConditions.occupies(game, playerId, self.getAttachedTo())
                && GameConditions.occupies(game, playerId, Filters.and(Filters.Death_Star_site, Filters.other(self.getAttachedTo())))) {
            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            action.setSingletonTrigger(true);
            action.setText("'Shut down' power");
            action.setActionMsg("That Old Man Did It!");
            action.appendEffect(
                    new ShowCardOnScreenEffect(action, self));
            action.appendEffect(
                    new ShutDownDeathStarPowerEffect(action));
            action.appendEffect(
                    new PlaceCardOutOfPlayFromTableEffect(action, self));
            action.appendEffect(
                    new AddUntilEndOfTurnModifierEffect(action,
                            new MovesFreeFromLocationToLocationModifier(self, Filters.your(self), Filters.Death_Star_location, Filters.Death_Star_location),
                            "Makes " + playerId + "'s movement between Death Star locations free this turn"));
            return Collections.singletonList(action);
        }
        // Allow The Ship To Leave
        return super.getGameTextRequiredAfterTriggers(game, effectResult, self, gameTextSourceCardId);
    }
}
