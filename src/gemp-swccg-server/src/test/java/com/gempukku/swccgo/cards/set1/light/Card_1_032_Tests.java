package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_032_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bantha", "1_32");
                    put("r2", "2_14");
                    put("speeder", "1_151");
                    put("rebel", "1_28");
                    put("bay", "1_129");
                    put("tatooine", "1_127");
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                    put("site", "1_132");
                }},
                new HashMap<>() {{
                    put("damage", "1_222");
                    put("droid", "2_99");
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
    public void WED9M1BanthaDroidStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bantha").getBlueprint();

        assertEquals("WED-9-M1 'Bantha' Droid", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{ add(ModelType.MAINTENANCE); }});
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private float Immunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void WED9M1BanthaDroidAddsImmunityToYourVehiclesAndDroidsAtSameLocation() {
        var scn = GetScenario();
        //test1: your droids (itself too) and vehicles there
        //test2: not other characters, opponent's droids or droids elsewhere
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("bantha"), scn.GetLSCard("speeder"), scn.GetLSCard("rebel"), scn.GetDSCard("droid"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("r2"));
        assertEquals(2, Immunity(scn, scn.GetLSCard("bantha")), scn.epsilon); //test1
        assertEquals(2, Immunity(scn, scn.GetLSCard("speeder")), scn.epsilon);
        assertEquals(0, Immunity(scn, scn.GetLSCard("rebel")), scn.epsilon); //test2
        assertEquals(0, Immunity(scn, scn.GetDSCard("droid")), scn.epsilon);
        assertEquals(0, Immunity(scn, scn.GetLSCard("r2")), scn.epsilon);
    }

    private VirtualTableScenario BanthaAt(String site) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLocation(site.isEmpty() ? scn.GetDSStartingLocation() : scn.GetLSCard(site), scn.GetLSCard("bantha"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"));
        return scn;
    }

    @Test
    public void WED9M1BanthaDroidAtDockingBayAddsImmunityToYourStarfightersAtRelatedSystem() {
        //test1: at the docking bay; test2: at another Tatooine site
        var scn = BanthaAt("bay");
        assertEquals(3, Immunity(scn, scn.GetLSCard("xwing")), scn.epsilon); //test1
        scn = BanthaAt("");
        assertEquals(0, Immunity(scn, scn.GetLSCard("xwing")), scn.epsilon); //test2
    }

    private void DSDeploysLateralDamage(VirtualTableScenario scn) {
        var damage = scn.GetDSCard("damage");
        scn.MoveCardsToDSHand(damage);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(damage);
        scn.DSChooseCard(scn.GetLSCard("tatooine"));
        scn.DSChooseCard(scn.GetLSCard("xwing"));
    }

    @Test
    public void WED9M1BanthaDroidAtDockingBayMayCancelLateralDamageBeingPlayed() {
        var scn = BanthaAt("bay");
        DSDeploysLateralDamage(scn);
        scn.LSUseCardAction(scn.GetLSCard("bantha"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("damage"));
    }

    @Test
    public void WED9M1BanthaDroidAtDockingBayMayCancelLateralDamageOnTable() {
        var scn = BanthaAt("bay");
        DSDeploysLateralDamage(scn);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("tatooine"), scn.GetDSCard("damage")));
        scn.LSUseCardAction(scn.GetLSCard("bantha"));
        scn.LSChooseCard(scn.GetDSCard("damage"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("damage"));
    }

    @Test
    public void WED9M1BanthaDroidAwayFromDockingBayMayNotCancelLateralDamage() {
        var scn = BanthaAt("");
        DSDeploysLateralDamage(scn);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("bantha")));
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("bantha")));
    }
}
