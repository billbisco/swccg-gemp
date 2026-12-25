package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.cards.conditions.AboardCondition;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.modifiers.AddsPowerToPilotedBySelfModifier;
import com.gempukku.swccgo.logic.modifiers.EachBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.EachWeaponDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 1
 * Type: Character
 * Title: Wooof
 * Text state: o (Printed; docs/legacy-versions.md "Text states")
 * <p>
 * Original text: the starship need not be piloted. The end date is an upper bound (GEMP changed by 7 October 2022).
 */
public class Card201_027o extends Card201_027 {
    public Card201_027o() {
        super();
        setGameText("[Pilot] 3. May deploy with any cruiser using Combat Response. While aboard an [Independent] starship, opponent's battle and weapon destiny draws here are -1.");
        setTextState(new TextState("201_27", "Printed",
                "PC card image, 8 July 2018 (Holotable 022435b), the earliest found",
                LocalDate.of(2018, 7, 8), LocalDate.of(2022, 10, 7)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String opponent = game.getOpponent(self.getOwner());
        Condition aboardIndependentStarship = new AboardCondition(self, Filters.and(Filters.starship, Icon.INDEPENDENT));

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new AddsPowerToPilotedBySelfModifier(self, 3));
        modifiers.add(new EachBattleDestinyModifier(self, Filters.here(self), aboardIndependentStarship, -1, opponent));
        modifiers.add(new EachWeaponDestinyModifier(self, Filters.and(Filters.opponents(self), Filters.here(self)), aboardIndependentStarship, -1));
        return modifiers;
    }
}
