package com.gempukku.swccgo.cards.set106.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_106_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("falcon", "1_143");
                    put("pilot", "1_27");
                }},
                new HashMap<>() {{
                    put("corulag", "106_12");
                    put("tie", "1_303");
                    put("tiepilot", "1_180");
                    put("stormtrooper", "1_194");
                    put("guard", "1_181");
                    put("vader", "1_168");
                    put("bib", "6_98");
                    put("mosespa", "11_93");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CorulagStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("corulag").getBlueprint();

        assertEquals("Corulag", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.OTSD, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PREMIUM);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void CorulagHasTwoDarkAndOneLightForceIcons() {
        var scn = GetScenario();
        var corulag = scn.GetDSCard("corulag");

        scn.StartGame();
        scn.MoveLocationToTable(corulag);
        assertEquals(2, scn.GetDSIconsOnLocation(corulag));
        assertEquals(1, scn.GetLSIconsOnLocation(corulag));
    }

    /** Corulag is on table, controlled by Dark Side if asked. */
    private void Setup(VirtualTableScenario scn, boolean darkControls) {
        var corulag = scn.GetDSCard("corulag");
        scn.StartGame();
        scn.MoveLocationToTable(corulag);
        if (darkControls) {
            scn.MoveCardsToLocation(corulag, scn.GetDSCard("tie"));
            scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("tiepilot"));
        }
    }

    @Test
    public void CorulagAddsOneToPowerAndForfeitOfNonUniqueImperialsWhileYouControl() {
        var scn = GetScenario();
        //test1: a non-unique Imperial
        //test2: not a unique Imperial, not your alien, not the opponent's Rebel
        var trooper = scn.GetLSCard("trooper");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var vader = scn.GetDSCard("vader");
        var bib = scn.GetDSCard("bib");

        Setup(scn, true);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), stormtrooper, vader, bib, trooper);
        assertEquals(2, scn.GetPower(stormtrooper)); //test1
        assertEquals(3, scn.GetForfeit(stormtrooper));
        assertEquals(6, scn.GetPower(vader)); //test2
        assertEquals(8, scn.GetForfeit(vader));
        assertEquals(3, scn.GetPower(bib));
        assertEquals(1, scn.GetPower(trooper));
    }

    @Test
    public void CorulagDoesNotAddToPowerAndForfeitWithoutControl() {
        var scn = GetScenario();
        var stormtrooper = scn.GetDSCard("stormtrooper");

        Setup(scn, false);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), stormtrooper);
        assertEquals(1, scn.GetPower(stormtrooper));
        assertEquals(2, scn.GetForfeit(stormtrooper));
    }

    /** Imperial Trooper Guard ("Cannot move") is at Mos Espa next to Marketplace; it is Dark Side's move phase. */
    private boolean GuardCanMove(VirtualTableScenario scn, boolean darkControls) {
        Setup(scn, darkControls);
        scn.MoveLocationToTable(scn.GetDSCard("mosespa"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("guard"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.AwaitingDSMovePhaseActions());
        return scn.DSMoveAvailable(scn.GetDSCard("guard"));
    }

    @Test
    public void CorulagLetsImperialTrooperGuardsMoveWhileYouControl() {
        var scn = GetScenario();

        assertTrue(GuardCanMove(scn, true));
    }

    @Test
    public void CorulagDoesNotLetImperialTrooperGuardsMoveWithoutControl() {
        var scn = GetScenario();

        assertFalse(GuardCanMove(scn, false));
    }

    /** Light Side controls Corulag with the Falcon. */
    private void LightControls(VirtualTableScenario scn) {
        Setup(scn, false);
        scn.MoveCardsToLocation(scn.GetDSCard("corulag"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("pilot"));
    }

    @Test
    public void CorulagSubtractsOneFromLightSideForceDrainWhileTheyControl() {
        var scn = GetScenario();
        //test1: 2 Dark icons, so 2 - 1
        var corulag = scn.GetDSCard("corulag");

        LightControls(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(corulag);
        scn.PassAllResponses();
        assertEquals(1, scn.GetForceDrainTotal()); //test1
    }

    @Test
    public void CorulagDoesNotSubtractFromDarkSideForceDrain() {
        var scn = GetScenario();
        var corulag = scn.GetDSCard("corulag");

        Setup(scn, true);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(corulag);
        scn.PassAllResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }
}
