package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.DeployCostToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 9
 * Type: Objective
 * Title: They Have No Idea We're Coming / Until We Win, Or The Chances Are Spent
 * Text state: o (Printed, 6 July 2018; docs/legacy-versions.md "Text states")
 * <p>
 * As first printed: as PC-E2 (Card209_029o2), and characters (except Imperials and spies) and vehicles of both
 * players deploy +2 to Scarif sites their owner does not occupy.
 */
public class Card209_029o extends Card209_029o2 {
    public Card209_029o() {
        super();
        setGameText("Deploy Scarif system, Data Vault (with Stardust there), and Massassi War Room. For remainder of game, you may not deploy Jedi. Baze, Chirrut, and Rebel troopers are spies. While this side up, once per turn, may [download] a Rebel starship (except Home One or [Reflections III] Falcon) or a Scarif site. Each player's characters (except Imperials and spies) and vehicles deploy +2 to Scarif sites that player does not occupy. Flip this card if you control two Scarif locations.");
        setTextState(new TextState("209_29", "Printed",
                "PC card image by 8 July 2018 (Virtual Set 9, 6 July 2018)",
                LocalDate.of(2018, 7, 6), LocalDate.of(2019, 9, 26)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        // "Imperials" and "spies" are only excepted among characters
        Filter charactersAndVehicles = Filters.or(Filters.vehicle, Filters.and(Filters.character, Filters.not(Filters.Imperial), Filters.not(Filters.spy)));

        // One sentence, two modifiers: cumulative, so that they are not taken for two copies of the same modifier.
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new DeployCostToLocationModifier(self, Filters.and(Filters.your(playerId), charactersAndVehicles), 2,
                Filters.and(Filters.Scarif_site, Filters.not(Filters.occupies(playerId))), true));
        modifiers.add(new DeployCostToLocationModifier(self, Filters.and(Filters.opponents(self), charactersAndVehicles), 2,
                Filters.and(Filters.Scarif_site, Filters.not(Filters.occupies(opponent))), true));
        return modifiers;
    }
}
