package com.gempukku.swccgo.cards.set1109.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.actions.ObjectiveDeployedTriggerAction;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.SpotOverride;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.DeploymentRestrictionsOption;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.FlipCardEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardToLocationFromReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.DefenseValueModifier;
import com.gempukku.swccgo.logic.modifiers.DeployCostToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.ForceGenerationModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToTitleModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotPlayModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;
import com.gempukku.swccgo.logic.modifiers.SpecialFlagModifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Watch Your Step (V)
 * Text state: o (Original Virtual Set 9 slip (May 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Different set-up and limits, takes cards into hand instead of deploying them, and any two Corellia battleground sites you control flip it.
 */
public class Card1109_024o extends Card1109_024 {
    public Card1109_024o() {
        super();
        setGameText("Deploy Corellia and one unpiloted freighter there, with a Corellian pilot aboard. May deploy Corellian Engineering Corporation and/or Leebo. For remainder of game Corellian locations are immune to No Escape and non-Corellians deploy +3 there. Your Force generation at Corellia system is +2. You may not play Tusken Breath Mask, and your starfighters are defense value +2. While this side up, once per turn, may [upload] No Questions Asked, Kessel, or any ◊ site. You may not 'peek' at cards. Flip this card if you occupy Corellia system and control 2 Corellia battleground sites.");
        setTextState(new TextState("1109_24", "Printed",
                "Original Virtual Set 9 slip (May 2005)",
                LocalDate.of(2005, 5, 1), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected ObjectiveDeployedTriggerAction getGameTextWhenDeployedAction(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        ObjectiveDeployedTriggerAction action = new ObjectiveDeployedTriggerAction(self);
        action.appendRequiredEffect(
                new DeployCardFromReserveDeckEffect(action, Filters.Corellia_system, true, false) {
                    @Override
                    public String getChoiceText() {
                        return "Choose Corellia system to deploy";
                    }
                });
        action.appendRequiredEffect(
                new DeployCardToLocationFromReserveDeckEffect(action, Filters.and(Filters.unpiloted, Filters.freighter), Filters.Corellia_system, true,
                        DeploymentRestrictionsOption.allowToDeployUnpilotedToSystemOrSector(),false) {
                    @Override
                    public String getChoiceText() {
                        return "Choose unpiloted freighter to deploy to Corellia system";
                    }
                });
        action.appendRequiredEffect(
                new DeployCardToLocationFromReserveDeckEffect(action, Filters.and(Filters.Corellian, Filters.pilot), Filters.Corellia_system, true, false) {
                    @Override
                    public String getChoiceText() {
                        return "Choose Corellian pilot to deploy";
                    }
                });
        action.appendOptionalEffect(
                new DeployCardFromReserveDeckEffect(action, Filters.Corellian_Engineering_Corporation, true, false) {
                    @Override
                    public String getChoiceText() {
                        return "Choose Corellian Engineering Corporation to deploy";
                    }
                });
        action.appendOptionalEffect(
                new DeployCardFromReserveDeckEffect(action, Filters.Leebo, true, false) {
                    @Override
                    public String getChoiceText() {
                        return "Choose Leebo to deploy";
                    }
                });
        return action;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        String playerId = self.getOwner();

        // Check condition(s)
        if (TriggerConditions.isTableChanged(game, effectResult)
                && GameConditions.canBeFlipped(game, self)
                && GameConditions.occupies(game, playerId, Filters.Corellia_system)
                && GameConditions.controls(game, playerId, 2, SpotOverride.INCLUDE_EXCLUDED_FROM_BATTLE, Filters.and(Filters.Corellia_site, Filters.battleground))) {

            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            action.setSingletonTrigger(true);
            action.setText("Flip");
            action.setActionMsg(null);
            // Perform result(s)
            action.appendEffect(
                    new FlipCardEffect(action, self));
            return Collections.singletonList(action);
        }
        return null;
    }

    /** "For remainder of game" */
    static List<Modifier> remainderOfGame(PhysicalCard self) {
        String playerId = self.getOwner();
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new ImmuneToTitleModifier(self, Filters.Corellia_location, Title.No_Escape));
        modifiers.add(new DeployCostToLocationModifier(self, Filters.and(Filters.character, Filters.not(Filters.Corellian)), 3, Filters.Corellia_location));
        modifiers.add(new ForceGenerationModifier(self, Filters.Corellia_system, 2, playerId));
        modifiers.add(new MayNotPlayModifier(self, Filters.Tusken_Breath_Mask, playerId));
        modifiers.add(new DefenseValueModifier(self, Filters.and(Filters.your(self), Filters.starfighter), 2));
        return modifiers;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.addAll(remainderOfGame(self));
        modifiers.add(new SpecialFlagModifier(self, ModifierFlag.LEGACY__MAY_NOT_PEEK, playerId));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
        GameTextActionId id1 = GameTextActionId.EARLIER_VERSION__SEARCH_1;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, id1)
                && GameConditions.canTakeCardsIntoHandFromReserveDeck(game, playerId, self, id1)) {
            final TopLevelGameTextAction action1 = new TopLevelGameTextAction(self, gameTextSourceCardId, id1);
            action1.setText("Take No Questions Asked, Kessel, or a <> site into hand from Reserve Deck");
            action1.appendUsage(
                    new OncePerTurnEffect(action1));
            action1.appendEffect(
                    new TakeCardIntoHandFromReserveDeckEffect(action1, playerId, Filters.or(Filters.title(Title.No_Questions_Asked), Filters.Kessel_system, Filters.and(Filters.uniqueness(Uniqueness.DIAMOND_1), Filters.site)), true));
            actions.add(action1);
        }
        return actions;
    }
}
