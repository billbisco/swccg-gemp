package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Crossfire */
public class Card_13_063_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sfoils", "7_75"); // S-foils
                    put("flaps", "7_69"); // Maneuvering Flaps
                    put("xwing", "1_146"); // X-wing
                    put("speeder", "3_69"); // Snowspeeder
                    put("kessel", "1_126"); // Kessel
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("defender", "7_308"); // TIE Defender Mark I
                    put("trooper", "1_194"); // Stormtrooper
                    put("blaster", "1_317"); // Imperial Blaster
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("card", "13_63"); // Crossfire
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CrossfireStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Crossfire", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** Power added by S-foils to an X-wing at the system with this Dark Side starship (null: none). */
    private int SFoils(String starship) {
        var scn = GetScenario();
        scn.StartGame();
        var system = scn.GetLSCard("kessel");
        var xwing = scn.GetLSCard("xwing");
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, xwing);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("sfoils"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int power = scn.GetPower(xwing);
        scn.LSUseCardAction(scn.GetLSCard("sfoils"));
        scn.PassAllResponses();
        if (starship != null)
            scn.MoveCardsToLocation(system, scn.GetDSCard(starship));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn.GetPower(xwing) - power;
    }

    @Test
    public void CrossfireSuspendsSFoilsWhereYourStarshipHasManeuverOverThree() {
        assertEquals(2, SFoils(null));
        assertEquals(2, SFoils("tie"));
        assertEquals(0, SFoils("defender"));
    }

    /** Power added by Maneuvering Flaps to a speeder with a stormtrooper, armed or not. */
    private int Flaps(boolean armed) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var speeder = scn.GetLSCard("speeder");
        scn.MoveCardsToLocation(site, speeder, scn.GetDSCard("trooper"));
        scn.BoardAsPilot(speeder, scn.GetLSCard("luke"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("flaps"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int power = scn.GetPower(speeder);
        scn.LSUseCardAction(scn.GetLSCard("flaps"));
        scn.PassAllResponses();
        if (armed)
            scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn.GetPower(speeder) - power;
    }

    @Test
    public void CrossfireSuspendsManeuveringFlapsWhereYouHaveAWeapon() {
        assertEquals(2, Flaps(false));
        assertEquals(0, Flaps(true));
    }
}
