package com.gempukku.swccgo.cards.set1109.light;

import com.gempukku.swccgo.logic.modifiers.IgnoresGameTextPreventingMovementModifier;
import com.gempukku.swccgo.cards.AbstractRebel;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.GameTextAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfGameTextActionModifierEffect;
import com.gempukku.swccgo.logic.effects.StackActionEffect;
import com.gempukku.swccgo.logic.modifiers.AddsPowerToPilotedBySelfModifier;
import com.gempukku.swccgo.logic.modifiers.DeploysFreeToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.EachWeaponDestinyForWeaponFiredByModifier;
import com.gempukku.swccgo.logic.modifiers.ExtraForceCostToFireWeaponModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

import java.time.LocalDate;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Luke Skywalker, Rebel Scout (V)
 * Text state: o (Original Virtual Set 9 slip (May 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Deploys free to Endor; opponent uses 2 Force to fire a weapon at his location; while he is alone at an Endor site, opponent's Imperials on Endor that have not moved by the end of their move phase move toward him for free. No retrieval.
 */
public class Card1109_013o extends AbstractRebel {
    public Card1109_013o() {
        super(Side.LIGHT, 1, 6, 6, 6, 8, Title.Luke_Skywalker_Rebel_Scout, Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_9, Rarity.V);
        setVirtualSuffix(true);
        setLore("Resourceful scout and member of the Rebel infiltration team assembled to destroy the shield generator. Surrendered to his father so that he would not endanger the mission.");
        setGameText("[Pilot] 2. Deploys free to Endor. Adds 1 to his weapon destiny draws. At same location, opponent must use 2 Force to fire a weapon. While Luke alone at an Endor site, Imperials on Endor must move (for free, and regardless of game text preventing movement) towards Luke's site (if possible). Immune to attrition < 6.");
        addPersona(Persona.LUKE);
        addIcons(Icon.PILOT, Icon.WARRIOR, Icon.DEATH_STAR_II, Icon.REFLECTIONS_II);
        addKeywords(Keyword.SCOUT);
        setTextState(new TextState("1109_13", "Printed",
                "Original Virtual Set 9 slip (May 2005)",
                LocalDate.of(2005, 5, 1), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new DeploysFreeToLocationModifier(self, Filters.Deploys_on_Endor));
        return modifiers;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new AddsPowerToPilotedBySelfModifier(self, 2));
        modifiers.add(new EachWeaponDestinyForWeaponFiredByModifier(self, 1));
        modifiers.add(new ExtraForceCostToFireWeaponModifier(self, Filters.and(Filters.opponents(self), Filters.at(Filters.sameLocation(self))), 2));
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, 6));
        return modifiers;
    }



    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(final SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<RequiredGameTextTriggerAction> actions = new LinkedList<RequiredGameTextTriggerAction>();
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        // Imperials on Endor that have not moved yet and may reach the site by landspeed
        final Filter imperials = Filters.and(Filters.Imperial, Filters.character, Filters.at(Filters.and(Filters.Endor_site, Filters.not(Filters.sameSite(self)))), new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                return !modifiersQuerying.hasPerformedRegularMoveThisTurn(physicalCard)
                        && modifiersQuerying.getSitesBetween(gameState, modifiersQuerying.getLocationHere(gameState, physicalCard), modifiersQuerying.getLocationHere(gameState, self)) != null;
            }
        });
        GameTextActionId id1 = GameTextActionId.OTHER_CARD_ACTION_1;
        if (TriggerConditions.isEndOfOpponentsPhase(game, self, effectResult, Phase.MOVE) && GameConditions.isAlone(game, self) && Filters.at(Filters.Endor_site).accepts(game, self) && Filters.canSpot(Filters.filterActive(game, self, imperials), game, 1, Filters.any)) {
            final RequiredGameTextTriggerAction action1 = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, id1);
            action1.setText("Move Imperials toward Luke");
            final GameTextAction moveAction = action1;
            final Collection<PhysicalCard> imperialsToMove = Filters.filterActive(game, self, imperials);
            action1.appendEffect(
                    new AddUntilEndOfGameTextActionModifierEffect(action1, moveAction, new IgnoresGameTextPreventingMovementModifier(self, Filters.in(imperialsToMove)), null));
            for (final PhysicalCard imperial : imperialsToMove) {
                action1.appendEffect(
                        new PassthruEffect(action1) {
                            @Override
                            protected void doPlayEffect(SwccgGame game) {
                                PhysicalCard lukesSite = game.getModifiersQuerying().getLocationHere(game.getGameState(), self);
                                if (lukesSite == null || !imperials.accepts(game, imperial)) {
                                    return;
                                }
                                Action move = imperial.getBlueprint().getMoveUsingLandspeedAction(opponent, game, imperial, true, 0, false, false, true, false, null, Filters.toward(imperial, lukesSite));
                                if (move != null) {
                                    moveAction.appendEffect(
                                            new StackActionEffect(moveAction, move));
                                }
                            }
                        });
            }
            actions.add(action1);
        }
        return actions;
    }
}
