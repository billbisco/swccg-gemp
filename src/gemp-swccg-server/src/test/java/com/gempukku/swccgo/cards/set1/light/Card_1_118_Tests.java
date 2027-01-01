package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_118_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("utinni", "1_118");
                    put("jawa", "1_12");
                    put("trooper", "1_28");
                    put("siesta", "1_51");
                }},
                new HashMap<>() {{
                    put("detachment", "1_229");
                    put("pack", "1_219");
                    put("dead", "1_242");
                    put("dsjawa", "1_182");
                    put("st1", "1_194");
                    put("st2", "1_194");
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
    public void UtinniStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("utinni").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void LSControlPhase(VirtualTableScenario scn) {
        var utinni = scn.GetLSCard("utinni");
        scn.MoveCardsToLSHand(utinni);
        scn.SkipToLSTurn(Phase.CONTROL);
    }

    @Test
    public void UtinniStealsUtinniEffectAtSameLocationAsYourJawaIntoHand() {
        var scn = GetScenario();
        //test1: into Light Side's hand, to be deployed as their own
        var utinni = scn.GetLSCard("utinni");
        var jawa = scn.GetLSCard("jawa");
        var detachment = scn.GetDSCard("detachment");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, jawa);
        scn.AttachCardsTo(site, detachment);
        LSControlPhase(scn);
        scn.LSPlayCard(utinni, "Steal");
        scn.LSChooseCard(detachment);
        scn.PassAllResponses();
        assertInZone(Zone.HAND, detachment); //test1
        assertEquals(scn.LS, detachment.getOwner());
        assertInZone(Zone.USED_PILE, utinni);
    }

    @Test
    public void UtinniCannotStealUtinniEffectWithJawaAtAnotherLocationOrOpponentsJawa() {
        var scn = GetScenario();
        //test1: your Jawa is elsewhere; here there are only your trooper and the opponent's Jawa
        var utinni = scn.GetLSCard("utinni");
        var jawa = scn.GetLSCard("jawa");
        var trooper = scn.GetLSCard("trooper");
        var detachment = scn.GetDSCard("detachment");
        var dsjawa = scn.GetDSCard("dsjawa");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, jawa);
        scn.MoveCardsToLocation(site, trooper, dsjawa);
        scn.AttachCardsTo(site, detachment);
        LSControlPhase(scn);
        assertFalse(scn.LSCardPlayAvailable(utinni)); //test1
    }

    @Test
    public void UtinniCancelsEffectWithJawaInTitle() {
        var scn = GetScenario();
        var utinni = scn.GetLSCard("utinni");
        var siesta = scn.GetLSCard("siesta");
        var pack = scn.GetDSCard("pack");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(pack);
        scn.MoveCardsToLSSideOfTable(siesta);
        LSControlPhase(scn);
        scn.LSPlayCard(utinni, "Cancel");
        scn.LSExpectDecision("Choose");
        assertTrue(scn.LSHasCardChoicesAvailable(pack, siesta));
        scn.LSChooseCard(pack);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, pack);
        assertInZone(Zone.USED_PILE, utinni);
    }

    @Test
    public void UtinniCancelsInterruptWithJawaInTitle() {
        var scn = GetScenario();
        //test1: the Jawa survives
        var utinni = scn.GetLSCard("utinni");
        var jawa = scn.GetLSCard("jawa");
        var dead = scn.GetDSCard("dead");
        var st1 = scn.GetDSCard("st1");
        var st2 = scn.GetDSCard("st2");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, jawa, st1, st2);
        scn.MoveCardsToLSHand(utinni);
        scn.MoveCardsToDSHand(dead);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(dead);
        scn.DSChooseCard(site);
        scn.DSChooseCard(jawa);
        scn.LSPlayCard(utinni);
        scn.PassAllResponses();
        assertAtLocation(site, jawa); //test1
        assertInZone(Zone.LOST_PILE, dead);
        assertInZone(Zone.USED_PILE, utinni);
    }
}
