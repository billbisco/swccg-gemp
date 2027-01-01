package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("aved", "6_5");
                    put("utinni", "1_118");
                    put("jawa1", "1_12");
                    put("jawa2", "1_12");
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("control", "4_139");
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
    public void AvedLuunStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("aved").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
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
    public void AvedLuunDeploysOnlyOnTatooine() {
        var scn = GetScenario();
        var aved = scn.GetLSCard("aved");
        var cantina = scn.GetLSCard("cantina");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLSHand(aved);
        scn.MoveLocationToTable(cantina);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(aved);
        assertTrue(scn.LSHasCardChoicesAvailable(site, cantina));
        assertFalse(scn.LSHasCardChoiceAvailable(chasm));
    }

    /** Light Side takes the card into hand in the control phase; only Utinni! and Jawas may be chosen, once per phase. */
    private void LSTakes(VirtualTableScenario scn, PhysicalCardImpl card) {
        var aved = scn.GetLSCard("aved");
        var utinni = scn.GetLSCard("utinni");
        var jawa1 = scn.GetLSCard("jawa1");
        var jawa2 = scn.GetLSCard("jawa2");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, aved);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(utinni, jawa1);
        scn.MoveCardsToTopOfLSLostPile(jawa2);
        scn.LSUseCardAction(aved);
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(card);
        scn.PassAllResponses();
        assertInHand(card);
        scn.DSPass();
        scn.LSExpectDecision("Choose Control action");
        assertFalse(scn.LSCardActionAvailable(aved));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(aved));
    }

    @Test
    public void AvedLuunTakesUtinniIntoHandOncePerControlPhase() {
        var scn = GetScenario();
        var utinni = scn.GetLSCard("utinni");

        scn.StartGame();
        LSTakes(scn, utinni);
    }

    @Test
    public void AvedLuunTakesJawaIntoHandOncePerControlPhase() {
        var scn = GetScenario();
        var jawa1 = scn.GetLSCard("jawa1");

        scn.StartGame();
        LSTakes(scn, jawa1);
    }

    /** Vader drains there while Light Side holds Utinni!; Aved Luun and one Jawa are elsewhere on table. */
    private void DSDrains(VirtualTableScenario scn, PhysicalCardImpl where) {
        var aved = scn.GetLSCard("aved");
        var utinni = scn.GetLSCard("utinni");
        var jawa1 = scn.GetLSCard("jawa1");
        var cantina = scn.GetLSCard("cantina");
        var vader = scn.GetDSCard("vader");
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, aved, jawa1);
        scn.MoveCardsToLocation(where, vader);
        scn.MoveCardsToLSHand(utinni);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(where);
        scn.LSExpectDecision("ptional responses");
    }

    @Test
    public void AvedLuunLetsUtinniCancelForceDrainAtTatooineSiteWithThreeJawasOnTable() {
        var scn = GetScenario();
        //test1: Aved Luun is a Jawa herself
        var utinni = scn.GetLSCard("utinni");
        var jawa2 = scn.GetLSCard("jawa2");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, jawa2);
        DSDrains(scn, site);
        scn.LSPlayCard(utinni); //test1
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertInZone(Zone.USED_PILE, utinni);
    }

    @Test
    public void AvedLuunDoesNotLetUtinniCancelForceDrainWithOnlyTwoJawasOnTable() {
        var scn = GetScenario();
        var utinni = scn.GetLSCard("utinni");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        DSDrains(scn, site);
        assertFalse(scn.LSCardPlayAvailable(utinni));
    }

    @Test
    public void AvedLuunDoesNotLetUtinniCancelForceDrainElsewhere() {
        var scn = GetScenario();
        var utinni = scn.GetLSCard("utinni");
        var jawa2 = scn.GetLSCard("jawa2");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, jawa2);
        DSDrains(scn, chasm);
        assertFalse(scn.LSCardPlayAvailable(utinni));
    }

    /** Light Side drains at the Marketplace and Dark Side plays Control to cancel that. */
    private void DSPlaysControl(VirtualTableScenario scn) {
        var aved = scn.GetLSCard("aved");
        var utinni = scn.GetLSCard("utinni");
        var jawa1 = scn.GetLSCard("jawa1");
        var control = scn.GetDSCard("control");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, aved, jawa1);
        scn.MoveCardsToLSHand(utinni);
        scn.MoveCardsToDSHand(control);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        scn.DSPlayCard(control);
    }

    @Test
    public void AvedLuunLetsUtinniCancelControlWithThreeJawasOnTable() {
        var scn = GetScenario();
        //test1: the Force drain goes on
        var utinni = scn.GetLSCard("utinni");
        var jawa2 = scn.GetLSCard("jawa2");
        var control = scn.GetDSCard("control");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, jawa2);
        DSPlaysControl(scn);
        scn.LSPlayCard(utinni);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, control);
        scn.DSExpectDecision("Force to lose"); //test1
    }

    @Test
    public void AvedLuunDoesNotLetUtinniCancelControlWithOnlyTwoJawasOnTable() {
        var scn = GetScenario();
        var utinni = scn.GetLSCard("utinni");

        scn.StartGame();
        DSPlaysControl(scn);
        scn.LSExpectDecision("ptional responses");
        assertFalse(scn.LSCardPlayAvailable(utinni));
    }
}
