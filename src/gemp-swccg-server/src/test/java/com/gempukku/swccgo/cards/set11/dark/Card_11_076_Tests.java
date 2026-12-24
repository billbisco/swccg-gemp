package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_11_076_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("awing", "9_62");
                    put("awing2", "9_62");
                    put("luke", "1_19");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("double", "11_76");
                    put("operational", "9_135");
                    put("dsii", "9_142");
                    put("shaft", "9_144");
                    put("capacitors", "9_143");
                    put("reactor", "9_146");
                    put("endor", "8_157");
                    put("tatooine", "1_289");
                    put("tie", "1_304");
                    put("tie2", "1_304");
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
    public void WeShallDoubleOurEffortsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("double").getBlueprint();

        assertEquals("We Shall Double Our Efforts!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
    }

    /** Death Star II with its sectors orbits the system (Marketplace is a battleground site related to Tatooine); That Thing's Operational and, if wanted, We Shall Double Our Efforts! are on table. */
    private void Setup(VirtualTableScenario scn, String orbited, boolean withEffect) {
        var operational = scn.GetDSCard("operational");
        var dsii = scn.GetDSCard("dsii");
        var shaft = scn.GetDSCard("shaft");
        var capacitors = scn.GetDSCard("capacitors");
        var reactor = scn.GetDSCard("reactor");
        var endor = scn.GetDSCard("endor");
        var tatooine = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(dsii);
        dsii.setSystemOrbited(orbited);
        scn.MoveLocationToTable(shaft);
        scn.MoveLocationToTable(capacitors);
        scn.MoveLocationToTable(reactor);
        scn.AttachCardsTo(reactor, operational);
        if (withEffect) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("double"));
    }

    @Test
    public void WeShallDoubleOurEffortsAddsOneToXOnThatThingsOperational() {
        var scn = GetScenario();
        //test1: 2 Force without the Effect
        //test2: 3 with it
        for (boolean withEffect : new boolean[]{false, true}) {
            var s = GetScenario();
            Setup(s, Title.Tatooine, withEffect);
            s.MoveCardsToLocation(s.GetDSCard("tatooine"), s.GetDSCard("tie"));
            s.MoveCardsToLocation(s.GetDSCard("endor"), s.GetDSCard("tie2"));
            s.SkipToPhase(Phase.CONTROL);
            assertTrue(s.DSCardActionAvailable(s.GetDSCard("operational"), "lose " + (withEffect ? 3 : 2) + " Force")); //test1, test2
        }
    }

    @Test
    public void WeShallDoubleOurEffortsSubtractsFiveFromManeuverOfOpponentsStarfightersAtDeathStarIISectors() {
        var scn = GetScenario();
        var awing = scn.GetLSCard("awing");
        var awing2 = scn.GetLSCard("awing2");
        var shaft = scn.GetDSCard("shaft");
        var endor = scn.GetDSCard("endor");
        var tie = scn.GetDSCard("tie");
        //test1: at a sector
        //test2: not at a system
        //test3: not your own starfighters
        Setup(scn, Title.Endor, true);
        scn.MoveCardsToLocation(shaft, awing, tie);
        scn.MoveCardsToLocation(endor, awing2);
        assertEquals(5 - 5, scn.GetManeuver(awing)); //test1
        assertEquals(5, scn.GetManeuver(awing2)); //test2
        assertEquals(3, scn.GetManeuver(tie)); //test3
    }

    /** Light Side tries to 'blow away' Death Star II with the X-wing and Luke: destiny + 4 (ability) + 1 (Reactor Core), needs more than 8. */
    private boolean BlowAwaySucceeds(int destiny, boolean withEffect) {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var xwing = scn.GetLSCard("xwing");
        var operational = scn.GetDSCard("operational");
        var reactor = scn.GetDSCard("reactor");
        Setup(scn, Title.Endor, withEffect);
        scn.MoveCardsToLocation(reactor, xwing);
        scn.BoardAsPilot(xwing, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(operational, "Attempt to 'blow away' Death Star II");
        scn.LSChooseCard(xwing);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        return scn.LSDecisionAvailable("Choose starship to move");
    }

    @Test
    public void WeShallDoubleOurEffortsSubtractsTwoFromOpponentsTotalWhenAttemptingToBlowAwayDeathStarII() {
        var scn = GetScenario();
        //test1: without the Effect 4 is enough
        //test2: with it 6 is needed
        assertFalse(BlowAwaySucceeds(3, false)); //test1
        assertTrue(BlowAwaySucceeds(4, false));
        assertFalse(BlowAwaySucceeds(5, true)); //test2
        assertTrue(BlowAwaySucceeds(6, true));
    }
}
