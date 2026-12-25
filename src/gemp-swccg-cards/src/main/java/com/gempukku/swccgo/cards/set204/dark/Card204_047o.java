package com.gempukku.swccgo.cards.set204.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.WhileInPlayData;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromUsedPileEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.PassthruEffect;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Set: Set 4
 * Text state: 204_47o (docs/legacy-versions.md "Text states")
 * <p>
 * Bow To The First Order as first published: the character may deploy to any battleground, not only an [Episode VII] one.
 */
public class Card204_047o extends Card204_047 {
    public Card204_047o() {
        setGameText("Deploy on table. Once per game, may [upload] Finalizer. Once per character, when you deploy Hux, Kylo, Phasma, or Snoke to a battleground, may take any one card from Used Pile into hand; reshuffle. [Immune to Alter.]");
        setTextState(new TextState("204_47", "Printed",
                "PC card image uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 4 released 29 June 2016",
                LocalDate.of(2016, 6, 29), LocalDate.of(2021, 12, 18)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(String playerId, final SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.BOW_TO_THE_FIRST_ORDER__UPLOAD_CARD_FROM_USED_PILE;

        // Check condition(s)
        if (TriggerConditions.justDeployedTo(game, effectResult, playerId, Filters.and(Filters.character, Filters.or(Filters.Hux, Filters.Kylo, Filters.Phasma, Filters.Snoke)), Filters.battleground)
                && GameConditions.canTakeCardsIntoHandFromUsedPile(game, playerId, self, gameTextActionId)) {
            Set<String> characterNamesAlreadyUsed = self.getWhileInPlayData() != null ? self.getWhileInPlayData().getTextValues() : null;
            if (characterNamesAlreadyUsed == null) {
                characterNamesAlreadyUsed = new HashSet<String>();
            }
            PhysicalCard cardDeployed = ((PlayCardResult) effectResult).getPlayedCard();
            final List<String> characterNamesToUse = new ArrayList<String>();
            if (Filters.Hux.accepts(game, cardDeployed) && !characterNamesAlreadyUsed.contains("Hux")) {
                characterNamesToUse.add("Hux");
            }
            if (Filters.Kylo.accepts(game, cardDeployed) && !characterNamesAlreadyUsed.contains("Kylo")) {
                characterNamesToUse.add("Kylo");
            }
            if (Filters.Phasma.accepts(game, cardDeployed) && !characterNamesAlreadyUsed.contains("Phasma")) {
                characterNamesToUse.add("Phasma");
            }
            if (Filters.Snoke.accepts(game, cardDeployed) && !characterNamesAlreadyUsed.contains("Snoke")) {
                characterNamesToUse.add("Snoke");
            }
            if (!characterNamesToUse.isEmpty()) {

                final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
                action.setText("Take card into hand from Used Pile");
                action.setActionMsg("Take any card from Used Pile into hand");
                // Update usage limit(s)
                action.appendUsage(
                        new PassthruEffect(action) {
                            @Override
                            protected void doPlayEffect(SwccgGame game) {
                                Set<String> characterNamesAlreadyUsed = self.getWhileInPlayData() != null ? self.getWhileInPlayData().getTextValues() : null;
                                if (characterNamesAlreadyUsed == null) {
                                    self.setWhileInPlayData(new WhileInPlayData(new HashSet<String>()));
                                    characterNamesAlreadyUsed = self.getWhileInPlayData().getTextValues();
                                }
                                characterNamesAlreadyUsed.addAll(characterNamesToUse);
                            }
                        });
                // Perform result(s)
                action.appendEffect(
                        new TakeCardIntoHandFromUsedPileEffect(action, playerId, true));
                return Collections.singletonList(action);
            }
        }
        return null;
    }
}
