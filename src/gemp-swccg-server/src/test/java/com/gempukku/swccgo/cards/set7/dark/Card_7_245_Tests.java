package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_7_245_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("hero", "7_245");
                    put("lobot", "7_187");
                    put("lando", "5_99");
                    put("vader", "1_168");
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
    public void ARealHeroStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("hero").getBlueprint();

        assertEquals("A Real Hero", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ARealHeroTakesLobotIntoHandAsUsedInterrupt() {
        var scn = GetScenario();
        var hero = scn.GetDSCard("hero");
        var lobot = scn.GetDSCard("lobot");
        scn.StartGame();
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToDSHand(hero);
        scn.MoveCardsToTopOfDSReserveDeck(lobot, scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(lobot, scn.GetDSCard("vader"));
        scn.LSPass();
        scn.DSPlayCard(hero, "Take Lobot");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(lobot);
        scn.PassAllResponses();
        assertInHand(lobot);
        assertInZone(Zone.TOP_OF_USED_PILE, hero);
    }

    /** Dark Side starts a battle with the given characters and holds A Real Hero. */
    private VirtualTableScenario StartBattle(boolean cloudCity, String imperial, String rebel) {
        var scn = GetScenario();
        var site = cloudCity ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard(imperial), scn.GetLSCard(rebel));
        scn.MoveCardsToLocation(site, scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        scn.MoveCardsToDSHand(scn.GetDSCard("hero"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void ARealHeroAddsTwoBattleDestinyIfYourLandoInBattleAtCloudCitySite() {
        var scn = StartBattle(true, "lando", "luke");
        var hero = scn.GetDSCard("hero");
        int draws = scn.GetDSBattleDestinyCount();
        scn.DSPlayCard(hero, "Add two battle destiny");
        scn.PassAllResponses();
        assertEquals(draws + 2, scn.GetDSBattleDestinyCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, hero);
    }

    @Test
    public void ARealHeroDoesNotAddBattleDestinyElsewhereOrWithoutLando() {
        var elsewhere = StartBattle(false, "lando", "luke");
        assertFalse(elsewhere.DSCardPlayAvailable(elsewhere.GetDSCard("hero"), "Add two battle destiny"));
        var withoutLando = StartBattle(true, "vader", "luke");
        assertFalse(withoutLando.DSCardPlayAvailable(withoutLando.GetDSCard("hero"), "Add two battle destiny"));
    }

    @Test
    public void ARealHeroCancelsOpponentsBattleDestinyIfHanAndYourLandoInBattle() {
        for (String rebel : new String[]{"han", "luke"}) {
            var scn = StartBattle(false, "lando", rebel);
            var hero = scn.GetDSCard("hero");
            scn.PrepareLSDestiny(5);
            scn.SkipToPowerSegment();
            scn.PassAllResponses();
            scn.LSChooseYes();
            assertEquals(rebel.equals("han"), Offered(scn, VirtualTableScenario.DS, hero));
            if (rebel.equals("han")) {
                scn.DSPlayCard(hero, "Cancel battle destiny");
                for (int i = 0; i < 60 && scn.IsActiveBattle() && scn.GetCurrentDecision().getText().contains("Optional responses"); ++i) {
                    assertEquals(0, scn.GetLSTotalDestiny());
                    scn.PlayerPass(scn.GetDecidingPlayer());
                }
                assertInZone(Zone.TOP_OF_LOST_PILE, hero);
            }
        }
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
