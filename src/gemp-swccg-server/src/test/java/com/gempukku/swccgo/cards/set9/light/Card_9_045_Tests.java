package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.JediTestStatus;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class Card_9_045_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yoda", "4_2");
                    put("son", "4_1");
                    put("domain", "4_76");
                    put("way", "9_45");
                    put("hut", "4_89");
                    put("jungle", "4_86");
                    put("surprise", "1_113");
                    put("chewie", "2_3");
                }},
                new HashMap<>() {{
                    put("stun", "1_268");
                    put("trooper", "1_194");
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
    public void TheWayOfThingsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("way").getBlueprint();

        assertEquals("The Way Of Things", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private boolean LSOffered(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(card);
    }

    private float Landspeed(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getLandspeed(scn.gameState(), card);
    }

    private void training(VirtualTableScenario scn) {
        var yoda = scn.GetLSCard("yoda");
        var son = scn.GetLSCard("son");
        var domain = scn.GetLSCard("domain");
        var hut = scn.GetLSCard("hut");
        var jungle = scn.GetLSCard("jungle");
        var chewie = scn.GetLSCard("chewie");

        scn.StartGame();
        scn.MoveLocationToTable(hut);
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLocation(hut, yoda, son);
        scn.MoveCardsToLocation(jungle, chewie);
        scn.AttachCardsTo(jungle, domain);
        domain.setTargetedCard(TargetId.JEDI_TEST_MENTOR, null, yoda, Filters.sameCardId(yoda));
        domain.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, son, Filters.sameCardId(son));
    }

    @Test
    public void TheWayOfThingsCompletesThirdJediTestWhenApprenticeIsPresentWithIt() {
        var scn = GetScenario();
        var son = scn.GetLSCard("son");
        var domain = scn.GetLSCard("domain");
        var way = scn.GetLSCard("way");
        var jungle = scn.GetLSCard("jungle");

        training(scn);
        scn.MoveCardsToLSHand(way);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(way);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, way);
        //test1: the apprentice is at another site
        assertNotEquals(JediTestStatus.COMPLETED, domain.getJediTestStatus()); //test1

        //test2: the apprentice comes to the Jedi Test
        scn.SkipToPhase(Phase.MOVE);
        scn.LSMoveCard(son, jungle);
        scn.PassAllResponses();
        assertEquals(JediTestStatus.COMPLETED, domain.getJediTestStatus()); //test2
    }

    @Test
    public void TheWayOfThingsMakesApprenticeOnDagobahLandspeedTwo() {
        var scn = GetScenario();
        var son = scn.GetLSCard("son");
        var chewie = scn.GetLSCard("chewie");
        var way = scn.GetLSCard("way");

        training(scn);
        scn.MoveCardsToLSSideOfTable(way);
        assertEquals(2, Landspeed(scn, son), scn.epsilon);
        assertEquals(1, Landspeed(scn, chewie), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), son);
        assertEquals(1, Landspeed(scn, son), scn.epsilon);
    }

    private boolean maySurpriseAssaultAForceDrain(VirtualTableScenario scn, boolean withTheWayOfThings) {
        var surprise = scn.GetLSCard("surprise");
        var way = scn.GetLSCard("way");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        if (withTheWayOfThings) {
            scn.MoveCardsToLSSideOfTable(way);
        }
        scn.MoveCardsToLocation(site, vader);
        scn.MoveCardsToLSHand(surprise);
        scn.LSActivateForceCheat(2);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        return LSOffered(scn, surprise);
    }

    @Test
    public void TheWayOfThingsKeepsYouFromPlayingSurpriseAssault() {
        var scn = GetScenario();
        assertFalse(maySurpriseAssaultAForceDrain(scn, true));
        assertTrue(maySurpriseAssaultAForceDrain(GetScenario(), false));
    }

    @Test
    public void TheWayOfThingsKeepsApprenticeFromBeingTargetedBySetForStun() {
        var scn = GetScenario();
        var son = scn.GetLSCard("son");
        var way = scn.GetLSCard("way");
        var jungle = scn.GetLSCard("jungle");
        var stun = scn.GetDSCard("stun");
        var trooper = scn.GetDSCard("trooper");

        training(scn);
        scn.MoveCardsToLSSideOfTable(way);
        assertFalse(Filters.canBeTargetedBy(stun).accepts(scn.game(), son));
        assertTrue(Filters.canBeTargetedBy(trooper).accepts(scn.game(), son));
    }
}
