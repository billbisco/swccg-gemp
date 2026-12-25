package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_3_020_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_20");
                    put("xwing", "1_146");
                    put("red1", "1_144");
                    put("bay", "3_59");
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                    put("corridor", "3_58");
                }},
                new HashMap<>() {{
                    put("doors", "3_111");
                    put("sunsdown", "1_230");
                    put("hoth", "3_143");
                    put("perimeter", "3_144");
                }},
                15, 15,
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
    public void TamizanderReyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertTrue(card.hasPowerAttribute());
        assertEquals(1, card.getPower(), scn.epsilon);
        assertTrue(card.hasAbilityAttribute());
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertTrue(card.hasLandspeedAttribute());
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertTrue(card.hasForfeitAttribute());
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.PILOT);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TamizanderReyAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var red1 = scn.GetLSCard("red1");
        var hoth = scn.GetDSCard("hoth");
        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveCardsToLocation(hoth, red1);
        scn.BoardAsPilot(red1, scn.GetLSCard("card"));
        assertEquals(5, scn.GetPower(red1));
    }

    /** Echo Docking Bay, Echo Corridor and the 3rd marker, with nighttime on Hoth and The Shield Doors Must Be Closed. */
    private void HothAtNight(VirtualTableScenario scn) {
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveLocationToTable(scn.GetLSCard("corridor"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveLocationToTable(scn.GetDSCard("perimeter"));
        scn.AttachCardsTo(scn.GetDSCard("hoth"), scn.GetDSCard("sunsdown"));
        scn.AttachCardsTo(scn.GetLSCard("bay"), scn.GetDSCard("doors"));
        assertTrue(scn.IsNighttimeAt(scn.GetLSCard("bay")));
    }

    @Test
    public void TamizanderReyLetsOneCharacterOnHothIgnoreTheShieldDoors() {
        var scn = GetScenario();
        //test1: the chosen trooper may leave the docking bay
        //test2: the other one still may not
        //test3: once per turn
        //test4: only this turn
        var tamizander = scn.GetLSCard("card");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var bay = scn.GetLSCard("bay");
        var perimeter = scn.GetDSCard("perimeter");

        scn.StartGame();
        HothAtNight(scn);
        scn.MoveCardsToLocation(bay, tamizander, trooper, trooper2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(tamizander);
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(tamizander)); //test3
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.MOVE);
        scn.LSUseCardAction(trooper2, "Move");
        assertFalse(scn.LSHasCardChoiceAvailable(perimeter)); //test2
        scn.LSPass();
        assertTrue(scn.IsAdjacentTo(bay, perimeter));
        scn.LSMoveCard(trooper, perimeter);
        scn.PassAllResponses();
        assertAtLocation(perimeter, trooper); //test1
    }

    @Test
    public void TamizanderReyMayOnlyAllowThatWhileAtEchoDockingBay() {
        var scn = GetScenario();
        //test1: at the neighbouring Echo Corridor there is no such action
        //test2: at the docking bay there is, also during the opponent's turn
        var tamizander = scn.GetLSCard("card");
        var bay = scn.GetLSCard("bay");

        scn.StartGame();
        HothAtNight(scn);
        scn.MoveCardsToLocation(scn.GetLSCard("corridor"), tamizander);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(tamizander)); //test1
        scn.MoveCardsToLocation(bay, tamizander);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(tamizander)); //test2
    }

    @Test
    public void TamizanderReyLetsYourStarshipsMoveFreeFromSameExteriorSite() {
        var scn = GetScenario();
        //test1: taking off from his exterior site is free
        //test2: without him it costs 1
        var tamizander = scn.GetLSCard("card");
        var xwing = scn.GetLSCard("xwing");
        var perimeter = scn.GetDSCard("perimeter");

        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(perimeter, tamizander, xwing);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.EnsureLSForcePile(3);
        int before = scn.GetLSForcePileCount();
        scn.LSUseCardAction(xwing, "Take off");
        scn.LSChooseCard(scn.GetDSCard("hoth"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("hoth"), xwing);
        assertEquals(before, scn.GetLSForcePileCount()); //test1
        scn.MoveCardsToLocation(perimeter, xwing);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), tamizander);
        scn.SkipToLSTurn(Phase.MOVE);
        before = scn.GetLSForcePileCount();
        scn.LSUseCardAction(xwing, "Take off");
        scn.LSChooseCard(scn.GetDSCard("hoth"));
        scn.PassAllResponses();
        assertEquals(before - 1, scn.GetLSForcePileCount()); //test2
    }
}
