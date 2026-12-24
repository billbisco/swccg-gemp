package com.gempukku.swccgo.cards.set227.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class Card_227_017_Tests {
    private static final StartingSetup DS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("imperial", "1_180"); // Imperial Pilot
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corvette", "1_140"); // Corellian Corvette
                    put("xwing", "1_146");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("bachenkall", "227_17");
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("devastator", "1_301"); // Devastator
                    put("dantooine", "1_282"); // Dantooine
                    put("tatooine", "1_289"); // Tatooine
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, DS_OUTSIDE_DECK, VirtualTableScenario.Open);
    }

    @Test
    public void WarrantOfficerBachenkallStatsAreCorrect() {
        /**
         * Title: Warrant Officer Bachenkall
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 4
         * Icons: Imperial, Pilot, Virtual Set 27
         * Set: Virtual Set 27
         * Lore: Warrant Officer Bachenkall is typical of the many graduates of the Imperial Training Academy on Raithal. The sector naval school trains pilots in capital starship helm tactics.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("bachenkall").getBlueprint();

        assertEquals("Warrant Officer Bachenkall", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Warrant Officer Bachenkall is typical of the many graduates of the Imperial Training Academy on Raithal. The sector naval school trains pilots in capital starship helm tactics.", card.getLore());
        assertEquals(ExpansionSet.SET_27, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.VIRTUAL_SET_27);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start(String ship, boolean asPilot) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        if (ship != null) {
            scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard(ship));
            if (asPilot) scn.BoardAsPilot(scn.GetDSCard(ship), scn.GetDSCard("bachenkall"));
            else scn.BoardAsPassenger(scn.GetDSCard(ship), scn.GetDSCard("bachenkall"));
        }
        return scn;
    }

    private int CostToDeploy(String ship, String system) {
        var scn = Start("destroyer", true);
        scn.MoveCardsToDSHand(scn.GetDSCard(ship));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        int pile = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(ship));
        scn.DSChooseCard(scn.GetDSCard(system));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard(system), scn.GetDSCard(ship));
        return pile - scn.GetDSForcePileCount();
    }

    @Test
    public void WarrantOfficerBachenkallMakesDevastatorDeployForTwoLessHere() {
        assertEquals(6, CostToDeploy("devastator", "dantooine"));
        assertEquals(8, CostToDeploy("devastator", "tatooine"));
    }

    @Test
    public void WarrantOfficerBachenkallAddsHyperspeedWhilePilotingStarDestroyer() {
        //test1: piloting; test2: aboard as a passenger
        var scn = Start("destroyer", true);
        assertEquals(4, scn.GetHyperspeed(scn.GetDSCard("destroyer"))); //test1
        scn = Start("destroyer", false);
        assertEquals(3, scn.GetHyperspeed(scn.GetDSCard("destroyer"))); //test2
    }

    @Test
    public void WarrantOfficerBachenkallAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start("destroyer", false);
        int power = scn.GetPower(scn.GetDSCard("destroyer"));
        scn = Start("destroyer", true);
        assertEquals(power + 2, scn.GetPower(scn.GetDSCard("destroyer")));
    }

    private static final String COST = "use 1 Force to draw a card for battle destiny";

    /** Battle at the system; returns the scenario when a player is asked to use 1 Force, or null if nobody is. */
    private VirtualTableScenario BattleUntilAsked(boolean asPilot, int force) {
        var scn = Start("destroyer", asPilot);
        var system = scn.GetDSCard("dantooine");
        scn.MoveCardsToLocation(system, scn.GetLSCard("corvette"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("corvette"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        if (force > 0) scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        for (int i = 0; i < 60 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) {
            assertFalse(scn.DSDecisionAvailable(COST));
            boolean asked = scn.DescribeDecision(VirtualTableScenario.LS).contains(COST);
            if (asked) return scn;
            Step(scn);
        }
        assertTrue(scn.GetLSTotalDestiny() > 0);
        return null;
    }

    @Test
    public void WarrantOfficerBachenkallMakesOpponentUseOneForceToDrawBattleDestiny() {
        //test1: paid, so the card is drawn; test2: declined, so it is not
        var scn = BattleUntilAsked(true, 3);
        int pile = scn.GetLSForcePileCount();
        scn.LSChooseYes();
        for (int i = 0; i < 30 && !scn.IsReachedDamageSegment(); i++) Step(scn);
        assertEquals(pile - 1, scn.GetLSForcePileCount());
        assertTrue(scn.GetLSTotalDestiny() > 0); //test1
        scn = BattleUntilAsked(true, 3);
        pile = scn.GetLSForcePileCount();
        scn.LSChooseNo();
        for (int i = 0; i < 30 && !scn.IsReachedDamageSegment(); i++) Step(scn);
        assertEquals(pile, scn.GetLSForcePileCount());
        assertEquals(0, scn.GetLSTotalDestiny()); //test2
    }

    @Test
    public void WarrantOfficerBachenkallLetsOpponentDrawBattleDestinyWithoutForceToUse() {
        assertNull(BattleUntilAsked(true, 0));
    }

    @Test
    public void WarrantOfficerBachenkallNeedsToPilotStarDestroyerToChargeOpponent() {
        assertNull(BattleUntilAsked(false, 3));
    }

    @Test
    public void WarrantOfficerBachenkallDeploysImperialPilotHereFromOutsideDeckOncePerGame() {
        //test1: only in your deploy phase; test2: aboard his starship here; test3: once per game
        var scn = Start("destroyer", true);
        var bachenkall = scn.GetDSCard("bachenkall");
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("devastator"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(bachenkall, "Imperial Pilot")); //test1
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(bachenkall, "Imperial Pilot");
        for (int i = 0; i < 10 && !scn.IsAboard(scn.GetDSCard("destroyer"), scn.GetDSCard("imperial")); i++) {
            assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("devastator")));
            if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("imperial"))) scn.DSChooseCard(scn.GetDSCard("imperial"));
            else if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("destroyer"))) scn.DSChooseCard(scn.GetDSCard("destroyer"));
            else Step(scn);
        }
        assertTrue(scn.IsAboard(scn.GetDSCard("destroyer"), scn.GetDSCard("imperial"))); //test2
        scn.PassAllResponses();
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(bachenkall, "Imperial Pilot")); //test3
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
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.MULTIPLE_CHOICE) scn.PlayerDecided(decider, "0");
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.CARD_SELECTION && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.ARBITRARY_CARDS && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").get(scn.GetADParamAsList(decider, "selectable").indexOf("true")));
        else scn.PlayerPass(decider);
    }
}
