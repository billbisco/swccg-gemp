package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.cards.conditions.AboardCondition;
import com.gempukku.swccgo.cards.conditions.WithCondition;
import com.gempukku.swccgo.cards.evaluators.ConditionEvaluator;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.OrCondition;
import com.gempukku.swccgo.logic.modifiers.EachWeaponDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Hoth
 * Title: Dack Ralter
 * Text state: o (as printed, November 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Dack Ralter]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed he adds to weapon destiny only aboard a starship (the errata: "anything he is aboard"), or aboard Rogue 1,
 * which the text names (adds 3); with Luke he adds 3 aboard a starship.
 */
public class Card3_004o extends Card3_004 {
    public Card3_004o() {
        super();
        setLore("Born in an Imperial labor camp on Kalist 6. Joined the Rebellion after his escape. Young student of Commander Skywalker. Experienced crack-shot gunner.");
        setGameText("If aboard a starship as a passenger, adds 1 to starship's weapon destiny draws (adds 3 if aboard Rogue 1 or with Luke).");
        setTextState(new TextState("3_4", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new EachWeaponDestinyModifier(self, Filters.any, Filters.and(Filters.or(Filters.starship, Filters.Rogue_1), Filters.hasPassenger(self)),
                new ConditionEvaluator(1, 3, new OrCondition(new AboardCondition(self, Filters.Rogue_1), new WithCondition(self, Filters.Luke)))));
        return modifiers;
    }
}
