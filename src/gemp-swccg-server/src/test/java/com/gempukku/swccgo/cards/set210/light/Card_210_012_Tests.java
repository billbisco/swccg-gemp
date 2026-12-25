package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_210_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dash", "210_12");
                    put("outrider", "10_17");
                    put("yavin", "1_135");
                    put("leebo", "10_9");
                    put("rebel", "1_28");
                    put("momaw", "1_20");
                }},
                new HashMap<>() {{
                    put("jabba", "7_182");
                    put("vader", "1_168");
                    put("fett", "108_5");
                    put("thok", "13_92");
                    put("trooper", "1_194");
                    put("eisley", "1_295");
                }},
                20,
                20,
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
    public void DashRendarStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("dash").getBlueprint();

        assertEquals("Dash Rendar", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_10);
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.REFLECTIONS_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GAMBLER);
            add(Keyword.SMUGGLER);
        }});
        assertTrue(card.hasPersona(Persona.DASH));
        assertEquals(Species.CORELLIAN, card.getSpecies());
    }

    @Test
    public void DashRendarAddsThreeToPowerOfAnythingPiloted() {
        var scn = GetScenario();
        var dash = scn.GetLSCard("dash");
        var outrider = scn.GetLSCard("outrider");
        var yavin = scn.GetLSCard("yavin");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, outrider);
        scn.BoardAsPilot(outrider, dash);
        assertEquals(3 + 3, scn.GetPower(outrider));
    }

    @Test
    public void DashRendarMovesAsReact() {
        var scn = GetScenario();
        var dash = scn.GetLSCard("dash");
        var rebel = scn.GetLSCard("rebel");
        var vader = scn.GetDSCard("vader");
        var eisley = scn.GetDSCard("eisley");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(eisley, rebel, vader);
        scn.MoveCardsToLocation(dsSite, dash);
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(eisley);
        scn.PassForceUseResponses();
        scn.LSUseCardAction(dash);
        scn.LSChooseCard(eisley);
        scn.PassAllResponses();
        assertAtLocation(eisley, dash);
    }

    private VirtualTableScenario BattleWithDestinyDraws(String opponent, boolean withLeebo) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToLocation(site, scn.GetLSCard("dash"), scn.GetLSCard("momaw"), scn.GetDSCard(opponent));
        if (withLeebo) {
            scn.MoveCardsToLocation(site, scn.GetLSCard("leebo"));
        }
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        scn.PassDeployActions();
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        scn.PrepareLSDestiny(4);
        scn.PrepareLSDestiny(1);
        scn.PrepareDSDestiny(5);
        scn.SkipToEndOfPowerSegment(true);
        return scn;
    }

    @Test
    public void DashRendarDestinyReducesOpponentsPowerAndAttrition() {
        //test1: total power 2 + 6 + 6 (5, +1 for Vader) - 4 against 3 + 1 + 1; test2: attrition 6 - 4
        var scn = BattleWithDestinyDraws("jabba", false);
        var dash = scn.GetLSCard("dash");
        assertEquals(2 + 6 + 6, scn.GetDSTotalPower());
        scn.LSUseCardAction(dash);
        scn.PassAllResponses();
        assertEquals(10 - (3 + 1 + 1), scn.GetUnpaidLSBattleDamage()); //test1
        assertEquals(6 - 4, scn.GetUnpaidLSAttrition()); //test2
    }

    @Test
    public void DashRendarOffersDestinyWithLeeboOrOpponentsGangsterPermanentWeaponOrMaintenanceCard() {
        //test1: gangster, permanent weapon, maintenance; test2: Leebo; test3: none of them
        for (String opponent : new String[] { "jabba", "fett", "thok" }) {
            var scn = BattleWithDestinyDraws(opponent, false);
            assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("dash"), "Reduce")); //test1
        }
        var scn = BattleWithDestinyDraws("trooper", true);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("dash"), "Reduce")); //test2
        scn = BattleWithDestinyDraws("trooper", false);
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("dash"), "Reduce")); //test3
    }
}
