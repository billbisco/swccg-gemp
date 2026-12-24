package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_145_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ltrooper", "1_28");
                }},
                new HashMap<>() {{
                    put("system", "4_145");
                    put("needa", "4_93");
                    put("derdram", "4_98");
                    put("tarkin", "1_179");
                    put("trooper", "1_194");
                    put("gateway", "217_15");
                    put("dining", "5_168");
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
    public void LandoSystemStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("system").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void LandoSystemMovesDagobahCharacterFreeToCloudCitySiteWithoutPresence() {
        var scn = GetScenario();
        //test1: only [Dagobah] characters of ability > 1 may be chosen
        //test2: Dark Side has nobody at the Chasm Walkway, and uses no Force
        var system = scn.GetDSCard("system");
        var needa = scn.GetDSCard("needa");
        var derdram = scn.GetDSCard("derdram");
        var tarkin = scn.GetDSCard("tarkin");
        var dining = scn.GetDSCard("dining");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(dining);
        scn.MoveCardsToLocation(site, needa, derdram, tarkin);
        scn.MoveCardsToDSHand(system);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.DSPlayCard(system);
        assertTrue(scn.DSHasCardChoiceAvailable(needa));
        assertTrue(scn.DSHasCardChoicesNotAvailable(derdram, tarkin)); //test1
        scn.DSChooseCard(needa);
        assertTrue(scn.DSHasCardChoicesAvailable(dining, chasm));
        scn.DSChooseCard(chasm);
        scn.PassAllResponses();
        assertAtLocation(chasm, needa); //test2
        assertInZone(Zone.LOST_PILE, system);
    }

    @Test
    public void LandoSystemOnlyInYourControlPhase() {
        var scn = GetScenario();
        //test1: not in your deploy phase
        //test2: not in the opponent's control phase
        var system = scn.GetDSCard("system");
        var needa = scn.GetDSCard("needa");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, needa);
        scn.MoveCardsToDSHand(system);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(system));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(system)); //test1
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        scn.DSExpectDecision("Choose Control action");
        assertFalse(scn.DSCardPlayAvailable(system)); //test2
    }

    @Test
    public void LandoSystemMovesNobodyWithoutDagobahCharacterOfAbilityMoreThanOne() {
        var scn = GetScenario();
        //test1: Tarkin has no [Dagobah] icon, Derdram has ability 1
        var system = scn.GetDSCard("system");
        var derdram = scn.GetDSCard("derdram");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, derdram, tarkin);
        scn.MoveCardsToDSHand(system);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(system)); //test1
    }

    @Test
    public void LandoSystemMovesDagobahCharacterToOtherCloudCityIconSiteWithYourPresenceForOneForce() {
        var scn = GetScenario();
        var system = scn.GetDSCard("system");
        var needa = scn.GetDSCard("needa");
        var trooper = scn.GetDSCard("trooper");
        var gateway = scn.GetDSCard("gateway");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(gateway);
        scn.MoveCardsToLocation(site, needa);
        scn.MoveCardsToLocation(gateway, trooper);
        scn.MoveCardsToDSHand(system);
        scn.EnsureDSForcePile(2);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(system, "Cloud City icon location");
        scn.DSChooseCard(needa);
        assertFalse(scn.DSHasCardChoiceAvailable(chasm));
        scn.DSChooseCard(gateway);
        scn.PassAllResponses();
        assertAtLocation(gateway, needa);
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void LandoSystemCannotMoveCharacterToOtherCloudCityIconSiteWithoutYourPresence() {
        var scn = GetScenario();
        //test1: only the opponent has presence there
        var ltrooper = scn.GetLSCard("ltrooper");
        var system = scn.GetDSCard("system");
        var needa = scn.GetDSCard("needa");
        var gateway = scn.GetDSCard("gateway");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(gateway);
        scn.MoveCardsToLocation(site, needa);
        scn.MoveCardsToLocation(gateway, ltrooper);
        scn.MoveCardsToDSHand(system);
        scn.EnsureDSForcePile(2);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(system, "Cloud City icon location")); //test1
    }

    @Test
    public void LandoSystemCannotMoveCharacterToOtherCloudCityIconSiteWithoutForce() {
        var scn = GetScenario();
        var system = scn.GetDSCard("system");
        var needa = scn.GetDSCard("needa");
        var trooper = scn.GetDSCard("trooper");
        var gateway = scn.GetDSCard("gateway");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(gateway);
        scn.MoveCardsToLocation(site, needa);
        scn.MoveCardsToLocation(gateway, trooper);
        scn.MoveCardsToDSHand(system);
        scn.DSPass();
        scn.DSChooseYes();
        scn.LSPass();
        scn.DSExpectDecision("Choose Control action");
        assertFalse(scn.DSCardPlayAvailable(system, "Cloud City icon location"));
    }
}
