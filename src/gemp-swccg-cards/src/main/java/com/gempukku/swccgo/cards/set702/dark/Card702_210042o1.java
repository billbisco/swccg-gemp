package com.gempukku.swccgo.cards.set702.dark;

import com.gempukku.swccgo.cards.actions.ObjectiveDeployedTriggerAction;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfGameModifierEffect;
import com.gempukku.swccgo.logic.modifiers.ForceGenerationModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToTitleModifier;

import java.time.LocalDate;
import java.util.List;

/**
 * Set: Virtual Modern blanked
 * Type: Objective
 * Former PC id: 210_42 until 15 July 2023
 * Title: Ralltiir Operations / In The Hands Of The Empire (V)
 * Text state: o1 (PC-E1, 8 December 2019; docs/legacy-versions.md "Text states")
 * <p>
 * PC-E1: any Ralltiir system (the current card: [Set 20] Ralltiir), +1 Force generation at every Ralltiir location
 * (the current card: sites), immunity to every Ounee Ta, and [Coruscant] Do They Have A Code Clearance? may be
 * played.
 * Superseded by the Players Committee errata sheet (12 December 2022).
 */
public class Card702_210042o1 extends Card702_210042 {
    public Card702_210042o1() {
        super();
        setGameText("Deploy Ralltiir system. For remainder of game, spaceport sites are immune to Always Thinking With Your Stomach, He Hasn't Come Back Yet, and Ounee Ta. Your Force generation is +1 at each Ralltiir location. While this side up, once per turn, may [download] a site (or non-unique Imperial) to Ralltiir. Flip this card if Imperials control at least three Ralltiir sites and opponent controls no Ralltiir locations.");
        setTextState(new TextState("702_210042", "PC-E1",
                "Players Committee \"December 2019 Errata\" sheet, 8 December 2019, effective immediately; the card image is of 11 January 2021",
                LocalDate.of(2019, 12, 8), LocalDate.of(2022, 12, 12)));
    }

    @Override
    protected ObjectiveDeployedTriggerAction getGameTextWhenDeployedAction(String playerId, SwccgGame game, PhysicalCard self, int gameTextSourceCardId) {
        return deployCardWithObjectiveText(self, Filters.Ralltiir_system, "Ralltiir system");
    }

    @Override
    protected RequiredGameTextTriggerAction getGameTextAfterDeploymentCompletedAction(String playerId, SwccgGame game, final PhysicalCard self, final int gameTextSourceCardId) {
        RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
        for (String title : titlesSpaceportSitesAreImmuneTo()) {
            action.appendEffect(
                    new AddUntilEndOfGameModifierEffect(action,
                            new ImmuneToTitleModifier(self, Filters.spaceport_site, title), null));
        }
        action.appendEffect(
                new AddUntilEndOfGameModifierEffect(action,
                        new ForceGenerationModifier(self, Filters.Ralltiir_location, 1, playerId), null));
        return action;
    }

    protected List<String> titlesSpaceportSitesAreImmuneTo() {
        return List.of(Title.Always_Thinking_With_Your_Stomach, Title.He_Hasnt_Come_Back_Yet, Title.Ounee_Ta);
    }
}
