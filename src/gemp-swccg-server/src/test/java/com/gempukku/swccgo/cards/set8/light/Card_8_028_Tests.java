package com.gempukku.swccgo.cards.set8.light;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Sergeant Bruckman */
public class Card_8_028_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "8_28"); // Sergeant Bruckman
                    put("greeve", "8_18"); // Lieutenant Greeve
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SergeantBruckmanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Sergeant Bruckman", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.WARRIOR);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
    }

    private VirtualTableScenario GetBattle(boolean interior, boolean withLeia, String topCard) {
        var scn = GetScenario();
        scn.StartGame();
        var site = interior ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"), scn.GetDSCard("trooper"));
        if (withLeia) scn.MoveCardsToLocation(site, scn.GetLSCard("leia"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard(topCard));
        scn.DSInitiateBattle(site);
        return scn;
    }

    @Test
    public void SergeantBruckmanMayDeployRevealedScoutForFree() {
        var scn = GetBattle(false, false, "greeve");
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        scn.LSDismissRevealedCards();
        scn.DSDismissRevealedCards();
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("greeve"));
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("greeve")));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void SergeantBruckmanMayLeaveRevealedScoutOnTopOfReserveDeck() {
        var scn = GetBattle(false, false, "greeve");
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        scn.LSDismissRevealedCards();
        scn.DSDismissRevealedCards();
        scn.LSChooseNo();
        assertEquals(scn.GetLSCard("greeve"), scn.GetTopOfLSReserveDeck());
    }

    @Test
    public void SergeantBruckmanReplacesRevealedCardThatIsNotScout() {
        var scn = GetBattle(false, false, "leia");
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        scn.LSDismissRevealedCards();
        scn.DSDismissRevealedCards();
        assertEquals(scn.GetLSCard("leia"), scn.GetTopOfLSReserveDeck());
    }

    @Test
    public void SergeantBruckmanMayNotRevealWhenAbilityHereIsNotAllFromScouts() {
        assertFalse(GetBattle(false, true, "greeve").LSAnyActionsAvailable());
    }

    @Test
    public void SergeantBruckmanMayNotRevealAtInteriorSite() {
        assertFalse(GetBattle(true, false, "greeve").LSAnyActionsAvailable());
    }

    @Test
    public void SergeantBruckmanMayNotRevealWhenYouInitiateBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("trooper"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("greeve"));
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        assertFalse(scn.LSAnyActionsAvailable());
    }
}
