package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_231_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ruins", "2_68");
                    put("leia", "1_17");
                    put("rebel", "1_28");
                    put("artoo", "6_3");
                    put("hq", "7_134");
                }},
                new HashMap<>() {{
                    put("card", "1_231");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                }},
                60, 60,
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
    public void TacticalReCallStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Tactical Re-Call", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.UTINNI, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
    }

    private void winBattleAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        var ruins = scn.GetLSCard("ruins");
        var hq = scn.GetLSCard("hq");
        var leia = scn.GetLSCard("leia");
        var rebel = scn.GetLSCard("rebel");
        var artoo = scn.GetLSCard("artoo");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");
        var card = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveLocationToTable(ruins);
        scn.MoveLocationToTable(hq);
        scn.MoveCardsToLocation(site, leia, rebel, artoo, vader, tarkin);
        scn.MoveCardsToDSHand(card);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCardPlayAvailable(card));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
    }

    @Test
    public void TacticalReCallReducesLeiaByThreeUntilSheReachesIt() {
        var scn = GetScenario();
        var lsite = scn.GetLSStartingLocation();
        var card = scn.GetDSCard("card");
        var ruins = scn.GetLSCard("ruins");
        var hq = scn.GetLSCard("hq");
        var dsite = scn.GetDSStartingLocation();
        var leia = scn.GetLSCard("leia");
        var rebel = scn.GetLSCard("rebel");
        var vader = scn.GetDSCard("vader");
        var artoo = scn.GetLSCard("artoo");

        winBattleAt(scn, lsite);
        scn.DSPlayCard(card);
        assertTrue(scn.DSHasCardChoicesAvailable(ruins, hq));
        assertFalse(scn.DSHasCardChoiceAvailable(dsite));
        scn.DSChooseCard(ruins);
        assertTrue(scn.DSHasCardChoicesAvailable(leia, rebel, vader));
        assertFalse(scn.DSHasCardChoiceAvailable(artoo));
        scn.DSChooseCard(leia);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(ruins, card));
        assertEquals(0, scn.GetPower(leia));
        assertEquals(3, scn.GetForfeit(leia));
        assertEquals(1, scn.GetPower(rebel));
        scn.PassAllResponses();
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.MoveCardsToLocation(hq, leia);
        scn.SkipToLSTurn(Phase.MOVE);
        assertEquals(3, scn.GetForfeit(leia));
        scn.LSMoveCard(leia, ruins);
        scn.PassAllResponses();
        assertAtLocation(ruins, leia);
        assertInZone(Zone.LOST_PILE, card);
        assertEquals(3, scn.GetPower(leia));
        assertEquals(6, scn.GetForfeit(leia));
    }

    @Test
    public void TacticalReCallReducesAnotherWarriorByTwo() {
        var scn = GetScenario();
        var lsite = scn.GetLSStartingLocation();
        var card = scn.GetDSCard("card");
        var ruins = scn.GetLSCard("ruins");
        var vader = scn.GetDSCard("vader");

        winBattleAt(scn, lsite);
        scn.DSPlayCard(card);
        scn.DSChooseCard(ruins);
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertEquals(4, scn.GetPower(vader));
        assertEquals(6, scn.GetForfeit(vader));
    }

    @Test
    public void TacticalReCallMayNotDeployAtTheBattleSite() {
        var scn = GetScenario();
        var ruins = scn.GetLSCard("ruins");
        var card = scn.GetDSCard("card");
        var hq = scn.GetLSCard("hq");

        winBattleAt(scn, ruins);
        scn.DSPlayCard(card);
        assertTrue(scn.DSHasCardChoiceAvailable(hq));
        assertFalse(scn.DSHasCardChoiceAvailable(ruins));
    }
}
