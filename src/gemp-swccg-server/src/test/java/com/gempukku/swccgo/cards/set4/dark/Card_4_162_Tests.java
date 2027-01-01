package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardSubtype;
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
import static org.junit.Assert.assertTrue;

public class Card_4_162_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("corridor", "4_162");
                    put("chamber", "4_163");
                    put("executor", "4_167");
                    put("kessel", "1_288");
                    put("trooper", "1_194");
                    put("tarkin", "1_179");
                    put("station", "4_160");
                }},
                20, 20,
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
    public void MainCorridorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("corridor").getBlueprint();

        assertEquals("Executor: Main Corridor", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals("During your move phase, you may move free between here and Executor or any Executor site.", card.getLocationDarkSideGameText());
        assertEquals("If you control, opponent's Main Corridor game text is canceled.", card.getLocationLightSideGameText());
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(0, card.getIconCount(Icon.LIGHT_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.STARSHIP_SITE);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void MainCorridorMovesYourCardsFreeToExecutorOrAnyExecutorSite() {
        var scn = GetScenario();
        var corridor = scn.GetDSCard("corridor");
        var chamber = scn.GetDSCard("chamber");
        var station = scn.GetDSCard("station");
        var executor = scn.GetDSCard("executor");
        var kessel = scn.GetDSCard("kessel");
        var trooper = scn.GetDSCard("trooper");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(chamber);
        scn.MoveLocationToTable(station);
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(kessel, executor);
        scn.MoveCardsToLocation(corridor, trooper, tarkin);
        scn.SkipToDSTurn(Phase.MOVE);
        int force = scn.GetDSForcePileCount();

        //test1: to an Executor site that is not adjacent
        scn.DSUseCardAction(corridor, "Move from here to other");
        scn.DSChooseCard(corridor);
        scn.DSChooseCard(chamber);
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertAtLocation(chamber, trooper); //test1

        //test2: to the starship
        scn.LSPass();
        scn.DSUseCardAction(corridor, "Move from here to Executor");
        scn.DSChooseCard(corridor);
        scn.DSChooseCard(executor);
        scn.DSChooseCard(tarkin);
        scn.DSChoose("Passenger");
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(executor, tarkin)); //test2
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void MainCorridorGameTextIsCanceledWhileOpponentControlsIt() {
        var scn = GetScenario();
        var corridor = scn.GetDSCard("corridor");
        var chamber = scn.GetDSCard("chamber");
        var trooper = scn.GetDSCard("trooper");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(chamber, trooper);
        scn.SkipToDSTurn(Phase.MOVE);
        assertTrue(scn.DSCardActionAvailable(corridor));
        scn.DSPass();
        scn.MoveCardsToLocation(corridor, luke);
        scn.LSPass();
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(corridor));
    }
}
