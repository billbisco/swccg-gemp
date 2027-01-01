package com.gempukku.swccgo.cards.set8.dark;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_8_149_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("assets", "5_23");
                    put("momaw", "1_20");
                    put("leia", "1_17");
                    put("han", "1_11");
                    put("threepio", "1_5");
                    put("sense", "1_109");
                }},
                new HashMap<>() {{
                    put("course", "8_149");
                    put("vader", "1_168");
                    put("epp", "5_97");
                }},
                30, 30,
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
    public void MainCourseStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("course").getBlueprint();

        assertEquals("Main Course", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private static final String ONE = "Draw one destiny";
    private static final String TWO = "Draw two destiny";

    @Test
    public void MainCourseUsedCancelsFrozenAssetsAndIsImmuneToSense() {
        var scn = GetScenario();
        var course = scn.GetDSCard("course");
        var assets = scn.GetLSCard("assets");
        scn.MoveCardsToDSHand(course);
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"));
        scn.MoveCardsToLSSideOfTable(assets);
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayUsedInterrupt(course);
        scn.DSChooseCard(assets);
        scn.LSExpectDecision("Playing");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("sense")));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, assets);
        assertInZone(Zone.TOP_OF_USED_PILE, course);
    }

    /** Light Side draws a battle destiny of 6 with the given characters against Vader. */
    private VirtualTableScenario initialAttritionAgainstVader(String... lightCharacters) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(scn.GetDSCard("course"));
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSFiller(1), scn.GetLSFiller(2));
        for (var character : lightCharacters) {
            scn.MoveCardsToLocation(site, character.equals("epp") ? scn.GetDSCard("epp") : scn.GetLSCard(character));
        }
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(1);
        scn.PrepareLSDestiny(6);
        scn.SkipBattleDestinyDraws(true);
        assertEquals(6, scn.GetUnpaidDSAttrition());
        if (scn.GetDecidingPlayer().equals(scn.LS)) {
            scn.LSPass();
        }
        return scn;
    }

    @Test
    public void MainCourseLostSubtractsOneDestinyFromOpponentsAttritionAndTotalPower() {
        var scn = initialAttritionAgainstVader("momaw", "leia");
        int darkPower = scn.GetDSTotalPower();
        int lightPower = scn.GetLSTotalPower();
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("course"), TWO));
        scn.PrepareDSDestiny(2);
        scn.DSPlayCard(scn.GetDSCard("course"), ONE);
        scn.PassAllResponses();
        assertEquals(4, scn.GetUnpaidDSAttrition());
        assertEquals(lightPower - 2 - darkPower, scn.GetUnpaidDSBattleDamage());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("course"));
    }

    @Test
    public void MainCourseLostDrawsTwoDestinyIfRebelIsHan() {
        var scn = initialAttritionAgainstVader("momaw", "han");
        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(3);
        scn.DSPlayCard(scn.GetDSCard("course"), TWO);
        scn.PassAllResponses();
        assertEquals(1, scn.GetUnpaidDSAttrition());
        assertEquals(0, scn.GetUnpaidDSBattleDamage());
    }

    @Test
    public void MainCourseLostNeedsOpponentsAlienAndNoProtocolDroidInBattle() {
        for (var extra : new String[][]{{"leia"}, {"momaw", "leia", "threepio"}, {"momaw", "leia", "epp"}}) {
            var scn = initialAttritionAgainstVader(extra);
            assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("course")));
        }
    }
}
