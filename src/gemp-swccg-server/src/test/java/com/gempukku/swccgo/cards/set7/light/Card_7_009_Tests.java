package com.gempukku.swccgo.cards.set7.light;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_7_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_9");
                    put("luke", "1_19");
                    put("strongluke", "4_1");
                    put("biggs", "1_3");
                    put("fixer", "1240_70");
                    put("anchorhead", "7_129");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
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
    public void CamieStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Camie", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    @Test
    public void CamieDeploysFreeToAnchorheadOnly() {
        var scn = GetScenario();
        var anchorhead = scn.GetLSCard("anchorhead");
        var card = scn.GetLSCard("card");

        scn.StartGame();
        scn.MoveLocationToTable(anchorhead);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(card, anchorhead);
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void CamieCostsOneForceElsewhere() {
        var scn = GetScenario();
        var anchorhead = scn.GetLSCard("anchorhead");
        var card = scn.GetLSCard("card");
        var dsite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(anchorhead);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(card, dsite);
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void CamieForfeitPlusOneWhenPresentWithFixer() {
        var scn = GetScenario();
        var dsite = scn.GetDSStartingLocation();
        var card = scn.GetLSCard("card");
        var lsite = scn.GetLSStartingLocation();
        var fixer = scn.GetLSCard("fixer");

        scn.StartGame();
        scn.MoveCardsToLocation(dsite, card);
        scn.MoveCardsToLocation(lsite, fixer);
        assertEquals(3, scn.GetForfeit(card));
        scn.MoveCardsToLocation(dsite, fixer);
        assertEquals(4, scn.GetForfeit(card));
    }

    @Test
    public void CamieDeploysLukeBiggsOrFixerToSameTatooineSiteFromReserveDeckOncePerDeployPhase() {
        var scn = GetScenario();
        var dsite = scn.GetDSStartingLocation();
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");
        var strongluke = scn.GetLSCard("strongluke");
        var biggs = scn.GetLSCard("biggs");
        var fixer = scn.GetLSCard("fixer");
        var rebel = scn.GetLSCard("rebel");

        scn.StartGame();
        scn.MoveCardsToLocation(dsite, card);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(luke, strongluke, biggs, fixer, rebel);
        scn.LSUseCardAction(card, "Deploy card from Reserve Deck");
        dbg(scn);
        assertEquals(3, scn.LSGetSelectableCount());
        scn.LSChooseCard(luke);
        dbg(scn);
        scn.PassAllResponses();
        assertAtLocation(dsite, luke);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(card));
    }

    @Test
    public void CamieMayNotDeployCardsWhileNotAtATatooineSite() {
        var scn = GetScenario();
        var lsite = scn.GetLSStartingLocation();
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLocation(lsite, card);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(luke);
        assertFalse(scn.LSCardActionAvailable(card));
    }

    private static void dbg(VirtualTableScenario scn) {
        for (String p : new String[]{scn.DS, scn.LS}) {
            var d = scn.GetAwaitingDecision(p);
            if (d == null) continue;
            var a = d.getDecisionParameters();
            var b = new StringBuilder();
            for (String k : new String[]{"actionText", "results", "cardId", "blueprintId", "selectable", "max"}) if (a.get(k) != null) b.append(" ").append(k).append("=").append(String.join(",", a.get(k)));
            System.out.println("DBG " + scn.GetCurrentPhase() + " " + p + " " + d.getText() + b);
        }
    }
}
