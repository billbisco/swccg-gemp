package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.CancelBattleEffect;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.CancelImmunityToAttritionUntilEndOfBattleEffect;
import com.gempukku.swccgo.logic.effects.ExcludeFromBattleEffect;
import com.gempukku.swccgo.logic.effects.ModifyTotalPowerUntilEndOfBattleEffect;
import com.gempukku.swccgo.logic.effects.PutStackedCardInLostPileEffect;
import com.gempukku.swccgo.logic.effects.RefreshPrintedDestinyValuesEffect;
import com.gempukku.swccgo.logic.effects.SendMessageEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseStackedCardEffect;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.ArtworkCardRevealedResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set 19: The Result Is Often Resentment
 * Text state: o (as first published) (docs/legacy-versions.md "Text states")
 */
public class Card219_001o_BACK extends Card219_001_BACK {
    public Card219_001o_BACK() {
        super();
        setGameText("While this side up, if a battle was just initiated involving an Imperial leader or piloted TIE defender, may 'study' one artwork card. " +
                "If it is a weapon, cancel the battle. Otherwise, if possible, if its printed destiny number is: " +
                "(0-2) opponent's immunity to attrition is canceled; " +
                "(3-4) opponent excludes their character from battle; " +
                "(5+) add 3 to your total power. " +
                "Place artwork card in owner's Lost Pile. " +
                "Flip this card if Thrawn not on table or (except during battle) if no artwork cards on table.");
        setTextState(new TextState("219_1_BACK", "Printed",
                "PC card data for the 10 August 2022 image",
                LocalDate.of(2022, 8, 10), LocalDate.of(2022, 12, 12)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(Card219_001o.mayNotDeployAdmirals(self));
        return modifiers;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, final SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        if (TriggerConditions.battleInitiated(game, effectResult)
                && GameConditions.isDuringBattleWithParticipant(game, Filters.or(Filters.Imperial_leader, Filters.and(Filters.TIE_Defender, Filters.piloted)))
                && GameConditions.canSpot(game, self, Filters.and(Filters.Thrawns_Art_Collection, Filters.hasStacked(Filters.any)))) {
            final String opponent = game.getOpponent(playerId);
            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId);
            action.setOpponentMeant(opponent);
            action.setText("Study artwork");
            action.setActionMsg("Peek at cards stacked on Thrawn's Art Collection and reveal one 'artwork' card");
            action.appendEffect(new ChooseStackedCardEffect(action, playerId, Filters.Thrawns_Art_Collection) {
                @Override
                protected void cardSelected(final PhysicalCard artwork) {
                    game.getGameState().sendMessage("Revealed " + GameUtils.getCardLink(artwork));
                    game.getGameState().showCardOnScreen(artwork);
                    game.getActionsEnvironment().emitEffectResult(
                            new ArtworkCardRevealedResult(artwork));
                    if (Filters.weapon.accepts(game, artwork)) {
                        action.appendEffect(
                                new CancelBattleEffect(action));
                        action.appendEffect(
                                new PutStackedCardInLostPileEffect(action, playerId, artwork, false));
                        return;
                    }
                    action.appendEffect(new RefreshPrintedDestinyValuesEffect(action, artwork) {
                        @Override
                        protected void refreshedPrintedDestinyValues() {
                            float printedDestiny = artwork.getDestinyNumberToUse();
                            action.appendEffect(
                                    new SendMessageEffect(action, "Printed destiny value: " + printedDestiny));
                            if (printedDestiny >= 0 && printedDestiny <= 2) {
                                action.appendEffect(
                                        new CancelImmunityToAttritionUntilEndOfBattleEffect(action, Filters.and(Filters.participatingInBattle, Filters.opponents(playerId)), "Cancel " + opponent + "'s immunity to attrition"));
                            }
                            else if (printedDestiny >= 3 && printedDestiny <= 4) {
                                Filter theirCharacter = Filters.and(Filters.owner(opponent), Filters.character, Filters.participatingInBattle);
                                if (GameConditions.canSpot(game, self, theirCharacter)) {
                                    action.appendEffect(
                                            new ChooseCardOnTableEffect(action, opponent, "Choose your character to exclude from battle", theirCharacter) {
                                                @Override
                                                protected void cardSelected(PhysicalCard character) {
                                                    action.insertEffect(
                                                            new ExcludeFromBattleEffect(action, character));
                                                }
                                            });
                                }
                            }
                            else if (printedDestiny >= 5) {
                                action.appendEffect(
                                        new ModifyTotalPowerUntilEndOfBattleEffect(action, 3, playerId, "Add 3 to your total power"));
                            }
                            action.appendEffect(
                                    new PutStackedCardInLostPileEffect(action, playerId, artwork, false));
                        }
                    });
                }
            });
            return Collections.singletonList(action);
        }
        return null;
    }
}
