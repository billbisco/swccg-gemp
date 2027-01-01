package com.gempukku.swccgo.cards.set205.light;

import com.gempukku.swccgo.cards.AbstractPermanentAboard;
import com.gempukku.swccgo.cards.AbstractPermanentPilot;
import com.gempukku.swccgo.cards.AbstractStarfighter;
import com.gempukku.swccgo.cards.conditions.AtCondition;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.AttemptToBlowAwayDeathStarIITotalModifier;
import com.gempukku.swccgo.logic.modifiers.EpicEventCalculationTotalModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToTitleModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * Set 5: Han, Chewie, And The Falcon (V)
 * Text state: o (as first published; deploy 5, power 7, maneuver 5, hyperspeed 6) (docs/legacy-versions.md "Text states")
 */
public class Card205_007o extends AbstractStarfighter {
    public Card205_007o() {
        super(Side.LIGHT, 2, 5, 7, null, 5, 6, 8, "Han, Chewie, And The Falcon", Uniqueness.UNIQUE, ExpansionSet.SET_5, Rarity.V);
        setVirtualSuffix(true);
        setComboCard(true);
        setLore("Although temperamental, this trusty hunk of junk always seems to perform for its proud owner and his Wookiee co-pilot when needed the most.");
        setGameText("Permanent pilots are •Han and •Chewie, who provide total ability of 5. Attempts here to \"blow away\" any Death Star are +2. Immune to Come With Me, Lateral Damage, Life Debt, and attrition < 6.");
        addPersona(Persona.FALCON);
        addIcons(Icon.REFLECTIONS_III, Icon.NAV_COMPUTER, Icon.SCOMP_LINK, Icon.VIRTUAL_SET_5);
        addIcon(Icon.PILOT, 2);
        addModelType(ModelType.HEAVILY_MODIFIED_LIGHT_FREIGHTER);
        setTextState(new TextState("205_7", "Printed",
                "PC card image by 8 July 2018 (Holotable 022435b)",
                LocalDate.of(2018, 7, 8), LocalDate.of(2020, 3, 22)));
    }

    @Override
    protected List<? extends AbstractPermanentAboard> getGameTextPermanentsAboard() {
        List<AbstractPermanentAboard> permanentsAboard = new ArrayList<>();
        permanentsAboard.add(new AbstractPermanentPilot(Persona.HAN, 3) {
        });
        permanentsAboard.add(new AbstractPermanentPilot(Persona.CHEWIE, 2) {
        });
        return permanentsAboard;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new EpicEventCalculationTotalModifier(self, Filters.Attack_Run, new AtCondition(self, Filters.Death_Star_location), 2));
        modifiers.add(new AttemptToBlowAwayDeathStarIITotalModifier(self, new AtCondition(self, Filters.partOfSystem(Title.Death_Star_II)), 2));
        modifiers.add(new ImmuneToTitleModifier(self, Title.Come_With_Me));
        modifiers.add(new ImmuneToTitleModifier(self, Title.Lateral_Damage));
        modifiers.add(new ImmuneToTitleModifier(self, Title.Life_Debt));
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, 6));
        return modifiers;
    }
}
