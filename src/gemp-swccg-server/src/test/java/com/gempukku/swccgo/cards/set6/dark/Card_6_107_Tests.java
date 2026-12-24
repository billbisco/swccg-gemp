package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_107_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("lscontrol", "4_48");
                }},
                new HashMap<>() {{
                    put("herat", "6_107");
                    put("utinni", "1_276");
                    put("jawa1", "1_182");
                    put("jawa2", "1_182");
                    put("cantina", "1_290");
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
    public void HeratStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("herat").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    @Test
    public void HeratDeploysOnlyOnTatooine() {
        var scn = GetScenario();
        var herat = scn.GetDSCard("herat");
        var cantina = scn.GetDSCard("cantina");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToDSHand(herat);
        scn.MoveLocationToTable(cantina);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(herat);
        assertTrue(scn.DSHasCardChoicesAvailable(site, cantina));
        assertFalse(scn.DSHasCardChoiceAvailable(chasm));
    }

    /** Dark Side takes the card into hand in the control phase; only Utinni! and Jawas may be chosen, once per phase. */
    private void DSTakes(VirtualTableScenario scn, PhysicalCardImpl card) {
        var herat = scn.GetDSCard("herat");
        var utinni = scn.GetDSCard("utinni");
        var jawa1 = scn.GetDSCard("jawa1");
        var jawa2 = scn.GetDSCard("jawa2");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, herat);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(utinni, jawa1);
        scn.MoveCardsToTopOfDSLostPile(jawa2);
        scn.DSUseCardAction(herat);
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(card);
        scn.PassAllResponses();
        assertInHand(card);
        scn.LSPass();
        scn.DSExpectDecision("Choose Control action");
        assertFalse(scn.DSCardActionAvailable(herat));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(herat));
    }

    @Test
    public void HeratTakesUtinniIntoHandOncePerControlPhase() {
        var scn = GetScenario();
        var utinni = scn.GetDSCard("utinni");

        scn.StartGame();
        DSTakes(scn, utinni);
    }

    @Test
    public void HeratTakesJawaIntoHandOncePerControlPhase() {
        var scn = GetScenario();
        var jawa1 = scn.GetDSCard("jawa1");

        scn.StartGame();
        DSTakes(scn, jawa1);
    }

    /** Luke drains there while Dark Side holds Utinni!; Herat and one Jawa are elsewhere on table. */
    private void LSDrains(VirtualTableScenario scn, PhysicalCardImpl where) {
        var luke = scn.GetLSCard("luke");
        var herat = scn.GetDSCard("herat");
        var utinni = scn.GetDSCard("utinni");
        var jawa1 = scn.GetDSCard("jawa1");
        var cantina = scn.GetDSCard("cantina");
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, herat, jawa1);
        scn.MoveCardsToLocation(where, luke);
        scn.MoveCardsToDSHand(utinni);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(where);
        scn.DSExpectDecision("ptional responses");
    }

    @Test
    public void HeratLetsUtinniCancelForceDrainAtTatooineSiteWithThreeJawasOnTable() {
        var scn = GetScenario();
        //test1: Herat is a Jawa herself
        var utinni = scn.GetDSCard("utinni");
        var jawa2 = scn.GetDSCard("jawa2");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, jawa2);
        LSDrains(scn, site);
        scn.DSPlayCard(utinni); //test1
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertInZone(Zone.USED_PILE, utinni);
    }

    @Test
    public void HeratDoesNotLetUtinniCancelForceDrainWithOnlyTwoJawasOnTable() {
        var scn = GetScenario();
        var utinni = scn.GetDSCard("utinni");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        LSDrains(scn, site);
        assertFalse(scn.DSCardPlayAvailable(utinni));
    }

    @Test
    public void HeratDoesNotLetUtinniCancelForceDrainElsewhere() {
        var scn = GetScenario();
        var utinni = scn.GetDSCard("utinni");
        var jawa2 = scn.GetDSCard("jawa2");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, jawa2);
        LSDrains(scn, chasm);
        assertFalse(scn.DSCardPlayAvailable(utinni));
    }

    /** Dark Side drains at the Marketplace and Light Side plays Control to cancel that. */
    private void LSPlaysControl(VirtualTableScenario scn) {
        var lscontrol = scn.GetLSCard("lscontrol");
        var herat = scn.GetDSCard("herat");
        var utinni = scn.GetDSCard("utinni");
        var jawa1 = scn.GetDSCard("jawa1");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, herat, jawa1);
        scn.MoveCardsToDSHand(utinni);
        scn.MoveCardsToLSHand(lscontrol);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        scn.LSPlayCard(lscontrol);
    }

    @Test
    public void HeratLetsUtinniCancelControlWithThreeJawasOnTable() {
        var scn = GetScenario();
        //test1: the Force drain goes on
        var lscontrol = scn.GetLSCard("lscontrol");
        var utinni = scn.GetDSCard("utinni");
        var jawa2 = scn.GetDSCard("jawa2");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, jawa2);
        LSPlaysControl(scn);
        scn.DSPlayCard(utinni);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, lscontrol);
        scn.LSExpectDecision("Force to lose"); //test1
    }

    @Test
    public void HeratDoesNotLetUtinniCancelControlWithOnlyTwoJawasOnTable() {
        var scn = GetScenario();
        var utinni = scn.GetDSCard("utinni");

        scn.StartGame();
        LSPlaysControl(scn);
        scn.DSExpectDecision("ptional responses");
        assertFalse(scn.DSCardPlayAvailable(utinni));
    }
}
