package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_9_054_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_54");
                    put("ackbar", "9_6");
                    put("madine", "8_14");
                    put("rebel", "1_28");
                    put("obi", "1_21");
                    put("homeone", "9_74");
                    put("kessel", "1_126");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("isd", "1_302");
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
    public void RebelLeadershipStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Rebel Leadership", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    @Test
    public void RebelLeadershipMakesOnlyAdmiralsAndGeneralsForfeitPlusOneForRemainderOfTurn() {
        var scn = GetScenario();
        var lsite = scn.GetLSStartingLocation();
        var ackbar = scn.GetLSCard("ackbar");
        var madine = scn.GetLSCard("madine");
        var rebel = scn.GetLSCard("rebel");
        var card = scn.GetLSCard("card");

        scn.StartGame();
        scn.MoveCardsToLocation(lsite, ackbar, madine, rebel);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(card, "forfeit +1");
        scn.PassAllResponses();
        assertEquals(8, scn.GetForfeit(ackbar));
        assertEquals(7, scn.GetForfeit(madine));
        assertEquals(2, scn.GetForfeit(rebel));
        scn.SkipToDSTurn();
        assertEquals(7, scn.GetForfeit(ackbar));
        assertEquals(6, scn.GetForfeit(madine));
    }

    private void battleAtSite(VirtualTableScenario scn, PhysicalCardImpl leader) {
        var lsite = scn.GetLSStartingLocation();
        var rebel = scn.GetLSCard("rebel");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");
        var card = scn.GetLSCard("card");
        scn.StartGame();
        scn.MoveCardsToLocation(lsite, leader, rebel, vader, tarkin);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsite);
    }

    @Test
    public void RebelLeadershipAddsOneBattleDestinyWithGeneralInBattleAtASite() {
        var scn = GetScenario();
        var madine = scn.GetLSCard("madine");
        var card = scn.GetLSCard("card");

        battleAtSite(scn, madine);
        scn.LSPlayCard(card, "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void RebelLeadershipLimitsOpponentToOneBattleDestinyWithGeneralInBattleAtASite() {
        var scn = GetScenario();
        var madine = scn.GetLSCard("madine");
        var card = scn.GetLSCard("card");

        battleAtSite(scn, madine);
        scn.LSPlayCard(card, "Limit opponent");
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSBattleDestinyLimit());
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void RebelLeadershipAdmiralAtASiteDoesNotAllowTheBattleOptions() {
        var scn = GetScenario();
        var ackbar = scn.GetLSCard("ackbar");
        var card = scn.GetLSCard("card");

        battleAtSite(scn, ackbar);
        assertTrue(scn.LSCardPlayAvailable(card, "forfeit +1"));
        assertFalse(scn.LSCardPlayAvailable(card, "battle destiny"));
    }

    @Test
    public void RebelLeadershipObiWanDoesNotAllowTheBattleOptions() {
        var scn = GetScenario();
        var obi = scn.GetLSCard("obi");
        var card = scn.GetLSCard("card");

        battleAtSite(scn, obi);
        assertTrue(scn.LSCardPlayAvailable(card, "forfeit +1"));
        assertFalse(scn.LSCardPlayAvailable(card, "battle destiny"));
    }

    @Test
    public void RebelLeadershipAddsOneBattleDestinyWithAdmiralInBattleAtASystem() {
        var scn = GetScenario();
        var kessel = scn.GetLSCard("kessel");
        var homeone = scn.GetLSCard("homeone");
        var isd = scn.GetDSCard("isd");
        var ackbar = scn.GetLSCard("ackbar");
        var card = scn.GetLSCard("card");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, homeone, isd);
        scn.BoardAsPilot(homeone, ackbar);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(kessel);
        assertTrue(scn.LSCardPlayAvailable(card, "Limit opponent"));
        scn.LSPlayCard(card, "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void RebelLeadershipGeneralAtASystemDoesNotAllowTheBattleOptions() {
        var scn = GetScenario();
        var kessel = scn.GetLSCard("kessel");
        var homeone = scn.GetLSCard("homeone");
        var isd = scn.GetDSCard("isd");
        var madine = scn.GetLSCard("madine");
        var card = scn.GetLSCard("card");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, homeone, isd);
        scn.BoardAsPassenger(homeone, madine);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(kessel);
        assertTrue(scn.LSCardPlayAvailable(card, "forfeit +1"));
        assertFalse(scn.LSCardPlayAvailable(card, "battle destiny"));
    }
}
