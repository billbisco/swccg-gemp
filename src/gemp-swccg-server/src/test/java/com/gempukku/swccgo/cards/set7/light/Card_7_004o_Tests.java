package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/** Ben Kenobi */
public class Card_7_004o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_4o"); // Ben Kenobi
                    put("beru", "1_2"); // Beru Lars
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("tarkin", "15_162"); // Governor Tarkin
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BenKenobiPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ben Kenobi", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.WARRIOR);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetEndedBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("beru"), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(scn.GetLSCard("beru"));
        scn.PassAllResponses();
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassDamageSegmentActions();
        return scn;
    }

    @Test
    public void BenKenobiPrintedRevivesCharacterForfeitedFromSameSite() {
        var scn = GetEndedBattle();
        scn.LSUseCardAction(scn.GetLSCard("card"), "evive");
        scn.LSChooseCard(scn.GetLSCard("beru"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("beru"));
    }

    @Test
    public void BenKenobiPrintedMayDeclineToRevive() {
        var scn = GetEndedBattle();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("beru"));
    }

    @Test
    public void BenKenobiPrintedIsImmuneToAttritionLessThanFive() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
    }
}
