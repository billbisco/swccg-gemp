package com.gempukku.swccgo.cards.set601.dark;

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

/** Stunning Leader */
public class Card_601_160_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("pilot", "1_27"); // Rebel Pilot
                    put("leesub", "1_16"); // Leesub Sirln
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "601_160"); // Stunning Leader
                    put("bargain", "601_149"); // No Bargain
                    put("kitik", "1_183"); // Kitik Keed'kak
                    put("sisters", "1_195"); // Tonnika Sisters
                    put("bossk", "4_92"); // Bossk
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void StunningLeaderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Stunning Leader", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetSetUp() {
        var scn = GetScenario();
        scn.StartGame();
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("bargain")); //makes female aliens Mistryl
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSActivateForceCheat(8);
        return scn;
    }

    @Test
    public void StunningLeaderUsesOneForceToDeployMistrylFromReserveDeck() {
        var scn = GetSetUp();
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("kitik"), scn.GetDSCard("bossk"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("card"), "Deploy a Mistryl");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("kitik"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("kitik"));
        assertEquals(force - 1 - 6, scn.GetDSForcePileCount());
        assertInZone(Zone.USED_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void StunningLeaderUsesOneForceToRetrieveMistryl() {
        var scn = GetSetUp();
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("sisters"), scn.GetDSCard("bossk"));
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("card"), "Retrieve a Mistryl");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("sisters"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("sisters"));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void StunningLeaderAddsDestinyOfHighestDestinyMaleRevealedToTotalPower() {
        var scn = GetSetUp();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("sisters"), scn.GetLSCard("trooper"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("luke"), scn.GetLSCard("leesub"), scn.GetLSCard("pilot"));
        int power = scn.GetDSTotalPower();
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("card"), "Reveal");
        for (int i = 0; i < 10 && !scn.AwaitingLSWeaponsSegmentActions(); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertEquals(power + 3, scn.GetDSTotalPower());
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertEquals(scn.GetLSCard("pilot"), scn.GetTopOfLSReserveDeck());
    }
}
