package com.gempukku.swccgo.cards.set1230.light;

import com.gempukku.swccgo.cards.DeckSearchChoices;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import com.gempukku.swccgo.common.Zone;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;

public class Card_1230_073_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bo", "6_54");
                    put("ellorrs", "1_49");
                    put("yerka", "1_69");
                    put("xwing", "1_146");
                    put("rebel", "1_28");
                    put("coruscantBay", "12_74");
                    put("chamber", "6_81");
                    put("other", "1_137");
                    put("leslomy", "1230_73");
                }},
                new HashMap<>() {{
                    put("space", "1_282");
                    put("cantina", "1_290");
                    put("bay94", "1_291");
                    put("mos", "1_295");
                    put("trooper", "1_194");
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
    public void LeslomyTacemaStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("leslomy").getBlueprint();
        assertEquals("Leslomy Tacema", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.JABBAS_PALACE);
            add(Icon.WARRIOR);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void LeslomyTacemaAddsThreeToPowerOfAnythingShePilots() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("space"));
        scn.MoveCardsToLocation(scn.GetDSCard("space"), xwing);
        assertEquals(3, scn.GetPower(xwing));
        scn.BoardAsPilot(xwing, scn.GetLSCard("leslomy"));
        assertEquals(6, scn.GetPower(xwing));
    }

    @Test
    public void LeslomyTacemaIsPowerPlusTwoAtCantinaMosEisleyAndDockingBays() {
        var scn = GetScenario();
        var leslomy = scn.GetLSCard("leslomy");
        scn.StartGame();
        for (String site : new String[]{"cantina", "bay94", "mos"}) {
            scn.MoveLocationToTable(scn.GetDSCard(site));
            scn.MoveCardsToLocation(scn.GetDSCard(site), leslomy);
            assertEquals(3, scn.GetPower(leslomy));
        }
        scn.MoveLocationToTable(scn.GetLSCard("coruscantBay"));
        scn.MoveCardsToLocation(scn.GetLSCard("coruscantBay"), leslomy);
        assertEquals(3, scn.GetPower(leslomy));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), leslomy);
        assertEquals(1, scn.GetPower(leslomy));
    }

    /** Your move phase with an empty Force Pile and your character at the docking bay to transit from. */
    private VirtualTableScenario movePhaseWithoutForce(boolean lightSide, boolean fromTatooine, boolean leslomyOnTatooine) {
        var scn = GetScenario();
        var bay94 = scn.GetDSCard("bay94");
        var coruscantBay = scn.GetLSCard("coruscantBay");
        var from = fromTatooine ? bay94 : coruscantBay;
        String player = lightSide ? scn.LS : scn.DS;
        scn.StartGame();
        scn.MoveLocationToTable(bay94);
        scn.MoveLocationToTable(coruscantBay);
        scn.MoveCardsToLocation(leslomyOnTatooine ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("leslomy"));
        scn.MoveCardsToLocation(from, scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));
        scn.SkipToNextTurn(player);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DrainLSForcePileTo(0);
        scn.DrainDSForcePileTo(0);
        scn.SkipToPhase(Phase.MOVE);
        return scn;
    }

    @Test
    public void LeslomyTacemaMakesYourDockingBayTransitFromTatooineFree() {
        var scn = movePhaseWithoutForce(true, true, true);
        scn.LSUseCardAction(scn.GetDSCard("bay94"), "transit");
        scn.LSChooseCard(scn.GetLSCard("coruscantBay"));
        scn.LSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("coruscantBay"), scn.GetLSCard("rebel"));
    }

    @Test
    public void LeslomyTacemaMakesYourDockingBayTransitToTatooineFree() {
        var scn = movePhaseWithoutForce(true, false, true);
        scn.LSUseCardAction(scn.GetLSCard("coruscantBay"), "transit");
        scn.LSChooseCard(scn.GetDSCard("bay94"));
        scn.LSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("bay94"), scn.GetLSCard("rebel"));
    }

    @Test
    public void LeslomyTacemaNotOnTatooineDoesNotMakeDockingBayTransitFree() {
        var scn = movePhaseWithoutForce(true, true, false);
        assertFalse(scn.LSCardActionAvailable(scn.GetDSCard("bay94"), "transit"));
        scn = movePhaseWithoutForce(true, false, false);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("coruscantBay"), "transit"));
    }

    @Test
    public void LeslomyTacemaDoesNotMakeOpponentsDockingBayTransitFree() {
        var scn = movePhaseWithoutForce(false, true, true);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("bay94"), "transit"));
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leslomy", "1230_73");
                    put("cantina", "1_128");
                    put("eisley", "1_133");
                    put("jawacamp", "1_131");
                    put("bay94", "1_129");
                    put("bay327", "1_124");
                    put("yavinbay", "1_136");
                    put("audience", "6_81");
                    put("shuda", "6_54");
                    put("madak", "1108_7");
                    put("mig", "1108_25");
                    put("other", "1_45");
                    put("xwing", "1_147");
                    put("trooper", "1_28");
                    put("tibrin", "6_87");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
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
    public void LeslomyTacemaDeploysBoShudaEllorrsMadakOrYerkaMigOncePerDeployPhase() {
        var scn = GetScenarioWithOtherCards();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("audience"));
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leslomy"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("shuda"), scn.GetLSCard("madak"), scn.GetLSCard("mig"), scn.GetLSCard("other"));
        scn.LSUseCardAction(scn.GetLSCard("leslomy"), "Deploy card from Reserve Deck");
        scn.PassAllResponses();
        assertTrue(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("shuda")));
        assertTrue(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("mig")));
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("other")));
        scn.LSChooseCard(scn.GetLSCard("madak"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("madak"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("leslomy")));
    }
}
