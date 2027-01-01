package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Jedi Leap */
public class Card_13_026_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "13_26"); // Jedi Leap
                    put("obi", "11_6"); // Obi-Wan Kenobi, Padawan Learner
                    put("oldObi", "1_21"); // Obi-Wan Kenobi
                    put("hall", "14_51"); // Naboo: Theed Palace Hallway
                    put("throne", "12_83"); // Naboo: Theed Palace Throne Room
                    put("courtyard", "12_81"); // Naboo: Theed Palace Courtyard
                }},
                new HashMap<>() {{
                    put("darkThrone", "12_174"); // Naboo: Theed Palace Throne Room
                    put("darkCourtyard", "12_172"); // Naboo: Theed Palace Courtyard
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void JediLeapStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Jedi Leap", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Naboo: Theed Palace Hallway and Throne Room are next to each other, and this Obi-Wan is at the Hallway or at Marketplace. */
    private VirtualTableScenario GetObiWanScenario(String obiWan, boolean onNaboo) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("hall"));
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("hall"), scn.GetLSCard("throne")));
        scn.MoveCardsToLocation(onNaboo ? scn.GetLSCard("hall") : scn.GetDSStartingLocation(), scn.GetLSCard(obiWan));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void JediLeapLosesOneForceToRelocateObiWanToAnAdjacentNabooSite() {
        var scn = GetObiWanScenario("obi", true);
        int lost = scn.GetLSLostPileCount();
        scn.LSPlayCard(scn.GetLSCard("card"), "Relocate Obi-Wan");
        scn.LSChooseCard(scn.GetLSCard("obi"));
        scn.LSChooseCard(scn.GetLSCard("throne"));
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("throne"), scn.GetLSCard("obi"));
        assertEquals(lost + 1 + 1, scn.GetLSLostPileCount()); // the Force lost and Jedi Leap
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void JediLeapNeedsAnEpisodeIObiWanNextToANabooSite() {
        assertFalse(MayRelocate(GetObiWanScenario("oldObi", true)));
        assertFalse(MayRelocate(GetObiWanScenario("obi", false)));
        assertTrue(MayRelocate(GetObiWanScenario("obi", true)));
    }

    private boolean MayRelocate(VirtualTableScenario scn) {
        return scn.LSCardPlayAvailable(scn.GetLSCard("card"), "Relocate Obi-Wan");
    }

    @Test
    public void JediLeapRelocatesObiWanOnlyDuringYourDeployPhase() {
        var scn = GetObiWanScenario("obi", true);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(MayRelocate(scn));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(MayRelocate(scn));
    }

    /** Your Theed Palace site was converted by the opponent's version; it is the opponent's turn. */
    private VirtualTableScenario GetConvertedScenario(String yours, String theirs) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard(yours));
        scn.MoveCardsToDSHand(scn.GetDSCard(theirs));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployLocation(scn.GetDSCard(theirs));
        scn.PassAllResponses();
        assertInZone(Zone.CONVERTED_LOCATIONS, scn.GetLSCard(yours));
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        return scn;
    }

    @Test
    public void JediLeapRaisesYourConvertedInteriorTheedPalaceSite() {
        var scn = GetConvertedScenario("throne", "darkThrone");
        scn.LSPlayCard(scn.GetLSCard("card"), "Raise");
        scn.LSChooseCard(scn.GetDSCard("darkThrone"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("throne"));
        assertInZone(Zone.CONVERTED_LOCATIONS, scn.GetDSCard("darkThrone"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void JediLeapDoesNotRaiseAnExteriorTheedPalaceSite() {
        var scn = GetConvertedScenario("courtyard", "darkCourtyard");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
