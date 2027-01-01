package com.gempukku.swccgo.cards.set207.light;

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

/** Jakku: Docking Bay */
public class Card_207_016_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "207_16"); // Jakku: Docking Bay
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("bay", "1_291"); // Docking Bay 94
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void JakkuDockingBayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Jakku: Docking Bay", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EPISODE_VII);
            add(Icon.EXTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DOCKING_BAY);
        }});
    }

    @Test
    public void JakkuDockingBayYourDockingBayTransitFromHereRequiresOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Docking bay transit");
        scn.LSChooseCard(scn.GetDSCard("bay"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("bay"), scn.GetLSCard("luke"));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void JakkuDockingBayOpponentsDockingBayTransitFromHereRequiresTwoForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetLSCard("card"), "Docking bay transit");
        scn.DSChooseCard(scn.GetDSCard("bay"));
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("bay"), scn.GetDSCard("trooper"));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }
}
