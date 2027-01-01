package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Sergeant Irol */
public class Card_8_113_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                    put("bike", "8_83"); // Speeder Bike
                    put("along", "8_53"); // Get Alongside That One
                }},
                new HashMap<>() {{
                    put("card", "8_113"); // Sergeant Irol
                    put("forest", "8_161"); // Endor: Dark Forest
                    put("jungle", "1_298"); // Yavin 4: Jungle
                    put("door", "8_159"); // Endor: Back Door
                    put("bunker", "8_160"); // Endor: Bunker
                    put("bike", "8_169"); // Speeder Bike
                    put("tactics", "8_145"); // High-speed Tactics
                    put("walker", "8_172"); // Tempest Scout 1
                    put("trooper", "1_194"); // Stormtrooper
                    put("pilot", "8_102"); // Lieutenant Grond
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SergeantIrolStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Sergeant Irol", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BIKER_SCOUT);
        }});
    }

    /** Light Side initiates a battle at this site, where a stormtrooper is, with Irol in hand. */
    private VirtualTableScenario GetReactScenario(String site) {
        var scn = GetScenario();
        var location = site.equals("marketplace") ? scn.GetDSStartingLocation() : scn.GetDSCard(site);
        scn.StartGame();
        if (!site.equals("marketplace"))
            scn.MoveLocationToTable(location);
        scn.MoveCardsToLocation(location, scn.GetLSCard("han"), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.LSInitiateBattle(location);
        scn.PassForceUseResponses();
        return scn;
    }

    private boolean MayReactTo(String site) {
        var scn = GetReactScenario(site);
        assertTrue(scn.IsActiveBattle());
        return scn.DSDecisionAvailable("Optional responses") && scn.DSCardActionAvailable(scn.GetDSCard("card"));
    }

    @Test
    public void SergeantIrolMayDeployAsAReactOnlyToForestsJunglesAndExteriorEndorSites() {
        assertTrue(MayReactTo("forest"));
        assertTrue(MayReactTo("jungle"));
        assertTrue(MayReactTo("door"));
        assertFalse(MayReactTo("bunker"));
        assertFalse(MayReactTo("marketplace"));
    }

    @Test
    public void SergeantIrolDeploysMinusOneAsAReact() {
        var scn = GetReactScenario("jungle");
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSCard("jungle"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("jungle"), scn.GetDSCard("card"));
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("card")));
        assertEquals(force - (2 - 1), scn.GetDSForcePileCount());
    }

    @Test
    public void SergeantIrolAddsThreeToPowerOfSpeederBikeHePilotsButNotOtherVehicles() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bike"), scn.GetDSCard("walker"));
        scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("card"));
        assertEquals(1 + 3, scn.GetPower(scn.GetDSCard("bike")));
        scn.BoardAsPilot(scn.GetDSCard("walker"), scn.GetDSCard("card"));
        assertEquals(3, scn.GetPower(scn.GetDSCard("walker")));
    }

    /** Both speeder bikes (maneuver 5) are targeted by this Interrupt. Dark Side draws 2 and Light Side draws 3. */
    private VirtualTableScenario TargetBikes(boolean highSpeedTactics, boolean irolPilots, int dark, int light) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("bike"), scn.GetLSCard("bike"));
        scn.BoardAsPilot(scn.GetDSCard("bike"), irolPilots ? scn.GetDSCard("card") : scn.GetDSCard("pilot"));
        scn.BoardAsPilot(scn.GetLSCard("bike"), scn.GetLSCard("han"));
        scn.MoveCardsToDSHand(scn.GetDSCard("tactics"));
        scn.MoveCardsToLSHand(scn.GetLSCard("along"));
        if (highSpeedTactics)
            scn.SkipToDSTurn(Phase.CONTROL);
        else
            scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(dark);
        scn.PrepareLSDestiny(light);
        if (highSpeedTactics) {
            scn.DSPlayCard(scn.GetDSCard("tactics"));
            scn.DSChooseCard(scn.GetDSCard("bike"));
            scn.DSChooseCard(scn.GetLSCard("bike"));
        } else {
            scn.LSPlayCard(scn.GetLSCard("along"));
            scn.LSChooseCard(scn.GetLSCard("bike"));
            scn.LSChooseCard(scn.GetDSCard("bike"));
        }
        scn.PassAllResponses();
        return scn;
    }

    private boolean IsYourBikeLost(VirtualTableScenario scn) {
        boolean yours = !scn.CardsAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bike"));
        assertEquals(yours, scn.CardsAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("bike")));
        return yours;
    }

    @Test
    public void SergeantIrolAddsTwoToYourDestinyDrawForHighSpeedTactics() {
        assertTrue(IsYourBikeLost(TargetBikes(true, false, 1, 7))); // 1 + 5 < 7
        assertFalse(IsYourBikeLost(TargetBikes(true, true, 1, 7))); // 1 + 2 + 5 > 7
    }

    @Test
    public void SergeantIrolAddsTwoToYourDestinyDrawForGetAlongsideThatOne() {
        assertTrue(IsYourBikeLost(TargetBikes(false, false, 4, 0))); // 4 < 0 + 5
        assertFalse(IsYourBikeLost(TargetBikes(false, true, 4, 0))); // 4 + 2 > 0 + 5
    }
}
