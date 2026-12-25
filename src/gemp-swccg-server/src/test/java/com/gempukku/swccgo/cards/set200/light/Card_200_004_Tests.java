package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Captain Yutani With Blaster Cannon */
public class Card_200_004_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "200_4"); // Captain Yutani With Blaster Cannon
                    put("cannon", "3_72"); // Atgar Laser Cannon
                    put("mosEisley", "1_133"); // Tatooine: Mos Eisley
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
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
    public void CaptainYutaniWithBlasterCannonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Captain Yutani With Blaster Cannon", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.VIRTUAL_SET_0);
            add(Icon.WARRIOR);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
            add(Keyword.CAPTAIN);
        }});
        assertTrue(card.hasPersona(Persona.YUTANI));
    }

    @Test
    public void CaptainYutaniWithBlasterCannonBlasterCannonHitsTargetAtAdjacentSiteForFreeAndResetsForfeit() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");

        FireAtVader(scn, 6);
        assertTrue(vader.isHit());
        assertEquals(0, scn.GetForfeit(vader));
    }

    @Test
    public void CaptainYutaniWithBlasterCannonBlasterCannonMissesWhenDestinyPlusOneOnlyEqualsDefenseValue() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");

        FireAtVader(scn, 5);
        assertFalse(vader.isHit());
    }

    @Test
    public void CaptainYutaniWithBlasterCannonPowersArtilleryWeaponsHere() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var cannon = scn.GetLSCard("cannon");
        var mosEisley = scn.GetLSCard("mosEisley");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        scn.AttachCardsTo(dsSite, cannon);
        assertFalse(scn.game().getModifiersQuerying().isPowered(scn.gameState(), cannon));
        scn.MoveCardsToLocation(dsSite, card);
        assertTrue(scn.game().getModifiersQuerying().isPowered(scn.gameState(), cannon));
        scn.MoveCardsToLocation(mosEisley, card);
        assertFalse(scn.game().getModifiersQuerying().isPowered(scn.gameState(), cannon));
    }

    private void FireAtVader(VirtualTableScenario scn, int destiny) {
        var card = scn.GetLSCard("card");
        var vader = scn.GetDSCard("vader");
        var mosEisley = scn.GetLSCard("mosEisley");
        var dsSite = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(dsSite, card);
        scn.MoveCardsToLocation(mosEisley, vader, scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(mosEisley);
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(card, "Fire");
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
    }
}
