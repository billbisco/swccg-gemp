package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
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
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_025_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ketwol", "7_25");
                    put("ketwolv", "216_34");
                    put("bay94", "1_129");
                    put("yavinBay", "1_136");
                    put("echoBay", "3_59");
                    put("luke", "1_19");
                    put("falcon", "1_143");
                    put("system", "1_126");
                    put("bay", "5_83");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                }},
                10, 10,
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
    public void KetwolStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ketwol").getBlueprint();
        
        assertEquals("Ketwol", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.ALIEN);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.KETWOL);
        }});
    }

    @Test
    public void KetwolHasKetwolPersona() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ketwol").getBlueprint();

        assertEquals("Ketwol", card.getTitle());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.KETWOL);
        }});
    }

    @Test
    public void KetwolMayDeployWhileNoOtherVersionIsOnTable() {
        var scn = GetScenario();
        var ketwol = scn.GetLSCard("ketwol");

        scn.StartGame();
        scn.MoveCardsToLSHand(ketwol);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(8);
        assertTrue(scn.LSCardPlayAvailable(ketwol, "Deploy"));
    }

    @Test
    public void KetwolMayNotDeployWhileKetwolVIsOnTable() {
        var scn = GetScenario();
        var ketwol = scn.GetLSCard("ketwol");
        var ketwolv = scn.GetLSCard("ketwolv");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, ketwolv);
        scn.MoveCardsToLSHand(ketwol);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(8);
        assertFalse(scn.LSCardPlayAvailable(ketwol, "Deploy"));
    }

    @Test
    public void KetwolAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");

        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), falcon);
        scn.BoardAsPilot(falcon, scn.GetLSCard("ketwol"));
        assertEquals(falcon.getBlueprint().getPower() + 2, scn.GetPower(falcon), scn.epsilon);
    }

    @Test
    public void KetwolExchangesADockingBayFromHandWithTopCardOfLostPileOncePerTurn() {
        var scn = GetScenario();
        //test1: only the docking bay may be given up
        //test2: the top card of Lost Pile comes to hand and the docking bay goes to Lost Pile
        //test3: not again this turn, but again next turn

        var ketwol = scn.GetLSCard("ketwol");
        var bay = scn.GetLSCard("bay");
        var echoBay = scn.GetLSCard("echoBay");
        var luke = scn.GetLSCard("luke");
        var falcon = scn.GetLSCard("falcon");

        scn.StartGame();
        scn.MoveCardsToLSHand(bay, echoBay, falcon);
        scn.MoveCardsToTopOfLSLostPile(luke);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), ketwol);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(ketwol, "Exchange docking bay");
        assertTrue(scn.LSHasCardChoicesAvailable(bay, echoBay));
        assertTrue(scn.LSHasCardChoiceNotAvailable(falcon)); //test1
        scn.LSChooseCard(bay);
        scn.PassAllResponses();
        assertInHand(luke); //test2
        assertInZone(Zone.TOP_OF_LOST_PILE, bay); //test2

        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(ketwol, "Exchange docking bay")); //test3
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(ketwol, "Exchange docking bay")); //test3
    }

    @Test
    public void KetwolExchangeNeedsADockingBayInHandAndACardInLostPile() {
        var scn = GetScenario();
        //test1: no docking bay in hand
        //test2: no Lost Pile

        var ketwol = scn.GetLSCard("ketwol");

        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("falcon"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), ketwol);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(ketwol)); //test1

        scn.MoveCardsToLSHand(scn.GetLSCard("bay"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(0, scn.GetLSLostPileCount());
        assertFalse(scn.LSCardActionAvailable(ketwol)); //test2
    }

    /** Luke transits from the first docking bay to the second; returns the Force used. */
    private int ForceUsedToTransit(String ketwolAt) {
        var scn = GetScenario();
        var bay94 = scn.GetLSCard("bay94");
        var yavinBay = scn.GetLSCard("yavinBay");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(bay94);
        scn.MoveLocationToTable(yavinBay);
        scn.MoveLocationToTable(scn.GetLSCard("echoBay"));
        scn.MoveCardsToLocation(bay94, luke);
        scn.MoveCardsToLocation(scn.GetLSCard(ketwolAt), scn.GetLSCard("ketwol"));
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(bay94);
        scn.LSChooseCard(yavinBay);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertAtLocation(yavinBay, luke);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void KetwolMakesYourDockingBayTransitFreeFromAndToHisSite() {
        //test1: normally the transit from Docking Bay 94 uses Force
        //test2: free from his site
        //test3: free to his site
        assertTrue(ForceUsedToTransit("echoBay") > 0); //test1
        assertEquals(0, ForceUsedToTransit("bay94")); //test2
        assertEquals(0, ForceUsedToTransit("yavinBay")); //test3
    }
}
