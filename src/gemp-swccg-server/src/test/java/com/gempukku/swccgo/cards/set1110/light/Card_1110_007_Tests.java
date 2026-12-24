package com.gempukku.swccgo.cards.set1110.light;

import com.gempukku.swccgo.cards.GameConditions;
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
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1110_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shocking", "1110_7");
                    put("senate", "12_75");
                    put("horox", "12_8");
                }},
                new HashMap<>() {{
                    put("empiresback", "1_272");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("stormtrooper", "1_194");
                    put("khurgee", "2_83");
                    put("scanning", "1_266");
                    put("treidum", "201_26");
                    put("combat", "9_121");
                    put("black2", "1_299");
                    put("ds612", "1_173");
                    put("advisor", "211_15");
                    put("chamber", "6_162");
                    put("motti", "1_164");
                    put("bib", "6_98");
                    put("tatooine", "1_289");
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
    public void ShockingInformationStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("shocking").getBlueprint();

        assertEquals("Shocking Information", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_10, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private static final String PLACE = "Place 2 cards from hand on Used Pile";

    /** Passes until Light Side may play Shocking Information; returns false if the window never comes. */
    private boolean Offered(VirtualTableScenario scn) {
        while (scn.GetCurrentDecision().getText().toLowerCase().contains("optional response")) {
            if (scn.GetDecidingPlayer().equals(scn.LS) && scn.LSCardPlayAvailable(scn.GetLSCard("shocking"), PLACE)) {
                return true;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    private VirtualTableScenario Ready(Phase phase, String... hand) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("shocking"));
        while (scn.GetDSHandCount() > 0) {
            scn.MoveCardsToBottomOfDSReserveDeck((PhysicalCardImpl) scn.GetDSHand().get(0));
        }
        for (String card : hand) {
            scn.MoveCardsToDSHand(scn.GetDSCard(card));
        }
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(phase);
        return scn;
    }

    /** Dark Side takes Vader into hand from Reserve Deck with The Empire's Back. */
    private VirtualTableScenario TakesVader(String... hand) {
        var scn = Ready(Phase.CONTROL, hand);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("vader"));
        scn.DSPlayCard(scn.GetDSCard("empiresback"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("vader"));
        return scn;
    }

    @Test
    public void ShockingInformationMakesOpponentPlaceTwoOtherCardsAfterTakingACharacterIntoHand() {
        var scn = TakesVader("empiresback", "tarkin", "stormtrooper", "motti");
        assertTrue(Offered(scn));
        scn.LSPlayCard(scn.GetLSCard("shocking"), PLACE);
        scn.PassAllResponses();
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        scn.DSChooseCard(scn.GetDSCard("tarkin"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("stormtrooper"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("vader"), scn.GetDSCard("motti"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("tarkin"), scn.GetDSCard("stormtrooper"), scn.GetLSCard("shocking"));
    }

    @Test
    public void ShockingInformationMakesOpponentPlaceTheOnlyOtherCardTheyHave() {
        var scn = TakesVader("empiresback", "tarkin");
        assertTrue(Offered(scn));
        scn.LSPlayCard(scn.GetLSCard("shocking"), PLACE);
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("vader"));
        assertEquals(1, scn.GetDSHandCount());
        assertInZone(Zone.USED_PILE, scn.GetDSCard("tarkin"));
    }

    @Test
    public void ShockingInformationMayNotBePlayedWithSenateMajority() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("senate"));
        scn.MoveCardsToLocation(scn.GetLSCard("senate"), scn.GetLSCard("horox"));
        scn.MoveCardsToLSHand(scn.GetLSCard("shocking"));
        scn.MoveCardsToDSHand(scn.GetDSCard("empiresback"), scn.GetDSCard("tarkin"));
        scn.EnsureDSForcePile(8);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(GameConditions.hasSenateMajority(scn.game(), scn.LS));
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("vader"));
        scn.DSPlayCard(scn.GetDSCard("empiresback"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("vader"));
        assertFalse(Offered(scn));
        assertInHand(scn.GetDSCard("vader"));
    }

    @Test
    public void ShockingInformationIgnoresACardThatIsNotACharacterTakenIntoHand() {
        var scn = Ready(Phase.ACTIVATE, "tarkin", "stormtrooper");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("khurgee"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("scanning"));
        scn.DSUseCardAction(scn.GetDSCard("khurgee"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("scanning"));
        assertFalse(Offered(scn));
        assertInHand(scn.GetDSCard("scanning"));
    }

    @Test
    public void ShockingInformationPlaysWhenOpponentDrawsACardUsingACharactersGameText() {
        var scn = Ready(Phase.DEPLOY, "treidum", "tarkin", "stormtrooper");
        var treidum = scn.GetDSCard("treidum");
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("scanning"));
        scn.DSDeployCard(treidum);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        while (!(scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardActionAvailable(treidum, "Reserve Deck"))) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSUseCardAction(treidum, "Reserve Deck");
        scn.DSChooseCard(scn.GetTopOfDSReserveDeck());
        assertTrue(Offered(scn));
        assertInHand(scn.GetDSCard("scanning"));
    }

    @Test
    public void ShockingInformationPlaysWhenOpponentDeploysACharacterFromReserveDeck() {
        var scn = Ready(Phase.ACTIVATE, "advisor", "tarkin", "stormtrooper");
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("bib"));
        scn.DSPlayCard(scn.GetDSCard("advisor"), "alien leader");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("bib"));
        assertTrue(Offered(scn));
        assertAtLocation(scn.GetDSCard("chamber"), scn.GetDSCard("bib"));
    }

    @Test
    public void ShockingInformationIgnoresACharacterDeployedWithAnEffectWithMatchingInGameText() {
        var scn = Ready(Phase.ACTIVATE, "black2", "tarkin", "stormtrooper");
        var combat = scn.GetDSCard("combat");
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToDSSideOfTable(combat);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("ds612"));
        scn.DSUseCardAction(combat);
        scn.DSChooseCard(scn.GetDSCard("black2"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("ds612"));
        assertFalse(Offered(scn));
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("black2"), scn.GetDSCard("ds612")));
    }
}
