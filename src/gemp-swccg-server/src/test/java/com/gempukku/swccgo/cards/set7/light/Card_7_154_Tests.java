package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_154_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rogue4", "7_154");
                    put("hobbie", "3_5");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("cannon", "3_74");
                    put("dune", "1_130");
                }},
                new HashMap<>() {{
                    put("perimeter", "3_144");
                    put("ridge", "3_149");
                    put("vader", "1_168");
                    put("guard", "1_194");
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
    public void Rogue4StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("rogue4").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.VEHICLE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
            add(Keyword.SNOWSPEEDER);
            add(Keyword.ROGUE_SQUADRON);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.T_47);
        }});
    }

    @Test
    public void Rogue4CarriesTwoPilotsOrPassengers() {
        var scn = GetScenario();
        var rogue4 = scn.GetLSCard("rogue4");
        var hobbie = scn.GetLSCard("hobbie");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var perimeter = scn.GetDSCard("perimeter");

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(perimeter, rogue4);
        scn.BoardAsPilot(rogue4, luke);
        scn.MoveCardsToLSHand(hobbie, trooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(hobbie);
        assertTrue(scn.LSHasCardChoiceAvailable(rogue4));
        scn.LSChooseCard(rogue4);
        scn.LSChoose("Passenger");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPassenger(rogue4, hobbie));
        scn.DSPass();
        scn.LSDeployCard(trooper);
        assertFalse(scn.LSHasCardChoiceAvailable(rogue4));
    }

    private void DSStartsForceDrain(VirtualTableScenario scn, PhysicalCardImpl drainSite, PhysicalCardImpl speederSite) {
        var rogue4 = scn.GetLSCard("rogue4");
        var luke = scn.GetLSCard("luke");
        var guard = scn.GetDSCard("guard");
        scn.MoveCardsToLocation(drainSite, guard);
        scn.MoveCardsToLocation(speederSite, rogue4);
        scn.BoardAsPilot(rogue4, luke);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.DSForceDrainAt(drainSite);
        assertTrue(scn.LSAnyDecisionsAvailable());
    }

    @Test
    public void Rogue4MayMoveAsReactToHothSite() {
        var scn = GetScenario();
        var rogue4 = scn.GetLSCard("rogue4");
        var perimeter = scn.GetDSCard("perimeter");
        var ridge = scn.GetDSCard("ridge");

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(ridge);
        DSStartsForceDrain(scn, ridge, perimeter);
        scn.LSUseCardAction(rogue4, "react");
        scn.LSChooseCard(ridge);
        scn.PassAllResponses();
        assertAtLocation(ridge, rogue4);
    }

    @Test
    public void Rogue4MayNotMoveAsReactToOtherSite() {
        var scn = GetScenario();
        var rogue4 = scn.GetLSCard("rogue4");
        var dune = scn.GetLSCard("dune");

        scn.StartGame();
        scn.MoveLocationToTable(dune);
        DSStartsForceDrain(scn, scn.GetDSStartingLocation(), dune);
        assertFalse(scn.LSCardActionAvailable(rogue4));
    }

    @Test
    public void Rogue4DualLaserCannonDeploysAndFiresFreeAboard() {
        var scn = GetScenario();
        //test1: no Force used to deploy or fire
        //test2: the cannon's own destiny still decides: 6 - 1 against Vader's ability 6 misses
        var rogue4 = scn.GetLSCard("rogue4");
        var luke = scn.GetLSCard("luke");
        var cannon = scn.GetLSCard("cannon");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), rogue4, vader);
        scn.BoardAsPilot(rogue4, luke);
        scn.MoveCardsToLSHand(cannon);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(cannon);
        scn.LSChooseCard(rogue4);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(rogue4, cannon));
        assertEquals(force, scn.GetLSForcePileCount()); //test1
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(cannon, "Fire");
        scn.LSChooseCard(vader);
        scn.PassWeaponFireWithDestinyDraw();
        assertEquals(force, scn.GetLSForcePileCount());
        assertFalse(vader.isHit()); //test2
    }

    @Test
    public void Rogue4ImmuneToAttritionLessThanThreeOnlyWhenHobbiePiloting() {
        var scn = GetScenario();
        var rogue4 = scn.GetLSCard("rogue4");
        var hobbie = scn.GetLSCard("hobbie");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), rogue4);
        scn.BoardAsPilot(rogue4, luke);
        var query = scn.game().getModifiersQuerying();
        scn.BoardAsPassenger(rogue4, hobbie);
        assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), rogue4), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), hobbie);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.BoardAsPilot(rogue4, hobbie);
        assertEquals(3, query.getImmunityToAttritionLessThan(scn.gameState(), rogue4), scn.epsilon);
    }
}
