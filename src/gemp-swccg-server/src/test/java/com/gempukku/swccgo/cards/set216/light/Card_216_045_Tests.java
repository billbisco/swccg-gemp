package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_216_045_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("guide", "216_45");
                    put("wookiee", "7_50"); // Wookiee (not unique)
                    put("chewie", "10_3"); // Chewbacca, Protector (unique)
                    put("trooper", "1_28"); // Rebel Trooper
                    put("depths", "215_13"); // Kashyyyk: Forest Depths
                    put("kachirho", "215_14"); // Kashyyyk: Kachirho
                    put("kashyyyk", "2_64"); // Kashyyyk
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void WookieeGuideStatsAreCorrect() {
        /**
         * Title: Wookiee Guide
         * Side: Light
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Interrupt, Endor, Episode I, Virtual Set 16
         * Set: Virtual Set 16
         * Lore: Chewie felt right at home in the forests of Endor, which closely resemble the environment on his homeworld of Kashyyyk.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("guide").getBlueprint();

        assertEquals("Wookiee Guide", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Chewie felt right at home in the forests of Endor, which closely resemble the environment on his homeworld of Kashyyyk.", card.getLore());
        assertEquals(ExpansionSet.SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.ENDOR);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    /** Dark Side battles at the first site; your Wookiee cards are at the second. */
    private VirtualTableScenario BattleNextTo(String battleSite, String from, String mover) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("kachirho"));
        scn.MoveLocationToTable(scn.GetLSCard("depths"));
        scn.MoveCardsToLSHand(scn.GetLSCard("guide"));
        var site = scn.GetLSCard(battleSite);
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSCard(from), scn.GetLSCard(mover));
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        for (int i = 0; i < 6 && !scn.LSDecisionAvailable("Battle just initiated"); i++) Step(scn);
        return scn;
    }

    @Test
    public void WookieeGuideMovesNonUniqueWookieeToBattleAtKashyyykSiteAsReact() {
        var scn = BattleNextTo("kachirho", "depths", "wookiee");
        scn.LSPlayCard(scn.GetLSCard("guide"));
        scn.LSChooseCard(scn.GetLSCard("wookiee"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("kachirho"), scn.GetLSCard("wookiee"));
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("wookiee")));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("guide"));
    }

    @Test
    public void WookieeGuideDoesNotMoveUniqueWookiee() {
        var scn = BattleNextTo("kachirho", "depths", "chewie");
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("guide"), "react"));
    }

    @Test
    public void WookieeGuideDoesNotReactToBattleYouInitiate() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("kachirho"));
        scn.MoveLocationToTable(scn.GetLSCard("depths"));
        scn.MoveCardsToLSHand(scn.GetLSCard("guide"));
        scn.MoveCardsToLocation(scn.GetLSCard("kachirho"), scn.GetDSCard("vader"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSCard("depths"), scn.GetLSCard("wookiee"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSCard("kachirho"));
        for (int i = 0; i < 10 && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("guide"), "react"));
            Step(scn);
        }
    }

    @Test
    public void WookieeGuideDeploysWookieeFromReserveDeckToKashyyykSite() {
        //test1: any Wookiee, nothing else; test2: only to a Kashyyyk site; test3: for its usual cost
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("kachirho"));
        scn.MoveCardsToLSHand(scn.GetLSCard("guide"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(9);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("wookiee"), scn.GetLSCard("chewie"), scn.GetLSCard("trooper"));
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("guide"), "Deploy a Wookiee");
        scn.PassAllResponses();
        assertTrue(LSMayChoose(scn, "chewie")); //test1
        assertTrue(LSMayChoose(scn, "wookiee"));
        assertTrue(LSOnlySees(scn, "trooper"));
        scn.LSChooseCard(scn.GetLSCard("wookiee"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("kachirho"), scn.GetLSCard("wookiee")); //test2
        assertEquals(force - 4, scn.GetLSForcePileCount()); //test3
    }

    @Test
    public void WookieeGuideActivatesOneForceForEachKashyyykLocationYouOccupy() {
        //test1: two sites and the system; test2: a site you do not occupy does not count
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("kachirho"));
        scn.MoveLocationToTable(scn.GetLSCard("depths"));
        scn.MoveLocationToTable(scn.GetLSCard("kashyyyk"));
        scn.MoveCardsToLSHand(scn.GetLSCard("guide"));
        scn.MoveCardsToLocation(scn.GetLSCard("kachirho"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSCard("kashyyyk"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(scn.GetLSCard("depths"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("guide"), "Activate 2 Force");
        scn.PassAllResponses();
        assertEquals(force + 2, scn.GetLSForcePileCount());
    }

    @Test
    public void WookieeGuideDoesNotActivateForceWithoutKashyyykLocationOccupied() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("kachirho"));
        scn.MoveCardsToLSHand(scn.GetLSCard("guide"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("guide"), "Activate"));
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (prompt.startsWith("Choose card to p")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
