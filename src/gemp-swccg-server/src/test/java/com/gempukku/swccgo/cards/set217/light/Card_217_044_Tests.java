package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

/** Profundity: Docking Bay */
public class Card_217_044_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "217_44"); // Profundity: Docking Bay
                    put("bay", "1_129"); // Docking Bay 94
                    put("luke", "1_19"); // Luke Skywalker
                    put("profundity", "207_18"); // Profundity
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("bossk", "4_92"); // Bossk
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ProfundityDockingBayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Profundity: Docking Bay", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EXTERIOR_SITE);
            add(Icon.INTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.STARSHIP_SITE);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DOCKING_BAY);
        }});
    }

    private int GetTransitCost(String player, boolean from, boolean vaderHere) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("profundity"));
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        var start = from ? scn.GetLSCard("card") : scn.GetLSCard("bay");
        var end = from ? scn.GetLSCard("bay") : scn.GetLSCard("card");
        if (vaderHere)
            scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.EnsureForcePile(player, 14);
        if (player.equals(VirtualTableScenario.DS)) {
            scn.MoveCardsToLocation(start, scn.GetDSCard("bossk"));
            scn.SkipToPhase(Phase.MOVE);
            int force = scn.GetDSForcePileCount();
            scn.DSUseCardAction(start, "ransit");
            scn.DSChooseCard(end);
            scn.DSChooseCard(scn.GetDSCard("bossk"));
            scn.PassAllResponses();
            assertAtLocation(end, scn.GetDSCard("bossk"));
            return force - scn.GetDSForcePileCount();
        }
        scn.MoveCardsToLocation(start, scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(start, "ransit");
        scn.LSChooseCard(end);
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertAtLocation(end, scn.GetLSCard("luke"));
        return force - scn.GetLSForcePileCount();
    }


    @Test
    public void ProfundityDockingBayLightSideTransitFromHereIsFree() {
        assertEquals(0, GetTransitCost(VirtualTableScenario.LS, true, false));
    }

    @Test
    public void ProfundityDockingBayDarkSideTransitToOrFromHereRequiresFiveMoreForce() {
        int from = GetTransitCost(VirtualTableScenario.DS, true, false);
        int to = GetTransitCost(VirtualTableScenario.DS, false, false);
        assertEquals(5, from);
        assertEquals(2 + 5, to); //2 from Docking Bay 94
    }

    @Test
    public void ProfundityDockingBayGainsDarkSideIconWhileVaderPresent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("profundity"));
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("bossk"));
        assertEquals(0, scn.game().getModifiersQuerying().getIconCount(scn.gameState(), scn.GetLSCard("card"), Icon.DARK_FORCE));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("vader"));
        assertEquals(1, scn.game().getModifiersQuerying().getIconCount(scn.gameState(), scn.GetLSCard("card"), Icon.DARK_FORCE));
    }
}
