package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_092_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("presence", "1_92");
                    put("obiwan", "1_21");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("jawa", "1_12");
                    put("chewie", "2_3");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void JediPresenceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("presence").getBlueprint();

        assertEquals("Jedi Presence", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Obi-Wan, Rebel Trooper and Jawa battle Vader; Chewbacca is at another site. */
    private void InitiateBattle(VirtualTableScenario scn, String player) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"), scn.GetLSCard("trooper"), scn.GetLSCard("jawa"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("chewie"));
        scn.MoveCardsToLSHand(scn.GetLSCard("presence"));
        scn.EnsureLSForcePile(3);
        scn.StartBattleAndSkipToWeaponsSegment(player, site);
    }

    @Test
    public void JediPresenceDoublesPowerOfAllOtherRebelsThereForTheBattle() {
        var scn = GetScenario();
        //test1: 1 Force used
        //test2: the other Rebel is doubled; the Jedi, an alien and a Rebel elsewhere are not
        //test3: only until the end of the battle
        var presence = scn.GetLSCard("presence");
        var obiwan = scn.GetLSCard("obiwan");
        var trooper = scn.GetLSCard("trooper");
        var jawa = scn.GetLSCard("jawa");
        var chewie = scn.GetLSCard("chewie");

        InitiateBattle(scn, scn.LS);
        int force = scn.GetLSForcePileCount();
        int obiwanPower = scn.GetPower(obiwan);
        int chewiePower = scn.GetPower(chewie);
        scn.LSPlayCard(presence);
        scn.LSChooseCard(obiwan);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test1
        assertInZone(Zone.TOP_OF_LOST_PILE, presence);
        assertEquals(2, scn.GetPower(trooper)); //test2
        assertEquals(obiwanPower, scn.GetPower(obiwan));
        assertEquals(1, scn.GetPower(jawa));
        assertEquals(chewiePower, scn.GetPower(chewie));
        scn.SkipToDamageSegment();
        System.out.println("DBG DoublesPowerOfAllOth DS: " + scn.DescribeDecision(scn.DS) + " | LS: " + scn.DescribeDecision(scn.LS) + " phase " + scn.GetCurrentPhase() + " ACTIONS " + (scn.DSAnyDecisionsAvailable() && scn.DSGetADParam("actionText") != null ? java.util.Arrays.toString(scn.DSGetADParam("actionText")) : "") + (scn.LSAnyDecisionsAvailable() && scn.LSGetADParam("actionText") != null ? java.util.Arrays.toString(scn.LSGetADParam("actionText")) : ""));
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertEquals(1, scn.GetPower(trooper)); //test3
    }

    @Test
    public void JediPresenceCanBePlayedInBattleInitiatedByOpponent() {
        var scn = GetScenario();
        var presence = scn.GetLSCard("presence");
        var obiwan = scn.GetLSCard("obiwan");
        var trooper = scn.GetLSCard("trooper");

        InitiateBattle(scn, scn.DS);
        scn.DSPass();
        scn.LSPlayCard(presence);
        scn.LSChooseCard(obiwan);
        scn.PassAllResponses();
        assertEquals(2, scn.GetPower(trooper));
    }

    @Test
    public void JediPresenceCannotBePlayedWithoutJedi() {
        var scn = GetScenario();
        var presence = scn.GetLSCard("presence");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke, trooper, vader);
        scn.MoveCardsToLSHand(presence);
        scn.EnsureLSForcePile(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        assertFalse(scn.LSCardPlayAvailable(presence));
    }

    @Test
    public void JediPresenceCannotBePlayedWithoutForce() {
        var scn = GetScenario();
        var presence = scn.GetLSCard("presence");
        var obiwan = scn.GetLSCard("obiwan");
        var trooper = scn.GetLSCard("trooper");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, obiwan, trooper, vader);
        scn.MoveCardsToLSHand(presence);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.DrainLSForcePileTo(1);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(presence));
    }

    @Test
    public void JediPresenceCannotBePlayedWhenJediIsAtAnotherSite() {
        var scn = GetScenario();
        var presence = scn.GetLSCard("presence");
        var obiwan = scn.GetLSCard("obiwan");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke, trooper, vader);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), obiwan);
        scn.MoveCardsToLSHand(presence);
        scn.EnsureLSForcePile(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        assertFalse(scn.LSCardPlayAvailable(presence));
    }
}
