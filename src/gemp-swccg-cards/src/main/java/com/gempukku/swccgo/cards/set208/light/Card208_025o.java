package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.cards.actions.ObjectiveDeployedTriggerAction;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfGameModifierEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardToTargetFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.MayNotDeployModifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextModifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.List;

/**
 * Set: Set 8
 * Text state: 208_25o (docs/legacy-versions.md "Text states")
 * <p>
 * He Is The Chosen One as first published: starts with Jedi Council Chamber; bars only [Episode I] Jedi (except Yoda) and
 * [Episode I] padawans; limits Bring Him Before Me; no re-circulating and nothing about Emperor's Power.
 */
public class Card208_025o extends Card208_025 {
    public Card208_025o() {
        setGameText("Deploy Jedi Council Chamber (with Prophecy Of The Force there), Ewok Village, and I Feel The Conflict. For remainder of game, you may not deploy [Episode I] Jedi (except Yoda) or [Episode I] padawans. Luke may not be captured by Bring Him Before Me unless there are 2 or more cards stacked on Insignificant Rebellion during any move phase. While this side up, you may initiate battles for free. Flip this card if Luke (or a Jedi) at a battleground site and opponent has no characters of ability > 4 at battleground sites.");
        setTextState(new TextState("208_25", "Printed",
                "PC card images uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 8 released 30 November 2017",
                LocalDate.of(2017, 11, 30), LocalDate.of(2021, 3, 14)));
    }

    @Override
    protected ObjectiveDeployedTriggerAction getGameTextWhenDeployedAction(String playerId, SwccgGame game, PhysicalCard self, int gameTextSourceCardId) {
        ObjectiveDeployedTriggerAction action = new ObjectiveDeployedTriggerAction(self);
        action.appendRequiredEffect(
                new DeployCardFromReserveDeckEffect(action, Filters.Jedi_Council_Chamber, true, false) {
                    @Override
                    public String getChoiceText() {
                        return "Choose Jedi Council Chamber to deploy";
                    }
                });
        action.appendRequiredEffect(
                new DeployCardToTargetFromReserveDeckEffect(action, Filters.Prophecy_Of_The_Force, Filters.Jedi_Council_Chamber, true, false) {
                    @Override
                    public String getChoiceText() {
                        return "Choose Prophecy Of The Force to deploy";
                    }
                });
        action.appendRequiredEffect(
                new DeployCardFromReserveDeckEffect(action, Filters.Ewok_Village, true, false) {
                    @Override
                    public String getChoiceText() {
                        return "Choose Ewok Village to deploy";
                    }
                });
        action.appendRequiredEffect(
                new DeployCardFromReserveDeckEffect(action, Filters.I_Feel_The_Conflict, true, false) {
                    @Override
                    public String getChoiceText() {
                        return "Choose I Feel The Conflict to deploy";
                    }
                });
        return action;
    }

    @Override
    protected RequiredGameTextTriggerAction getGameTextAfterDeploymentCompletedAction(String playerId, SwccgGame game, final PhysicalCard self, final int gameTextSourceCardId) {
        RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
        action.appendEffect(
                new AddUntilEndOfGameModifierEffect(action,
                        new MayNotDeployModifier(self, Filters.and(Icon.EPISODE_I, Filters.or(Filters.and(Filters.Jedi, Filters.except(Filters.Yoda)), Filters.padawan)), playerId), null));
        // Luke may be captured by Bring Him Before Me only in a move phase with two cards stacked on Insignificant Rebellion
        Condition mayNotCaptureLuke = new Condition() {
            @Override
            public boolean isFulfilled(GameState gameState, ModifiersQuerying modifiersQuerying) {
                if (gameState.getCurrentPhase() != Phase.MOVE)
                    return true;
                PhysicalCard insignificantRebellion = Filters.findFirstFromAllOnTable(gameState.getGame(), Filters.Insignificant_Rebellion);
                return insignificantRebellion == null || gameState.getStackedCards(insignificantRebellion).size() < 2;
            }
        };
        action.appendEffect(
                new AddUntilEndOfGameModifierEffect(action,
                        new ModifyGameTextModifier(self, Filters.Bring_Him_Before_Me, mayNotCaptureLuke, ModifyGameTextType.BRING_HIM_BEFORE_ME__MAY_NOT_CAPTURE_LUKE), null));
        return action;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(String playerId, SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }
}
