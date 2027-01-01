package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_080_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("friendly", "1_80");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("rifle", "1_152");
                }},
                new HashMap<>() {{
                    put("trooper1", "1_194");
                    put("trooper2", "1_194");
                    put("trooper3", "1_194");
                    put("blaster", "1_317");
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
    public void FriendlyFireStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("friendly").getBlueprint();

        assertEquals("Friendly Fire", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side starts a battle against two armed or unarmed stormtroopers, with a third at another site. */
    private void InitiateBattle(VirtualTableScenario scn, boolean armed) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("trooper1"), scn.GetDSCard("trooper2"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("trooper3"));
        if (armed) {
            scn.AttachCardsTo(scn.GetDSCard("trooper1"), scn.GetDSCard("blaster"));
        }
        scn.MoveCardsToLSHand(scn.GetLSCard("friendly"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSExpectDecision("BATTLE_INITIATED");
        scn.DSPass();
    }

    @Test
    public void FriendlyFireMakesOpponentChooseOneCharacterToLoseWhenDestinyIsLessThanTheirNumber() {
        var scn = GetScenario();
        //test1: the opponent chooses, among their own characters at the site
        //test2: one is lost, the other stays
        var friendly = scn.GetLSCard("friendly");
        var luke = scn.GetLSCard("luke");
        var trooper1 = scn.GetDSCard("trooper1");
        var trooper2 = scn.GetDSCard("trooper2");
        var trooper3 = scn.GetDSCard("trooper3");

        InitiateBattle(scn, true);
        scn.PrepareLSDestiny(1);
        scn.LSPlayCard(friendly, "Make opponent's character lost");
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(trooper1, trooper2)); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(trooper3, luke));
        scn.DSChooseCard(trooper2);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, trooper2, friendly); //test2
        assertAtLocation(scn.GetDSStartingLocation(), trooper1, luke);
    }

    @Test
    public void FriendlyFireMakesNoCharacterLostWhenDestinyEqualsTheirNumber() {
        var scn = GetScenario();
        var friendly = scn.GetLSCard("friendly");
        var trooper1 = scn.GetDSCard("trooper1");
        var trooper2 = scn.GetDSCard("trooper2");

        InitiateBattle(scn, true);
        scn.PrepareLSDestiny(2);
        scn.LSPlayCard(friendly);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertAtLocation(scn.GetDSStartingLocation(), trooper1, trooper2);
        assertInZone(Zone.TOP_OF_LOST_PILE, friendly);
    }

    @Test
    public void FriendlyFireMakesNoCharacterLostWhenDestinyDrawFails() {
        var scn = GetScenario();
        var friendly = scn.GetLSCard("friendly");
        var trooper1 = scn.GetDSCard("trooper1");
        var trooper2 = scn.GetDSCard("trooper2");

        InitiateBattle(scn, true);
        while (scn.GetLSReserveDeckCount() > 0) {
            scn.MoveCardsToTopOfLSUsedPile(scn.GetTopOfLSReserveDeck());
        }
        scn.LSPlayCard(friendly);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertAtLocation(scn.GetDSStartingLocation(), trooper1, trooper2);
    }

    @Test
    public void FriendlyFireRequiresOpponentsWeaponAtTheSite() {
        var scn = GetScenario();
        var friendly = scn.GetLSCard("friendly");

        InitiateBattle(scn, false);
        assertTrue(scn.IsActiveBattle());
        assertFalse(scn.LSCardPlayAvailable(friendly));
    }

    @Test
    public void FriendlyFireDoesNotCountYourOwnWeaponAndCharacters() {
        var scn = GetScenario();
        var friendly = scn.GetLSCard("friendly");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var rifle = scn.GetLSCard("rifle");
        var trooper1 = scn.GetDSCard("trooper1");
        var blaster = scn.GetDSCard("blaster");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke, trooper, trooper1);
        scn.AttachCardsTo(trooper, rifle);
        scn.AttachCardsTo(trooper1, blaster);
        scn.MoveCardsToLSHand(friendly);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSExpectDecision("BATTLE_INITIATED");
        scn.DSPass();
        assertTrue(scn.IsActiveBattle());
        assertFalse(scn.LSCardPlayAvailable(friendly));
    }

    @Test
    public void FriendlyFireCannotBePlayedAfterTheBeginningOfTheBattle() {
        var scn = GetScenario();
        var friendly = scn.GetLSCard("friendly");

        InitiateBattle(scn, true);
        assertTrue(scn.LSCardPlayAvailable(friendly));
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(friendly));
    }

    @Test
    public void FriendlyFireCanBePlayedWhenOpponentInitiatesTheBattle() {
        var scn = GetScenario();
        var friendly = scn.GetLSCard("friendly");
        var luke = scn.GetLSCard("luke");
        var trooper1 = scn.GetDSCard("trooper1");
        var trooper2 = scn.GetDSCard("trooper2");
        var blaster = scn.GetDSCard("blaster");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke, trooper1, trooper2);
        scn.AttachCardsTo(trooper1, blaster);
        scn.MoveCardsToLSHand(friendly);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        assertTrue(scn.LSCardPlayAvailable(friendly));
    }
}
