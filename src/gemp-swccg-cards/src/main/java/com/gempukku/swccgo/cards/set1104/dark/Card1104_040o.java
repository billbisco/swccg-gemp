package com.gempukku.swccgo.cards.set1104.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.actions.ObjectiveDeployedTriggerAction;
import com.gempukku.swccgo.cards.effects.usage.OncePerPhaseEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.effects.FlipCardEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.DeployCostToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToTitleModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotPlayModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.NoForceLossFromCardModifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Imperial Occupation (V)
 * Text state: o (Original Virtual Set 4 slip (4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Prepare For A Surface Attack may start too, Walker Garrison may be played twice, AT-ATs are deploy -1 to Hoth only, Hoth locations are immune to Revolution (which is not canceled), and it takes any AT-AT or Target The Main Generators into hand.
 */
public class Card1104_040o extends Card1104_040 {
    public Card1104_040o() {
        super();
        setGameText("Deploy Hoth system, Ice Plains, and Main Power Generators (Light side). May deploy Imperial Decree and/or Prepare For A Surface Attack. For remainder of game, you may only play Walker Garrison twice and AT-ATs deploy - 1 to Hoth. Revolution does not affect Hoth locations and you may not play Colo Claw Fish. While this side up, once during your control phase, may [upload] an AT-AT, Target The Main Generators, AT-AT Cannon, Death Squadron, or Electro-Rangefinder. Opponent loses no Force to You May Start Your Landing. Flip this card if Main Power Generators is \"blown away.\"");
        setTextState(new TextState("1104_40", "Printed",
                "Original Virtual Set 4 slip (4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected ObjectiveDeployedTriggerAction getGameTextWhenDeployedAction(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        ObjectiveDeployedTriggerAction action = new ObjectiveDeployedTriggerAction(self);
        action.appendRequiredEffect(
                new DeployCardFromReserveDeckEffect(action, Filters.Hoth_system, true, false) {
                    @Override
                    public String getChoiceText() {
                        return "Choose Hoth system to deploy";
                    }
                });
        action.appendRequiredEffect(
                new DeployCardFromReserveDeckEffect(action, Filters.Ice_Plains, true, false) {
                    @Override
                    public String getChoiceText() {
                        return "Choose Ice Plains to deploy";
                    }
                });
        action.appendRequiredEffect(
                new DeployCardFromReserveDeckEffect(action, Filters.Main_Power_Generators, true, false) {
                    @Override
                    public String getChoiceText() {
                        return "Choose Main Power Generators to deploy";
                    }
                });
        action.appendOptionalEffect(
                new DeployCardFromReserveDeckEffect(action, Filters.title(Title.Imperial_Decree), true, false) {
                    @Override
                    public String getChoiceText() {
                        return "Choose Imperial Decree to deploy";
                    }
                });
        action.appendOptionalEffect(
                new DeployCardFromReserveDeckEffect(action, Filters.Prepare_For_A_Surface_Attack, true, false) {
                    @Override
                    public String getChoiceText() {
                        return "Choose Prepare For A Surface Attack to deploy";
                    }
                });
        return action;
    }

    /** "may only play ... twice" */
    static Condition playedTwice(final PhysicalCard self, final Filter filter) {
        return new Condition() {
            @Override
            public boolean isFulfilled(GameState gameState, ModifiersQuerying modifiersQuerying) {
                return Filters.filterCount(modifiersQuerying.getCardsPlayedThisGame(self.getOwner()), gameState.getGame(), 2, filter).size() >= 2;
            }
        };
    }

    static List<Modifier> restrictions(PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new DeployCostToLocationModifier(self, Filters.AT_AT, -1, Filters.Deploys_on_Hoth));
        modifiers.add(new MayNotPlayModifier(self, Filters.title(Title.Colo_Claw_Fish), self.getOwner()));
        modifiers.add(new MayNotPlayModifier(self, Filters.Walker_Garrison, playedTwice(self, Filters.Walker_Garrison), self.getOwner()));
        modifiers.add(new ImmuneToTitleModifier(self, Filters.Hoth_location, Title.Revolution));
        return modifiers;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.addAll(restrictions(self));
        modifiers.add(new NoForceLossFromCardModifier(self, Filters.title(Title.You_May_Start_Your_Landing), opponent));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
        GameTextActionId id1 = GameTextActionId.EARLIER_VERSION__SEARCH_1;
        if (GameConditions.isOnceDuringYourPhase(game, self, playerId, gameTextSourceCardId, id1, Phase.CONTROL)
                && GameConditions.canTakeCardsIntoHandFromReserveDeck(game, playerId, self, id1)) {
            final TopLevelGameTextAction action1 = new TopLevelGameTextAction(self, gameTextSourceCardId, id1);
            action1.setText("Take AT-AT, Target The Main Generators, AT-AT Cannon, Death Squadron, or Electro-Rangefinder into hand from Reserve Deck");
            action1.appendUsage(
                    new OncePerPhaseEffect(action1));
            action1.appendEffect(
                    new TakeCardIntoHandFromReserveDeckEffect(action1, playerId, Filters.or(Filters.AT_AT, Filters.title("Target The Main Generators"), Filters.title(Title.AT_AT_Cannon), Filters.title(Title.Death_Squadron), Filters.title("Electro-Rangefinder")), true));
            actions.add(action1);
        }
        return actions;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredBeforeTriggers(SwccgGame game, Effect effect, PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(final SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<RequiredGameTextTriggerAction> actions = new LinkedList<RequiredGameTextTriggerAction>();
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        GameTextActionId id2 = GameTextActionId.OTHER_CARD_ACTION_2;
        if (TriggerConditions.isBlownAwayLastStep(game, effectResult, Filters.title(Title.Main_Power_Generators, true)) && GameConditions.canBeFlipped(game, self)) {
            final RequiredGameTextTriggerAction action2 = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, id2);
            action2.setText("Flip");
            action2.appendEffect(
                    new FlipCardEffect(action2, self));
            actions.add(action2);
        }
        return actions;
    }
}
