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

public class Card_6_102_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("threepio", "1_5");
                    put("incinerator", "5_81");
                }},
                new HashMap<>() {{
                    put("ev9d9", "6_102");
                    put("powerdroid", "1_175");
                    put("torture", "6_158");
                    put("r4m9", "1_193");
                    put("workshop", "6_163");
                    put("junkheap", "2_149");
                    put("crawler", "1_309");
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
    public void EV9D9StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ev9d9").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.SUPERVISOR);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    @Test
    public void EV9D9MayTakePowerDroidOrTortureIntoHandDuringYourControlPhase() {
        var scn = GetScenario();
        //test1: not in the activate phase
        //test2: only a power droid or Torture may be chosen
        //test3: once per control phase
        var ev9d9 = scn.GetDSCard("ev9d9");
        var powerdroid = scn.GetDSCard("powerdroid");
        var torture = scn.GetDSCard("torture");
        var r4m9 = scn.GetDSCard("r4m9");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), ev9d9);
        assertFalse(scn.DSCardActionAvailable(ev9d9)); //test1
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(powerdroid, torture, r4m9);
        scn.DSUseCardAction(ev9d9);
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount()); //test2
        scn.DSChooseCard(torture);
        scn.PassAllResponses();
        assertInHand(torture);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(ev9d9)); //test3
    }

    @Test
    public void EV9D9CannotTakeCardsDuringOpponentsControlPhase() {
        var scn = GetScenario();
        var ev9d9 = scn.GetDSCard("ev9d9");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), ev9d9);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.DSAnyDecisionsAvailable());
        assertFalse(scn.DSCardActionAvailable(ev9d9));
    }

    private int DSForceDrainAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        scn.PassAllResponsesUntil("Choose Force to lose");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void EV9D9MayForceDrainAtIncineratorWithoutAbility() {
        var scn = GetScenario();
        var incinerator = scn.GetLSCard("incinerator");
        var ev9d9 = scn.GetDSCard("ev9d9");
        scn.StartGame();
        scn.MoveLocationToTable(incinerator);
        scn.MoveCardsToLocation(incinerator, ev9d9);
        assertEquals(1, DSForceDrainAt(scn, incinerator));
    }

    @Test
    public void EV9D9AddsOneToForceDrainForEachOtherDroidPresent() {
        var scn = GetScenario();
        //test1: no Light Side icon at Droid Workshop, so 0 plus two droids; Vader does not count
        var ev9d9 = scn.GetDSCard("ev9d9");
        var workshop = scn.GetDSCard("workshop");
        var powerdroid = scn.GetDSCard("powerdroid");
        var r4m9 = scn.GetDSCard("r4m9");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(workshop);
        scn.MoveCardsToLocation(workshop, ev9d9, powerdroid, r4m9, vader);
        assertEquals(2, DSForceDrainAt(scn, workshop)); //test1
    }

    @Test
    public void EV9D9CountsCaptiveDroids() {
        var scn = GetScenario();
        //test1: no Light Side icon, so 0 plus C-3PO, held captive by Vader
        var threepio = scn.GetLSCard("threepio");
        var ev9d9 = scn.GetDSCard("ev9d9");
        var vader = scn.GetDSCard("vader");
        var powerdroid = scn.GetDSCard("powerdroid");
        var workshop = scn.GetDSCard("workshop");
        scn.StartGame();
        scn.MoveLocationToTable(workshop);
        scn.MoveCardsToLocation(workshop, ev9d9, vader, threepio);
        scn.CaptureCardWith(vader, threepio);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), powerdroid);
        assertEquals(1, DSForceDrainAt(scn, workshop)); //test1
    }

    @Test
    public void EV9D9CountsOpponentsDroidThatIsNotCaptive() {
        var scn = GetScenario();
        var threepio = scn.GetLSCard("threepio");
        var incinerator = scn.GetLSCard("incinerator");
        var ev9d9 = scn.GetDSCard("ev9d9");
        scn.StartGame();
        scn.MoveLocationToTable(incinerator);
        scn.MoveCardsToLocation(incinerator, ev9d9, threepio);
        assertEquals(1 + 1, DSForceDrainAt(scn, incinerator));
    }

    @Test
    public void EV9D9MayNotForceDrainAtOtherSites() {
        var scn = GetScenario();
        var ev9d9 = scn.GetDSCard("ev9d9");
        var r4m9 = scn.GetDSCard("r4m9");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, ev9d9, r4m9);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSForceDrainAvailable(site));
    }

    @Test
    public void EV9D9DoesNotAddToForceDrainsAtOtherSites() {
        var scn = GetScenario();
        var ev9d9 = scn.GetDSCard("ev9d9");
        var r4m9 = scn.GetDSCard("r4m9");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), ev9d9, r4m9, vader);
        assertEquals(1, DSForceDrainAt(scn, scn.GetLSStartingLocation()));
    }

    @Test
    public void EV9D9MayForceDrainAtDroidJunkheap() {
        var scn = GetScenario();
        var ev9d9 = scn.GetDSCard("ev9d9");
        var junkheap = scn.GetDSCard("junkheap");
        var crawler = scn.GetDSCard("crawler");
        var powerdroid = scn.GetDSCard("powerdroid");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), crawler);
        scn.MoveLocationToTable(junkheap);
        scn.MoveCardsToLocation(junkheap, ev9d9, powerdroid);
        assertEquals(1, DSForceDrainAt(scn, junkheap));
    }
}
