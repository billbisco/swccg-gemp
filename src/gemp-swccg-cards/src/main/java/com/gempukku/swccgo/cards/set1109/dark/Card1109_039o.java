package com.gempukku.swccgo.cards.set1109.dark;

import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.PutCardFromLostPileInUsedPileEffect;
import com.gempukku.swccgo.logic.modifiers.ForfeitValueToUseWhenForfeitedModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.LostFromTableResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Inconsequential Losses (V)
 * Text state: o (Original Virtual Set 9 slip (May 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Every non-lightsaber weapon, opponent's too, is forfeit = 3 and goes to its owner's Used Pile when lost for any reason.
 */
public class Card1109_039o extends Card1109_039 {
    public Card1109_039o() {
        super();
        setGameText("Deploy on table. Once during your deploy phase, if you just deployed a vehicle or starship, you may [download] a weapon (for free) that deploys on that vehicle or starship. Weapons (except lightsabers) are forfeit = 3 and are placed in owner's Used Pile when lost. [Immune to Alter]");
        setTextState(new TextState("1109_39", "Printed",
                "Original Virtual Set 9 slip (May 2005)",
                LocalDate.of(2005, 5, 1), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new ForfeitValueToUseWhenForfeitedModifier(self, Filters.and(Filters.weapon, Filters.not(Filters.lightsaber)), 3));
        return modifiers;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(final SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<RequiredGameTextTriggerAction> actions = new LinkedList<RequiredGameTextTriggerAction>();
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        // Check condition(s)
        final PhysicalCard lost = TriggerConditions.justLost(game, effectResult, Filters.and(Filters.weapon, Filters.not(Filters.lightsaber))) ? ((LostFromTableResult) effectResult).getCard() : null;
        GameTextActionId id1 = GameTextActionId.OTHER_CARD_ACTION_1;
        if (lost != null) {
            final RequiredGameTextTriggerAction action1 = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, id1);
            action1.setText("Place weapon in owner's Used Pile");
            action1.appendEffect(
                    new PutCardFromLostPileInUsedPileEffect(action1, lost.getOwner(), lost, true));
            actions.add(action1);
        }
        return actions;
    }
}
