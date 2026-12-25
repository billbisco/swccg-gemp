package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_2_076_Tests {
    /** The printing under test; other printings that play the same run these tests too. */
    protected String CardId() {
        return "2_76";
    }

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bantha", CardId());
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                }},
                new HashMap<>() {{
                    put("tusken", "1_196");
                    put("tusken2", "1_196");
                    put("stormtrooper", "1_194");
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
    public void RogueBanthaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bantha").getBlueprint();

        assertEquals("Rogue Bantha", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CREATURE, card.getCardSubtype());
        assertEquals(2, card.getManeuver(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.VEHICLE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BANTHA);
        }});
    }

    private float Ability(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getAbility(scn.gameState(), card);
    }

    @Test
    public void RogueBanthaTramplesOneTuskenRaiderOfYourChoiceWhenBattleIsInitiated() {
        var scn = GetScenario();
        var bantha = scn.GetLSCard("bantha");
        var luke = scn.GetLSCard("luke");
        var tusken = scn.GetDSCard("tusken");
        var tusken2 = scn.GetDSCard("tusken2");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, bantha, luke, tusken, tusken2, stormtrooper);
        assertEquals(0.5f, Ability(scn, bantha), scn.epsilon);
        assertEquals(2, scn.GetPassengerCapacity(bantha));
        scn.DSActivateForceCheat(1);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        assertTrue(scn.LSHasCardChoicesAvailable(tusken, tusken2));
        assertTrue(scn.LSHasCardChoiceNotAvailable(stormtrooper));
        scn.LSChooseCard(tusken2);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, tusken2);
        assertAtLocation(site, tusken, stormtrooper);
    }

    @Test
    public void RogueBanthaMovesAsReact() {
        var scn = GetScenario();
        var bantha = scn.GetLSCard("bantha");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var cantina = scn.GetDSCard("cantina");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, bantha);
        scn.BoardAsPassenger(bantha, trooper);
        scn.MoveCardsToLocation(site, trooper2, stormtrooper);
        scn.LSActivateForceCheat(3);
        scn.DSActivateForceCheat(1);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.LSUseCardAction(bantha, "react");
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, bantha);
    }
}
