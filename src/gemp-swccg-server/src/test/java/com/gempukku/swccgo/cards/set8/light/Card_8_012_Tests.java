package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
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

/** Ewok Spearman */
public class Card_8_012_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "8_12"); // Ewok Spearman
                    put("sentry", "8_11"); // Ewok Sentry
                    put("forest", "8_72"); // Endor: Dense Forest
                    put("village", "8_73"); // Endor: Ewok Village
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("endor", "8_157"); // Endor
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EwokSpearmanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ewok Spearman", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void EwokSpearmanDeploysOnlyOnEndor() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("forest")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        scn.LSChooseCard(scn.GetLSCard("forest"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("forest"), scn.GetLSCard("card"));
    }

    @Test
    public void EwokSpearmanPowerAndForfeitGrowForEachLightSideIconAtSameEndorSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveLocationToTable(scn.GetLSCard("village"));
        scn.MoveCardsToLocation(scn.GetLSCard("village"), scn.GetLSCard("card"));
        assertEquals(1 + scn.GetLSIconsOnLocation(scn.GetLSCard("village")), scn.GetPower(scn.GetLSCard("card")));
        assertEquals(1 + scn.GetLSIconsOnLocation(scn.GetLSCard("village")), scn.GetForfeit(scn.GetLSCard("card")));
        assertTrue(scn.GetLSIconsOnLocation(scn.GetLSCard("village")) > 0);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(1, scn.GetPower(scn.GetLSCard("card")));
        assertEquals(1, scn.GetForfeit(scn.GetLSCard("card")));
    }

    @Test
    public void EwokSpearmanDrawsBattleDestinyWhenPresentWithAnotherEwokOnEndor() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSCard("card"), scn.GetLSCard("sentry"), scn.GetDSCard("trooper"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("forest"));
        assertEquals(1, scn.GetLSBattleDestinyCount());
        assertEquals(0, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void EwokSpearmanDrawsNoBattleDestinyAloneOrAwayFromEndor() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSCard("card"), scn.GetDSCard("trooper"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("forest"));
        assertEquals(0, scn.GetLSBattleDestinyCount());
        scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("sentry"), scn.GetDSCard("trooper"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        assertEquals(0, scn.GetLSBattleDestinyCount());
    }
}
