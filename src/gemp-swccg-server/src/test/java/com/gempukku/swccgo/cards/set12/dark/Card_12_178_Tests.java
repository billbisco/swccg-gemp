package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardSubtype;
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
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Tatooine: Watto's Junkyard */
public class Card_12_178_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "12_178"); // Tatooine: Watto's Junkyard
                    put("watto", "11_66"); // Watto
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WattosJunkyardStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Tatooine: Watto's Junkyard", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
            add(Icon.CORUSCANT);
        }});
        assertEquals(List.of(2, 1), List.of(card.getIconCount(Icon.DARK_FORCE), card.getIconCount(Icon.LIGHT_FORCE)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void WattosJunkyardDeploysWattoHereFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("watto"));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Watto");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("watto"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("card"), scn.GetDSCard("watto"));
        assertEquals(force, scn.GetDSForcePileCount());
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("watto"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    private int GetLightBattleDestiny(String junkyardVisitor) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("luke"), scn.GetDSCard(junkyardVisitor));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSCard("card"));
        scn.PrepareLSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
        return scn.GetLSTotalDestiny();
    }

    @Test
    public void WattosJunkyardStopsLightSideBattleDestinyWhileWattoHere() {
        assertEquals(0, GetLightBattleDestiny("watto"));
        assertEquals(3, GetLightBattleDestiny("vader"));
    }

    @Test
    public void WattosJunkyardDeploysWattoForTwoLessHereOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("watto"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DrainDSForcePileTo(1);
        scn.DSDeployCard(scn.GetDSCard("watto"));
        assertEquals(1, scn.DSGetCardChoiceCount());
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSForcePileCount());
    }
}
