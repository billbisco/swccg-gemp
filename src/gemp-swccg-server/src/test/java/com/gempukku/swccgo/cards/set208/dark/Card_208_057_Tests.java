package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class Card_208_057_Tests {
    /** Sets up the Objective; Light Side reveals the named card as the Resistance Agent, or nobody if it is null. */
    private static StartingSetup Objective(String agent) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>() {{
                    put("objective", "208_57"); // I Want That Map
                    put("village", "204_53"); // Jakku: Tuanul Village, 2 Dark Side and 1 Light Side icons
                    put("market", "221_23"); // Jakku: Niima Marketplace, 2 Dark Side and 1 Light Side icons
                    put("finish", "208_40"); // I Will Finish What You Started
                }};
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                for (int i = 0; i < 12 && !scn.LSDecisionAvailable("Choose Resistance Agent"); ++i) {
                    if (scn.DSDecisionAvailable("On which side"))
                        scn.DSChoose("Left");
                    else if (scn.DSAnyDecisionsAvailable())
                        scn.DSPass();
                    else
                        scn.LSPass();
                }
                if (agent == null)
                    scn.LSPass();
                else
                    scn.LSChooseCard(scn.GetLSCard(agent));
                scn.PassAllResponses();
            }
        };
    }

    private VirtualTableScenario GetScenario(StartingSetup objective) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("finn", "204_6"); // Finn
                    put("rey", "204_9"); // Rey
                    put("knight", "10_10"); // Luke Skywalker, Rebel Scout, immune to attrition < 5
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("villager", "204_13"); // Tuanul Villager, not unique
                    put("bb8", "204_1"); // BB-8
                    put("preparation", "2_43"); // Advance Preparation
                    put("clear", "2_59"); // You're All Clear Kid!
                }},
                new HashMap<>() {{
                    put("maul", "11_54"); // Darth Maul
                    put("kylo", "204_43"); // Kylo Ren
                    put("hux", "204_41"); // General Hux
                    put("trooper1", "204_40"); // First Order Stormtrooper
                    put("trooper2", "204_40"); // First Order Stormtrooper
                    put("vader", "15_165"); // Lord Vader, Lord Of The Sith
                    put("fett", "15_157"); // Boba Fett
                    put("stun", "1_268"); // Set For Stun
                    put("sense", "1_267"); // Sense
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, objective,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    /** First Order stormtroopers alone at both Jakku sites, and the Objective flipped by the start of the given phase. */
    private void Flip(VirtualTableScenario scn) {
        Flip(scn, Phase.CONTROL);
    }

    private void Flip(VirtualTableScenario scn, Phase phase) {
        scn.MoveCardsToLocation(scn.GetDSCard("village"), scn.GetDSCard("trooper1"));
        scn.MoveCardsToLocation(scn.GetDSCard("market"), scn.GetDSCard("trooper2"));
        scn.SkipToPhase(phase);
        assertTrue(scn.GetDSCard("objective").isFlipped());
    }

    @Test
    public void IWantThatMapStatsAndKeywordsAreCorrect() {
        var scn = GetScenario(Objective(null));
        var card = scn.GetDSCard("objective").getBlueprint();

        assertEquals("I Want That Map", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** May the pending Light Side choice from a card pile be made with this card? */
    private boolean LSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.LSGetADParamAsList("blueprintId");
        var selectable = scn.LSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    @Test
    public void IWantThatMapDeploysVillageLocationAndEffectAndLetsOpponentRevealAgent() {
        //test1: the starting cards are on table
        //test2: opponent may reveal a unique character with ability, but not Luke, a Jedi, a character who is not unique or a droid
        var shown = new ArrayList<Boolean>();
        var full = Objective("finn");
        var scn = GetScenario(new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return full.Cards();
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                for (int i = 0; i < 12 && !scn.LSDecisionAvailable("Choose Resistance Agent"); ++i) {
                    if (scn.DSDecisionAvailable("On which side"))
                        scn.DSChoose("Left");
                    else
                        scn.PassResponses();
                }
                for (String name : new String[] {"finn", "rey", "knight", "obiwan", "villager", "bb8"})
                    shown.add(LSMayChoose(scn, scn.GetLSCard(name)));
                scn.LSChooseCard(scn.GetLSCard("finn"));
                scn.PassAllResponses();
            }
        });
        scn.StartGame();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("objective"), scn.GetDSCard("finish")); //test1
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("village"), scn.GetDSCard("market")); //test1
        assertEquals(Arrays.asList(true, true, false, false, false, false), shown); //test2
        assertTrue(scn.game().getModifiersQuerying().hasKeyword(scn.gameState(), scn.GetLSCard("finn"), Keyword.RESISTANCE_AGENT));
        assertFalse(scn.game().getModifiersQuerying().hasKeyword(scn.gameState(), scn.GetLSCard("knight"), Keyword.RESISTANCE_AGENT));
        assertInZone(Zone.RESERVE_DECK, scn.GetLSCard("finn"));
    }

    @Test
    public void IWantThatMapMakesLukeAgentWithoutImmunityToAttritionWhenNobodyIsRevealed() {
        var scn = GetScenario(Objective(null));
        var knight = scn.GetLSCard("knight");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), knight);
        assertTrue(scn.game().getModifiersQuerying().hasKeyword(scn.gameState(), knight, Keyword.RESISTANCE_AGENT));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), knight), scn.epsilon);
    }

    @Test
    public void IWantThatMapLeavesLukesImmunityToAttritionAloneWhenAgentIsRevealed() {
        var scn = GetScenario(Objective("finn"));
        var knight = scn.GetLSCard("knight");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), knight);
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), knight), scn.epsilon);
    }

    @Test
    public void IWantThatMapMakesDarkJediLostExceptEpisodeSeven() {
        var scn = GetScenario(Objective("finn"));
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("maul"), scn.GetDSCard("kylo"), scn.GetDSCard("fett"));
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("maul"));
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("kylo"), scn.GetDSCard("fett"));

        Flip(scn, Phase.DEPLOY);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("maul"));
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.GetDSCard("objective").isFlipped());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("maul"));
    }

    @Test
    public void IWantThatMapMakesResistanceAgentsImmuneToSetForStunOnly() {
        var scn = GetScenario(Objective("finn"));
        var stun = scn.GetDSCard("stun");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(stun);
        scn.MoveCardsToLocation(site, scn.GetLSCard("finn"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        assertFalse(scn.DSCardPlayAvailable(stun));
        scn.MoveCardsToLocation(site, scn.GetLSCard("rey"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(stun);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("rey")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("finn")));
    }

    @Test
    public void IWantThatMapFlipsWithFirstOrderCharactersControllingTwoBattlegrounds() {
        var scn = GetScenario(Objective("finn"));
        //test1: not with one battleground, or when the second is controlled by a character who is not First Order
        //test2: not while a Resistance Agent is present at a battleground site
        //test3: an Agent somewhere else does not matter once the two are controlled
        //test4: flips back when a Resistance Agent is present at a battleground site
        var objective = scn.GetDSCard("objective");
        var village = scn.GetDSCard("village");
        var market = scn.GetDSCard("market");
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(village, scn.GetDSCard("trooper1"));
        scn.MoveCardsToLocation(market, scn.GetDSCard("fett"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(objective.isFlipped()); //test1
        scn.MoveCardsToLocation(market, scn.GetDSCard("trooper2"));
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("finn"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(objective.isFlipped()); //test2
        scn.MoveCardsToHand(scn.GetLSCard("finn"));
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(objective.isFlipped()); //test3
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("finn"));
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(objective.isFlipped()); //test4
    }

    @Test
    public void AndNowYoullGiveItToMeFlipsBackWithoutTwoOccupiedBattlegrounds() {
        var scn = GetScenario(Objective("finn"));
        //test1: stays while you occupy two battlegrounds, even without control or First Order characters
        //test2: flips back with only one
        var objective = scn.GetDSCard("objective");
        var village = scn.GetDSCard("village");
        scn.StartGame();
        Flip(scn);
        scn.MoveCardsToDSHand(scn.GetDSCard("trooper1"));
        scn.MoveCardsToLocation(village, scn.GetDSCard("fett"), scn.GetLSCard("rey"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(objective.isFlipped()); //test1
        scn.MoveCardsToDSHand(scn.GetDSCard("fett"));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(objective.isFlipped()); //test2
    }

    /** Dark Side battles Rey and Obi-Wan at the Marketplace with this character, up to Light Side's battle destiny. */
    private void BattleUpToLightSideDestiny(VirtualTableScenario scn, String darkCharacter) {
        var market = scn.GetDSCard("market");
        scn.StartGame();
        Flip(scn);
        scn.MoveCardsToLocation(market, scn.GetDSCard(darkCharacter), scn.GetLSCard("rey"), scn.GetLSCard("obiwan"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureLSForcePile(5);
        scn.PrepareLSDestiny(5);
        scn.DSInitiateBattle(market);
        scn.PassAllResponses();
        scn.SkipToPowerSegment();
        if (scn.DSDecisionAvailable("battle destiny?")) {
            scn.DSChooseNo();
            scn.PassAllResponses();
        }
        scn.LSExpectDecision("battle destiny?");
        scn.LSChooseYes();
    }

    @Test
    public void AndNowYoullGiveItToMeMakesOpponentUseOneForceToDrawBattleDestinyWhereYouHaveLeader() {
        var scn = GetScenario(Objective("finn"));
        BattleUpToLightSideDestiny(scn, "hux");
        int force = scn.GetLSForcePileCount();
        int lost = scn.GetLSLostPileCount();
        scn.PassAllResponsesUntil("Choose effect to draw card for battle destiny");
        scn.LSChoose("Use 1 Force");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertEquals(lost, scn.GetLSLostPileCount());
        assertEquals(6, scn.GetLSTotalDestiny()); // 5, +1 from Rey
    }

    @Test
    public void AndNowYoullGiveItToMeMayMakeOpponentLoseOneForceToDrawBattleDestiny() {
        var scn = GetScenario(Objective("finn"));
        BattleUpToLightSideDestiny(scn, "kylo");
        int force = scn.GetLSForcePileCount();
        int lost = scn.GetLSLostPileCount();
        scn.PassAllResponsesUntil("Choose effect to draw card for battle destiny");
        scn.LSChoose("Lose 1 Force");
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSChooseCard(scn.GetTopOfLSForcePile());
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertEquals(lost + 1, scn.GetLSLostPileCount());
        assertEquals(6, scn.GetLSTotalDestiny());
    }

    @Test
    public void AndNowYoullGiveItToMeStopsBattleDestinyWhenOpponentPaysNeither() {
        var scn = GetScenario(Objective("finn"));
        BattleUpToLightSideDestiny(scn, "hux");
        int force = scn.GetLSForcePileCount();
        int lost = scn.GetLSLostPileCount();
        scn.PassAllResponsesUntil("Choose effect to draw card for battle destiny");
        scn.LSChoose("Neither");
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        assertEquals(lost, scn.GetLSLostPileCount());
        assertEquals(0, scn.GetLSTotalDestiny());
    }

    @Test
    public void AndNowYoullGiveItToMeDoesNotChargeForBattleDestinyWithoutFirstOrderLeader() {
        var scn = GetScenario(Objective("finn"));
        BattleUpToLightSideDestiny(scn, "fett");
        int force = scn.GetLSForcePileCount();
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        assertEquals(6, scn.GetLSTotalDestiny());
    }

    /** Light Side plays Advance Preparation to retrieve 1 Force while the Objective is flipped; returns the Lost Pile change. */
    private int RetrieveWithAdvancePreparation(VirtualTableScenario scn) {
        var preparation = scn.GetLSCard("preparation");
        scn.StartGame();
        Flip(scn);
        scn.MoveCardsToLSHand(preparation, scn.GetLSCard("clear"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.GetDSCard("objective").isFlipped());
        int lost = scn.GetLSLostPileCount();
        scn.LSPlayCard(preparation);
        if (scn.LSAnyDecisionsAvailable())
            scn.LSChooseCard(scn.GetLSCard("clear"));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("clear"));
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void AndNowYoullGiveItToMeCancelsOpponentsForceRetrieval() {
        assertEquals(0, RetrieveWithAdvancePreparation(GetScenario(Objective("finn"))));
    }

    @Test
    public void AndNowYoullGiveItToMeDoesNotCancelForceRetrievalWithBB8OnTable() {
        var scn = GetScenario(Objective("finn"));
        var preparation = scn.GetLSCard("preparation");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("bb8"));
        Flip(scn);
        scn.MoveCardsToLSHand(preparation, scn.GetLSCard("clear"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.LSPlayCard(preparation);
        scn.LSChooseCard(scn.GetLSCard("clear"));
        scn.PassAllResponses();
        assertEquals(lost - 1, scn.GetLSLostPileCount());
    }

    @Test
    public void AndNowYoullGiveItToMeStacksInterruptFromLostPileOnceDuringYourTurnWithKylo() {
        var scn = GetScenario(Objective("finn"));
        //test1: not without Kylo on table
        //test2: only an Interrupt
        //test3: once per turn
        //test4: not during opponent's turn
        var objective = scn.GetDSCard("objective");
        var stun = scn.GetDSCard("stun");
        scn.StartGame();
        Flip(scn);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("fett"), stun, scn.GetDSCard("sense"));
        assertFalse(scn.DSCardActionAvailable(objective, "Stack")); //test1
        scn.MoveCardsToLocation(scn.GetDSCard("village"), scn.GetDSCard("kylo"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(objective, "Stack");
        assertFalse(DSMayChoose(scn, scn.GetDSCard("fett"))); //test2
        assertTrue(DSMayChoose(scn, stun)); //test2
        scn.DSChooseCard(stun);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetDSCard("finish"), stun));
        assertFalse(stun.isStackedAsInactive());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(objective, "Stack")); //test3
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(objective, "Stack")); //test4
    }

    private boolean DSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.DSGetADParamAsList("blueprintId");
        var selectable = scn.DSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    @Test
    public void AndNowYoullGiveItToMePlaysStackedInterruptOncePerTurnAndPlacesItOutOfPlay() {
        var scn = GetScenario(Objective("finn"));
        //test1: not without Kylo on table
        //test2: played as if from hand, paying its cost, then placed out of play
        //test3: once per turn
        var objective = scn.GetDSCard("objective");
        var stun = scn.GetDSCard("stun");
        var rey = scn.GetLSCard("rey");
        scn.StartGame();
        Flip(scn);
        scn.StackCardsOn(scn.GetDSCard("finish"), stun, scn.GetDSCard("sense"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), rey);
        scn.EnsureDSForcePile(4);
        assertFalse(scn.DSCardActionAvailable(objective, "Play stacked Interrupt")); //test1
        scn.MoveCardsToLocation(scn.GetDSCard("village"), scn.GetDSCard("kylo"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(4);
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(objective, "Play stacked Interrupt");
        scn.DSChooseCard(stun);
        scn.PassAllResponses();
        assertInZone(Zone.HAND, rey); //test2
        assertEquals(force - 2, scn.GetDSForcePileCount()); //test2
        assertInZone(Zone.OUT_OF_PLAY, stun); //test2
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(objective, "Play stacked Interrupt")); //test3
    }

    @Test
    public void AndNowYoullGiveItToMePlaysStackedInterruptAsResponseInOpponentsTurn() {
        var scn = GetScenario(Objective("finn"));
        var preparation = scn.GetLSCard("preparation");
        var sense = scn.GetDSCard("sense");
        scn.StartGame();
        Flip(scn);
        scn.MoveCardsToLocation(scn.GetDSCard("village"), scn.GetDSCard("kylo"));
        scn.StackCardsOn(scn.GetDSCard("finish"), sense);
        scn.MoveCardsToLSHand(preparation, scn.GetLSCard("clear"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(1);
        scn.LSPlayCard(preparation);
        scn.LSChooseCard(scn.GetLSCard("clear"));
        for (int i = 0; i < 6 && !scn.DSDecisionAvailable("Playing"); ++i)
            scn.PassResponses("optional");
        scn.DSUseCardAction(scn.GetDSCard("objective"), "Play stacked Interrupt");
        scn.DSChooseCard(sense);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, sense);
        assertInZone(Zone.LOST_PILE, preparation);
    }
}
