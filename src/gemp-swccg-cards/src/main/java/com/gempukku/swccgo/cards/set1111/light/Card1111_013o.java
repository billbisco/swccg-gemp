package com.gempukku.swccgo.cards.set1111.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.TwicePerGameEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.AddsPowerToPilotedBySelfModifier;
import com.gempukku.swccgo.logic.modifiers.DefenseValueModifier;
import com.gempukku.swccgo.logic.modifiers.DestinyModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Padmé Naberrie (V)
 * Text state: o (Original Virtual Set 11 slip (24 December 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Non-Jedi Skywalkers are defense value and destiny +2; twice per game, at any time, takes one into hand for free.
 */
public class Card1111_013o extends Card1111_013 {
    public Card1111_013o() {
        super();
        setGameText("[Pilot] 1. Each non-Jedi Skywalker is defense value and destiny +2. Twice per game, you may [upload] a non-Jedi Skywalker. At end of opponent's turn, opponent loses 1 Force for each Skywalker at a battleground (reduce total by 1 if Vader on table).");
        setTextState(new TextState("1111_13", "Printed",
                "Original Virtual Set 11 slip (24 December 2005)",
                LocalDate.of(2005, 12, 24), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new AddsPowerToPilotedBySelfModifier(self, 1));
        modifiers.add(new DefenseValueModifier(self, Filters.and(Filters.Skywalker, Filters.not(Filters.Jedi)), 2));
        modifiers.add(new DestinyModifier(self, Filters.and(Filters.Skywalker, Filters.not(Filters.Jedi)), 2));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
        GameTextActionId id1 = GameTextActionId.EARLIER_VERSION__SEARCH_ONCE_PER_GAME_1;
        if (GameConditions.isTwicePerGame(game, self, id1)
                && GameConditions.canTakeCardsIntoHandFromReserveDeck(game, playerId, self, id1)) {
            final TopLevelGameTextAction action1 = new TopLevelGameTextAction(self, gameTextSourceCardId, id1);
            action1.setText("Take non-Jedi Skywalker into hand from Reserve Deck");
            action1.appendUsage(
                    new TwicePerGameEffect(action1));
            action1.appendEffect(
                    new TakeCardIntoHandFromReserveDeckEffect(action1, playerId, Filters.and(Filters.Skywalker, Filters.not(Filters.Jedi)), true));
            actions.add(action1);
        }
        return actions;
    }

    /** "each Skywalker at a battleground": also one of opponent's. */
    @Override
    protected int countSkywalkers(SwccgGame game, PhysicalCard self, String playerId) {
        return Filters.countActive(game, self, Filters.and(Filters.Skywalker, Filters.at(Filters.battleground)));
    }
}
