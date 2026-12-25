package com.gempukku.swccgo.cards.set202.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.CancelCardActionBuilder;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.conditions.InBattleCondition;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotCancelBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotDrawMoreThanBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotModifyBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.Effect;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set 2: Yoda, Keeper Of The Peace
 * Text state: o (as first published; the lore does not say "Jedi Council member") (docs/legacy-versions.md "Text states")
 */
public class Card202_004o extends Card202_004 {
    public Card202_004o() {
        super();
        setGameText("Deploys -1 to Coruscant. May lose 1 Force to cancel Force Lightning targeting your character present. Neither player may draw more than one battle destiny here (those destiny draws may not be modified or canceled). Immune to attrition.");
        setLore("Yoda calls upon the Force often to try and foresee what destiny has in store.");
        removeKeyword(Keyword.JEDI_COUNCIL_MEMBER);
        setTextState(new TextState("202_4", "Printed",
                "PC card image by 8 July 2018 (Holotable 022435b)",
                LocalDate.of(2018, 7, 8), LocalDate.of(2019, 10, 14)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalBeforeTriggers(final String playerId, SwccgGame game, final Effect effect, final PhysicalCard self, int gameTextSourceCardId) {
        if (TriggerConditions.isPlayingCardTargeting(game, effect, Filters.Force_Lightning, Filters.and(Filters.your(self), Filters.character, Filters.present(self)))
                && GameConditions.canCancelCardBeingPlayed(game, self, effect)) {
            OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId);
            CancelCardActionBuilder.buildCancelCardBeingPlayedAction(action, effect);
            action.appendCost(
                    new LoseForceEffect(action, playerId, 1, true));
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new MayNotModifyBattleDestinyModifier(self, new InBattleCondition(self)));
        modifiers.add(new MayNotCancelBattleDestinyModifier(self, new InBattleCondition(self)));
        modifiers.add(new MayNotDrawMoreThanBattleDestinyModifier(self, new InBattleCondition(self), 1, playerId));
        modifiers.add(new MayNotDrawMoreThanBattleDestinyModifier(self, new InBattleCondition(self), 1, game.getOpponent(playerId)));
        modifiers.add(new ImmuneToAttritionModifier(self));
        return modifiers;
    }
}
