package com.gempukku.swccgo.cards.set13.dark;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_13_061_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                    put("sanctuary", "4_17");
                    put("gran", "6_17");
                    put("falcon", "1_146");
                }},
                new HashMap<>() {{
                    put("coward", "13_61");
                    put("vader", "1_168");
                    put("dungeon", "6_164");
                    put("field", "4_155");
                    put("kessel", "1_288");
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
    public void ComeHereYouBigCowardStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("coward").getBlueprint();

        assertEquals("Come Here You Big Coward", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private boolean forceDrainGoesThrough(VirtualTableScenario scn, PhysicalCardImpl drained, boolean opponentOccupiesTwoBattlegrounds) {
        var coward = scn.GetDSCard("coward");
        var vader = scn.GetDSCard("vader");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");

        scn.MoveCardsToDSSideOfTable(coward);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToLocation(drained, luke);
        if (opponentOccupiesTwoBattlegrounds) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper2);
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(drained);
        scn.PassAllResponses();
        return scn.AwaitingDSForceLossPayment();
    }

    @Test
    public void ComeHereYouBigCowardCancelsOpponentsForceDrainAtNonbattleground() {
        var scn = GetScenario();
        var dungeon = scn.GetDSCard("dungeon");

        scn.StartGame();
        scn.MoveLocationToTable(dungeon);
        assertFalse(forceDrainGoesThrough(scn, dungeon, false));
    }

    @Test
    public void ComeHereYouBigCowardAllowsForceDrainAtBattleground() {
        var scn = GetScenario();
        scn.StartGame();
        assertTrue(forceDrainGoesThrough(scn, scn.GetLSStartingLocation(), false));
    }

    @Test
    public void ComeHereYouBigCowardDoesNothingWhileOpponentOccupiesTwoBattlegrounds() {
        var scn = GetScenario();
        var dungeon = scn.GetDSCard("dungeon");

        scn.StartGame();
        scn.MoveLocationToTable(dungeon);
        assertTrue(forceDrainGoesThrough(scn, dungeon, true));
    }

    private boolean opponentRetrieves(VirtualTableScenario scn, boolean withShield) {
        var coward = scn.GetDSCard("coward");
        var vader = scn.GetDSCard("vader");
        var gran = scn.GetLSCard("gran");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        if (withShield) {
            scn.MoveCardsToDSSideOfTable(coward);
        }
        scn.MoveCardsToLocation(site, gran, vader);
        scn.MoveCardsToTopOfLSLostPile(luke);
        scn.DSActivateForceCheat(1);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.LSUseCardAction(gran);
        scn.PassAllResponses();
        return scn.LSDecisionAvailable("Choose where to retrieve");
    }

    @Test
    public void ComeHereYouBigCowardCancelsOpponentsForceRetrieval() {
        var scn = GetScenario();
        assertFalse(opponentRetrieves(scn, true));
        assertTrue(opponentRetrieves(GetScenario(), false));
    }

    @Test
    public void ComeHereYouBigCowardCancelsAsteroidSanctuaryOnTableAndAsItIsPlayed() {
        var scn = GetScenario();
        var coward = scn.GetDSCard("coward");
        var vader = scn.GetDSCard("vader");
        var field = scn.GetDSCard("field");
        var kessel = scn.GetDSCard("kessel");
        var sanctuary = scn.GetLSCard("sanctuary");
        var falcon = scn.GetLSCard("falcon");

        //test1: as it is played
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(field);
        scn.MoveCardsToDSSideOfTable(coward);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToLocation(field, falcon);
        scn.MoveCardsToLSHand(sanctuary);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(sanctuary);
        scn.LSChooseCard(field);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, sanctuary); //test1
    }
}
