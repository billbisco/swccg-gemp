package com.gempukku.swccgo.cards.set106.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_106_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corulag", "106_2");
                    put("falcon", "1_143");
                    put("pilot", "1_27");
                    put("trooper", "1_28");
                    put("guard", "1_26");
                    put("luke", "1_19");
                    put("rennek", "6_35");
                    put("mosespa", "11_43");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                    put("stormtrooper", "1_194");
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
        var card = scn.GetLSCard("corulag").getBlueprint();

        assertEquals("Corulag", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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
    public void CorulagHasOneDarkAndTwoLightForceIcons() {
        var scn = GetScenario();
        var corulag = scn.GetLSCard("corulag");

        scn.StartGame();
        scn.MoveLocationToTable(corulag);
        assertEquals(1, scn.GetDSIconsOnLocation(corulag));
        assertEquals(2, scn.GetLSIconsOnLocation(corulag));
    }

    /** Corulag is on table, controlled by Light Side if asked. */
    private void Setup(VirtualTableScenario scn, boolean lightControls) {
        var corulag = scn.GetLSCard("corulag");
        scn.StartGame();
        scn.MoveLocationToTable(corulag);
        if (lightControls) {
            scn.MoveCardsToLocation(corulag, scn.GetLSCard("falcon"));
            scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("pilot"));
        }
    }

    @Test
    public void CorulagAddsOneToPowerAndForfeitOfNonUniqueRebelsWhileYouControl() {
        var scn = GetScenario();
        //test1: a non-unique Rebel
        //test2: not a unique Rebel, not your alien, not the opponent's Imperial
        var trooper = scn.GetLSCard("trooper");
        var luke = scn.GetLSCard("luke");
        var rennek = scn.GetLSCard("rennek");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        Setup(scn, true);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper, luke, rennek, stormtrooper);
        assertEquals(2, scn.GetPower(trooper)); //test1
        assertEquals(3, scn.GetForfeit(trooper));
        assertEquals(3, scn.GetPower(luke)); //test2
        assertEquals(7, scn.GetForfeit(luke));
        assertEquals(1, scn.GetPower(rennek));
        assertEquals(1, scn.GetPower(stormtrooper));
    }

    @Test
    public void CorulagDoesNotAddToPowerAndForfeitWithoutControl() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");

        Setup(scn, false);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper);
        assertEquals(1, scn.GetPower(trooper));
        assertEquals(2, scn.GetForfeit(trooper));
    }

    /** Rebel Guard ("Cannot move") is at Marketplace next to Mos Espa; it is Light Side's move phase. */
    private boolean GuardCanMove(VirtualTableScenario scn, boolean lightControls) {
        Setup(scn, lightControls);
        scn.MoveLocationToTable(scn.GetLSCard("mosespa"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("guard"));
        scn.EnsureLSForcePile(3);
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.AwaitingLSMovePhaseActions());
        return scn.LSMoveAvailable(scn.GetLSCard("guard"));
    }

    @Test
    public void CorulagLetsRebelGuardsMoveWhileYouControl() {
        var scn = GetScenario();

        assertTrue(GuardCanMove(scn, true));
    }

    @Test
    public void CorulagDoesNotLetRebelGuardsMoveWithoutControl() {
        var scn = GetScenario();

        assertFalse(GuardCanMove(scn, false));
    }

    @Test
    public void CorulagSubtractsOneFromDarkSideForceDrainWhileTheyControl() {
        var scn = GetScenario();
        //test1: 2 Light icons, so 2 - 1
        var corulag = scn.GetLSCard("corulag");
        var destroyer = scn.GetDSCard("destroyer");

        Setup(scn, false);
        scn.MoveCardsToLocation(corulag, destroyer);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(corulag);
        scn.PassAllResponses();
        assertEquals(1, scn.GetForceDrainTotal()); //test1
    }

    @Test
    public void CorulagDoesNotSubtractFromLightSideForceDrain() {
        var scn = GetScenario();
        var corulag = scn.GetLSCard("corulag");

        Setup(scn, true);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(corulag);
        scn.PassAllResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }
}
