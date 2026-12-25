package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.cards.AbstractAlien;
import com.gempukku.swccgo.cards.conditions.DefendingBattleCondition;
import com.gempukku.swccgo.cards.conditions.PresentAtCondition;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotBeTargetedByWeaponsModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotPlayUnlessImmuneToSpecificTitleModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 16
 * Type: Character
 * Subtype: Alien
 * Title: Grogu
 * Text state: o, as first published (3 September 2021) (docs/legacy-versions.md "Text states")
 * <p>
 * Printed deploy 4 and forfeit 6 (now 3 and 4). While he defends a battle, only Interrupts that are immune to Sense may be played; opponent may not target
 * him with weapons while one of your Mandalorians or non-[Episode I] Jedi present is not 'hit'.
 */
public class Card216_029o extends AbstractAlien {
    public Card216_029o() {
        super(Side.LIGHT, 2, 4, 2, 4, 6, "Grogu", Uniqueness.UNIQUE, ExpansionSet.SET_16, Rarity.V);
        setLore("");
        setGameText("While defending a battle, Interrupts may not be played unless they are [Immune to Sense]. Opponent may not target Grogu with weapons unless each of your Mandalorians and non-[Episode I] Jedi present are 'hit.' Immune to attrition < 3.");
        addPersona(Persona.GROGU);
        addIcons(Icon.VIRTUAL_SET_16);
        setTextState(new TextState("216_29", "Printed",
                "PC card image, 3 September 2021 (Virtual Set 16)",
                LocalDate.of(2021, 9, 3), LocalDate.of(2024, 12, 30)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new MayNotPlayUnlessImmuneToSpecificTitleModifier(self, Filters.Interrupt, new DefendingBattleCondition(self), Title.Sense));
        modifiers.add(new MayNotBeTargetedByWeaponsModifier(self, Filters.persona(Persona.GROGU), new PresentAtCondition(Filters.and(Filters.your(self), Filters.not(Filters.hit), Filters.or(Filters.Mandalorian, Filters.and(Filters.not(Icon.EPISODE_I), Filters.Jedi))), Filters.here(self))));
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, 3));
        return modifiers;
    }
}
