package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.cards.conditions.OnTableCondition;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.modifiers.HyperspeedModifier;
import com.gempukku.swccgo.logic.modifiers.IconModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToTitleModifier;
import com.gempukku.swccgo.logic.modifiers.ManeuverModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set 1: R2-D2 (Artoo-Detoo) (V)
 * Text state: o2 (PC-E2; deploy 2, "with a Scomp link") (docs/legacy-versions.md "Text states")
 */
public class Card201_006o2 extends Card201_006 {
    public Card201_006o2() {
        super();
        setGameText("While aboard a starfighter, adds 2 to power, maneuver, and hyperspeed. While with a Scomp link, adds one [Light Side] icon here. Immune to Fire Extinguisher and Restraining Bolt.");
        setTextState(new TextState("201_6", "PC-E2",
                "Players Committee \"Errata Sheet 2020 October\", official text as of 15 October 2020; the card image is of 14 October 2020 (also the redrawn image PC-E3 of the same day)",
                LocalDate.of(2020, 10, 15), LocalDate.of(2021, 9, 21)));
    }

    /** "With a Scomp link": at the same location, even if not present there (e.g. aboard an enclosed vehicle). */
    static Filter withScompLink(PhysicalCard self) {
        return Filters.or(Filters.at(Filters.icon(Icon.SCOMP_LINK)), Filters.at_Scomp_Link);
    }

    static List<Modifier> modifiersWithScompLink(PhysicalCard self) {
        List<Modifier> modifiers = modifiers(self, new OnTableCondition(self, Filters.and(self, withScompLink(self))));
        modifiers.add(new ImmuneToTitleModifier(self, Title.Restraining_Bolt));
        return modifiers;
    }

    static List<Modifier> modifiers(PhysicalCard self, Condition scompLinkCondition) {
        Filter starfighterAboard = Filters.and(Filters.starfighter, Filters.hasAboard(self));
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new PowerModifier(self, starfighterAboard, 2));
        modifiers.add(new ManeuverModifier(self, starfighterAboard, 2));
        modifiers.add(new HyperspeedModifier(self, starfighterAboard, 2));
        modifiers.add(new IconModifier(self, Filters.sameLocation(self), scompLinkCondition, Icon.LIGHT_FORCE, 1));
        modifiers.add(new ImmuneToTitleModifier(self, Title.Fire_Extinguisher));
        return modifiers;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        return modifiersWithScompLink(self);
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }
}
