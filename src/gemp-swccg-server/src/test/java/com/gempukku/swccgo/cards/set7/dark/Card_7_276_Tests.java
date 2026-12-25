package com.gempukku.swccgo.cards.set7.dark;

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

/** Coruscant: Docking Bay */
public class Card_7_276_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("bay", "1_129"); // Docking Bay 94
                }},
                new HashMap<>() {{
                    put("card", "7_276"); // Coruscant: Docking Bay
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
    public void CoruscantDockingBayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Coruscant: Docking Bay", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.SPECIAL_EDITION);
        }});
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DOCKING_BAY);
        }});
    }

    private int GetTransitCost(String player, String character, boolean from, boolean imperialPresent) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        boolean dark = player.equals(VirtualTableScenario.DS);
        var mover = dark ? scn.GetDSCard(character) : scn.GetLSCard(character);
        var start = from ? scn.GetDSCard("card") : scn.GetLSCard("bay");
        var end = from ? scn.GetLSCard("bay") : scn.GetDSCard("card");
        scn.MoveCardsToLocation(start, mover);
        if (imperialPresent)
            scn.MoveCardsToLocation(start, scn.GetDSCard("vader"));
        scn.EnsureForcePile(player, 12);
        if (dark) {
            scn.SkipToPhase(Phase.MOVE);
            int force = scn.GetDSForcePileCount();
            scn.DSUseCardAction(start, "ransit");
            scn.DSChooseCard(end);
            scn.DSChooseCard(mover);
            scn.PassAllResponses();
            assertAtLocation(end, mover);
            return force - scn.GetDSForcePileCount();
        }
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(start, "ransit");
        scn.LSChooseCard(end);
        scn.LSChooseCard(mover);
        scn.PassAllResponses();
        assertAtLocation(end, mover);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void CoruscantDockingBayDarkSideTransitFromHereRequiresOneForceOrIsFreeWithImperialPresent() {
        assertEquals(1, GetTransitCost(VirtualTableScenario.DS, "bossk", true, false));
        assertEquals(0, GetTransitCost(VirtualTableScenario.DS, "bossk", true, true));
    }

    @Test
    public void CoruscantDockingBayLightSideTransitFromHereRequiresThreeForceAndToHereRequiresEightMore() {
        assertEquals(3, GetTransitCost(VirtualTableScenario.LS, "luke", true, false));
        assertEquals(1 + 8, GetTransitCost(VirtualTableScenario.LS, "luke", false, false));
    }
}
