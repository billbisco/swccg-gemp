package com.gempukku.swccgo.cards.set1109.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfTurnModifierEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardToTargetFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.DeploysFreeModifier;
import com.gempukku.swccgo.logic.modifiers.MayDeployToTargetModifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.PassthruEffect;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Title: Dreaded Imperial Starfleet (V)
 * Text state: o (Original Virtual Set 9 slip (May 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Any TIE squadron for -2 Force; TIE Assault Squadron is free.
 */
public class Card1109_032o extends Card1109_032 {
    public Card1109_032o() {
        super();
        setGameText("Deploy on table. When you deploy an Imperial-Class Star Destroyer, you may [download] a TIE Squadron (for -2) to same location (TIE Assault Squadron deploys free and need not replace anything). Your capital starships deploy -2 (to a minimum of 3) to battlegrounds while you have more systems on table than opponent. [Immune to Alter]");
        setTextState(new TextState("1109_32", "Printed",
                "Original Virtual Set 9 slip (May 2005)",
                LocalDate.of(2005, 5, 1), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.OVS__DREADED_IMPERIAL_STARFLEET__DEPLOY_SQUADRON;

        if (TriggerConditions.justDeployed(game, effectResult, playerId, Filters.Imperial_class_Star_Destroyer)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId)
                && effectResult instanceof PlayCardResult) {
            final PhysicalCard starDestroyer = ((PlayCardResult) effectResult).getPlayedCard();
            if (starDestroyer != null) {
                final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, playerId, gameTextSourceCardId, gameTextActionId);
                action.setText("Deploy a squadron there");
                action.setActionMsg("Deploy a TIE squadron for -2 Force to same location as " + GameUtils.getCardLink(starDestroyer) + " from Reserve Deck");
                // one card, though it counts as several TIEs
                final Filter squadrons = new Filter() {
                    @Override
                    public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                        return Filters.squadron.accepts(gameState, modifiersQuerying, physicalCard) && Filters.TIE.accepts(gameState, modifiersQuerying, physicalCard);
                    }
                };
                // "No replacement necessary": only while this download resolves.
                final boolean[] downloading = {false};
                MayDeployToTargetModifier allowSquadron = new MayDeployToTargetModifier(self, Filters.TIE_Assault_Squadron,
                        Filters.sameLocation(starDestroyer));
                allowSquadron.appendCondition(new Condition() {
                    @Override
                    public boolean isFulfilled(GameState gameState, ModifiersQuerying modifiersQuerying) {
                        return downloading[0];
                    }
                });
                action.appendEffect(new AddUntilEndOfTurnModifierEffect(action, allowSquadron, null));
                DeploysFreeModifier freeSquadron = new DeploysFreeModifier(self, Filters.TIE_Assault_Squadron);
                freeSquadron.appendCondition(new Condition() {
                    @Override
                    public boolean isFulfilled(GameState gameState, ModifiersQuerying modifiersQuerying) {
                        return downloading[0];
                    }
                });
                action.appendEffect(new AddUntilEndOfTurnModifierEffect(action, freeSquadron, null));
                action.appendEffect(
                        new PassthruEffect(action) {
                            @Override
                            protected void doPlayEffect(SwccgGame game) {
                                downloading[0] = true;
                            }
                        });
                action.appendEffect(
                        new DeployCardToTargetFromReserveDeckEffect(action, squadrons,
                                Filters.sameLocation(starDestroyer), -2, true));
                action.appendEffect(
                        new PassthruEffect(action) {
                            @Override
                            protected void doPlayEffect(SwccgGame game) {
                                downloading[0] = false;
                            }
                        });
                return Collections.singletonList(action);
            }
        }
        return null;
    }
}
