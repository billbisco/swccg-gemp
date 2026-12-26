package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfGameModifierEffect;
import com.gempukku.swccgo.logic.effects.SendMessageEffect;
import com.gempukku.swccgo.logic.effects.ShowCardOnScreenEffect;
import com.gempukku.swccgo.logic.modifiers.DestinyModifier;
import com.gempukku.swccgo.logic.modifiers.KeywordModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 11
 * Type: Effect
 * Title: Quietly Observing (V)
 * Text state: o1 (PC-E1, 22 March 2020; docs/legacy-versions.md "Text states")
 * <p>
 * PC-E1: Aurra, Bossk, and Cad are destiny +2 (the current card: assassins alone are power +1), and the revealed
 * aliens are always Black Sun agents (the current card: only with your [Reflections II] objective). The remaster
 * of 29 March 2023 (PC-E2) prints the same words.
 * Superseded by the Players Committee errata sheet (30 December 2024).
 */
public class Card211_010o1 extends Card211_010 {
    public Card211_010o1() {
        super();
        setGameText("Deploy on table. Aurra, Bossk, and Cad are destiny +2. Once per game, may reveal up to two unique (•) aliens from hand and/or Reserve Deck (reshuffle); for remainder of game, those cards are assassins and Black Sun agents. [Immune to Alter.]");
        removeIcon(Icon.EPISODE_I);
        setTextState(new TextState("211_10", "PC-E1",
                "Players Committee \"Current Rulings and Errata\", 22 March 2020 (Tweak Set); the card image is of 12 May 2020",
                LocalDate.of(2020, 3, 22), LocalDate.of(2024, 12, 30)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new DestinyModifier(self, Filters.or(Filters.Aurra, Filters.Bossk, Filters.Cad,
                Filters.hasPermanentAboard(Filters.persona(Persona.AURRA)),
                Filters.hasPermanentAboard(Filters.persona(Persona.BOSSK)),
                Filters.hasPermanentAboard(Filters.persona(Persona.CAD))), 2));
        return modifiers;
    }

    @Override
    protected void appendEffects(SwccgGame game, PhysicalCard self, PhysicalCard selectedCard, TopLevelGameTextAction action, boolean fromReserveDeck) {
        Filter sameCard = Filters.sameTitleAs(selectedCard, true);
        action.appendEffect(
                new ShowCardOnScreenEffect(action, selectedCard));
        action.appendEffect(
                new SendMessageEffect(action, self.getOwner() + " reveals " + GameUtils.getCardLink(selectedCard) + " from " + (fromReserveDeck ? "Reserve Deck" : "hand")));
        action.appendEffect(
                new AddUntilEndOfGameModifierEffect(action,
                        new KeywordModifier(self, sameCard, Keyword.ASSASSIN), GameUtils.getCardLink(selectedCard) + " is an assassin for remainder of game"));
        action.appendEffect(
                new AddUntilEndOfGameModifierEffect(action,
                        new KeywordModifier(self, sameCard, Keyword.BLACK_SUN_AGENT), GameUtils.getCardLink(selectedCard) + " is a Black Sun agent for remainder of game"));
    }
}
