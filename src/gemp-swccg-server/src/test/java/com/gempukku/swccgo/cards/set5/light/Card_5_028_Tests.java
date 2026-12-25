package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_5_028_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("effect", "5_28");
                    put("leia", "1_17");
                    put("pilot", "1_27");
                    put("pilot2", "1_27");
                    put("pilot3", "1_27");
                    put("han", "1_11");
                    put("jungle", "1_137");
                    put("throne", "1_138");
                    put("falcon", "1_143");
                    put("tibrin", "6_87");
                    put("xwing", "1_146");
                    put("bravo", "14_58");
                }},
                new HashMap<>() {{
                }},
                10, 10,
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
    public void LeiaOfAlderaanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("effect").getBlueprint();

        assertEquals("Leia Of Alderaan", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("The face that launched a thousand starships.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    private VirtualTableScenario leiaAt(String location) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("jungle"));
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        if(location.equals("tibrin")) {
            scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("falcon"));
            scn.BoardAsPassenger(scn.GetLSCard("falcon"), scn.GetLSCard("leia"));
        }
        else
            scn.MoveCardsToLocation(scn.GetLSCard(location), scn.GetLSCard("leia"));
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("effect"));
        return scn;
    }

    private void expectDeployCost(VirtualTableScenario scn, String card, PhysicalCardImpl location, int cost) {
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(location);
        scn.PassAllResponses();
        assertAtLocation(location, scn.GetLSCard(card));
        assertEquals(force - cost, scn.GetLSForcePileCount());
        scn.DSPass();
    }

    @Test
    public void LeiaOfAlderaanAddsTwoToPowerOfYourNonuniqueRebelsAtSameAndAdjacentSites() {
        var scn = leiaAt("jungle");
        scn.MoveCardsToLocation(scn.GetLSCard("jungle"), scn.GetLSCard("pilot"), scn.GetLSCard("han"));
        scn.MoveCardsToLocation(scn.GetLSCard("throne"), scn.GetLSCard("pilot2"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("pilot3"));
        assertEquals(2, scn.GetPower(scn.GetLSCard("pilot")));
        assertEquals(2, scn.GetPower(scn.GetLSCard("pilot2")));
        assertEquals(0, scn.GetPower(scn.GetLSCard("pilot3")));
        assertEquals(3, scn.GetPower(scn.GetLSCard("han")));
    }

    @Test
    public void LeiaOfAlderaanMakesYourNonuniqueRebelsDeployMinusTwoToSameAndAdjacentSites() {
        var scn = leiaAt("jungle");
        scn.MoveCardsToLSHand(scn.GetLSCard("pilot"), scn.GetLSCard("pilot2"), scn.GetLSCard("pilot3"), scn.GetLSCard("han"));
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        expectDeployCost(scn, "pilot", scn.GetLSCard("jungle"), 0);
        expectDeployCost(scn, "pilot2", scn.GetLSCard("throne"), 0);
        expectDeployCost(scn, "pilot3", scn.GetLSStartingLocation(), 2);
        expectDeployCost(scn, "han", scn.GetLSCard("jungle"), 3);
    }

    @Test
    public void LeiaOfAlderaanGivesNoBonusAwayFromRebelBase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"), scn.GetLSCard("pilot"));
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("effect"));
        assertEquals(0, scn.GetPower(scn.GetLSCard("pilot")));
    }

    @Test
    public void LeiaOfAlderaanMakesYourNonuniqueStarfightersDeployMinusTwoToSameSystem() {
        var scn = leiaAt("tibrin");
        scn.MoveCardsToLSHand(scn.GetLSCard("xwing"), scn.GetLSCard("bravo"));
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        expectDeployCost(scn, "xwing", scn.GetLSCard("tibrin"), 0);
        expectDeployCost(scn, "bravo", scn.GetLSCard("tibrin"), 2);
    }
}
