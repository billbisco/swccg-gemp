package com.gempukku.swccgo.cards.set2230.light;

import com.gempukku.swccgo.cards.LegacyVersionAsserts;
import com.gempukku.swccgo.common.CardSubtype;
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

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original Rebel Leadership (V) (Dec 2009 sheet), a version of 1230_109. */
public class Card_2230_109_Tests {

    @Test
    public void RebelLeadershipStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("leadership").getBlueprint();

        assertEquals("Rebel Leadership", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.LEGACY_BLOCK_3);
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void RebelLeadershipTakesAnAdmiralOrNonJediGeneralIntoHand() {
        var scn = GetScenario();
        var leadership = scn.GetLSCard("leadership");
        var dodonna = scn.GetLSCard("dodonna");

        scn.StartGame();
        scn.MoveCardsToLSHand(leadership);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(dodonna);

        assertTrue(scn.LSCardPlayAvailable(leadership, "Take card into hand from Reserve Deck"));
        scn.LSPlayCard(leadership, "Take card into hand from Reserve Deck");
        for (int i = 0; i < 20; i++) {
            if ((leadership.getZone() == Zone.USED_PILE || leadership.getZone() == Zone.TOP_OF_USED_PILE)
                    && dodonna.getZone() == Zone.HAND) {
                break;
            }
            if (scn.LSHasCardChoiceAvailable(dodonna)) {
                scn.LSChooseCard(dodonna);
                continue;
            }
            scn.PassAllResponses();
        }
        assertEquals(Zone.HAND, dodonna.getZone());
        assertInZone(Zone.USED_PILE, leadership);
    }

    protected VirtualTableScenario GetScenario() {
        return GetScenario(StartingSetup.DefaultLSGroundLocation);
    }

    private VirtualTableScenario GetScenario(StartingSetup lightLocation) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leadership", "2230_109");
                    put("leadership2", "2230_109");
                    put("ackbar", "9_6");
                    put("dodonna", "1_10");
                    put("solomahal", "1263_22");
                    put("obiwan", "1_21");
                    put("falcon", "1_143");
                    put("warRoom", "1_139");
                    put("yavin", "1_135");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tarkin", "1_171");
                    put("executor", "4_167");
                }},
                20, 20,
                lightLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private static final String ADD = "Add one battle destiny";
    private static final String LIMIT = "Limit opponent to one battle destiny";

    private VirtualTableScenario startSiteBattleWith(String leader) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard(leader), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"));
        scn.MoveCardsToLSHand(scn.GetLSCard("leadership"));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    @Test
    public void RebelLeadershipMayBeUsedWithYourAdmiralInBattleAtASite() {
        var scn = startSiteBattleWith("ackbar");
        var leadership = scn.GetLSCard("leadership");

        assertTrue(scn.LSCardPlayAvailable(leadership, ADD));
        assertTrue(scn.LSCardPlayAvailable(leadership, LIMIT));
        int destinies = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(leadership, ADD);
        scn.PassAllResponses();
        assertEquals(destinies + 1, scn.GetLSBattleDestinyCount());
        assertInZone(Zone.USED_PILE, leadership);
    }

    @Test
    public void RebelLeadershipLimitsOpponentToOneBattleDestinyWithYourGeneralInBattleAtASite() {
        var scn = startSiteBattleWith("dodonna");
        var leadership = scn.GetLSCard("leadership");

        assertTrue(scn.LSCardPlayAvailable(leadership, ADD));
        assertTrue(scn.GetDSBattleDestinyLimit() > 1);
        scn.LSPlayCard(leadership, LIMIT);
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSBattleDestinyLimit());
        assertTrue(scn.game().getModifiersQuerying().mayNotCancelBattleDestinyDraws(scn.gameState(), scn.DS, scn.LS, false));
        assertFalse(scn.game().getModifiersQuerying().mayNotCancelBattleDestinyDraws(scn.gameState(), scn.LS, scn.DS, false));
    }

    @Test
    public void RebelLeadershipMayBeUsedWithYourGeneralInBattleAtASystem() {
        var scn = GetScenario(StartingSetup.DefaultLSSpaceSystem);
        var system = scn.GetLSStartingLocation();
        var leadership = scn.GetLSCard("leadership");

        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetLSCard("falcon"), scn.GetDSCard("executor"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("dodonna"));
        scn.MoveCardsToLSHand(leadership);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);

        assertTrue(scn.LSCardPlayAvailable(leadership, ADD));
        assertTrue(scn.LSCardPlayAvailable(leadership, LIMIT));
    }

    @Test
    public void RebelLeadershipMayNotBeUsedInBattleWithAnEpisodeIGeneral() {
        var scn = startSiteBattleWith("solomahal");

        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("leadership"), ADD));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("leadership"), LIMIT));
    }

    @Test
    public void RebelLeadershipMayNotBeUsedInBattleWithoutAnAdmiralOrGeneral() {
        var scn = startSiteBattleWith("trooper");

        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("leadership"), ADD));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("leadership"), LIMIT));
    }

    @Test
    public void RebelLeadershipTakesOnlyAnAdmiralOrNonJediGeneral() {
        var scn = GetScenario();
        var leadership = scn.GetLSCard("leadership");

        scn.StartGame();
        scn.MoveCardsToLSHand(leadership);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("ackbar"), scn.GetLSCard("dodonna"), scn.GetLSCard("solomahal"), scn.GetLSCard("obiwan"), scn.GetLSCard("trooper"));
        scn.LSPlayCard(leadership, "Take card into hand from Reserve Deck");
        scn.PassAllResponses();

        scn.LSExpectDecision("Choose card to take into hand");
        assertEquals(3, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("ackbar"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("ackbar"));
    }

    @Test
    public void RebelLeadershipDeploysAWarRoomOnlyOncePerGame() {
        var scn = GetScenario();
        var leadership = scn.GetLSCard("leadership");
        var leadership2 = scn.GetLSCard("leadership2");
        var warRoom = scn.GetLSCard("warRoom");

        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLSHand(leadership, leadership2);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(leadership2, "Deploy a war room"));
        scn.MoveCardsToTopOfLSReserveDeck(warRoom);
        scn.LSPlayCard(leadership, "Deploy a war room");
        scn.PassAllResponses();
        scn.LSChooseCard(warRoom);
        scn.PassAllResponses();

        assertInZone(Zone.LOCATIONS, warRoom);

        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(leadership2, "Deploy a war room"));
        assertTrue(scn.LSCardPlayAvailable(leadership2, "Take card into hand from Reserve Deck"));
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leadership", "2230_109");
                    put("current", "1230_109");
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
    public void RebelLeadershipIsTheSameCardWithTheOldText() {
        var scn = GetVersionScenario();
        LegacyVersionAsserts.assertVersionOf(scn.GetLSCard("current").getBlueprint(), scn.GetLSCard("leadership").getBlueprint(),
                "▲ an admiral or a non-Jedi general. OR Once per game, ▼ a war room. OR If your admiral or non-[Episode I] general is in battle, may add one battle destiny or prevent opponent from drawing more than one battle destiny (that destiny may not be canceled).",
                "1230_109", "", LocalDate.of(2009, 12, 7), LocalDate.of(2013, 4, 13));
    }
}
