package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.querying.Cards;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.Consumer;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/** Communing (Legacy Block 7.3, 1273_33 / 601_41); the class shows the latest text. */
public class Card_601_041_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("communing", "601_41");
                    put("obi", "1_21");
                    put("obi2", "1_21");
                    put("yoda", "4_4");
                    put("luke", "9_24");
                    put("sacrifice", "1_99");
                    put("gone", "11_19");
                    put("rookie", "1_28");
                }},
                new HashMap<>() {{
                    put("ventress", "221_8");
                    put("vader", "1_168");
                }},
                20,
                20,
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
    public void CommuningStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("communing").getBlueprint();
        
        assertEquals("Communing", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.LEGACY_BLOCK_7);
            add(Icon.EPIC_EVENT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void CommuningShowsTheLatestText() {
        assertEquals("If your starting location has exactly 2 [Light Side Force], play instead of a starting interrupt. deploy from Reserve Deck two always [Immune to Alter] Effects; reshuffle. Deploy on table; take into hand and stack a Jedi here from Reserve Deck (that Jedi is 'communing'); reshuffle. \nLuminous Beings: Whenever a Jedi is lost (or placed out of play) from table, may stack it here. Jedi stacked here are considered out of play. You generate +1 Force for each card stacked here. I Can't Believe He's Gone Is canceled. Once per turn, if two cards here, may use 1 Force to look at top card of Reserve Deck, Force Pile, and/or Used Pile; return one card to each deck or pile.", GetScenario().GetLSCard("communing").getBlueprint().getGameText());
    }

    private VirtualTableScenario GetStartScenario(String startingLocation, StartingSetup start) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("communing", "601_41");
                    put("obi", "1_21");
                    put("plan", "8_35");
                    put("fades", "9_38");
                    put("foils", "7_75");
                }},
                new HashMap<>() {{
                }},
                20,
                20,
                StartingSetup.LSStartingLocation(startingLocation),
                StartingSetup.DefaultDSGroundLocation,
                start,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private StartingSetup Start(Consumer<VirtualTableScenario> steps) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>();
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                steps.accept(scn);
            }
        };
    }

    @Test
    public void CommuningPlaysInsteadOfAStartingInterruptWhenStartingLocationHasExactly2LightSideForce() {
        //test1: two Effects always immune to Alter deploy, any other Effect may not be chosen
        //test2: Communing is on table with a Jedi stacked on it
        var scn = GetStartScenario("1_139", Start(s -> {
            s.LSChooseCard(s.GetLSCard("communing"));
            s.PassAllResponses();
            assertEquals(2, s.LSGetSelectableCount()); //test1
            s.LSChooseCard(s.GetLSCard("plan"));
            s.PassAllResponses();
            s.LSChooseCard(s.GetLSCard("fades"));
            s.PassAllResponses();
        }));
        scn.StartGame();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("plan"), scn.GetLSCard("fades")); //test1
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("communing")); //test2
        assertTrue(scn.IsStackedOn(scn.GetLSCard("communing"), scn.GetLSCard("obi"))); //test2
    }

    @Test
    public void CommuningMayNotBePlayedAtStartWhenStartingLocationHas1LightSideForce() {
        var scn = GetStartScenario("5_79", Start(s -> assertFalse(s.LSDecisionAvailable("Choose starting interrupt"))));
        scn.StartGame();
        assertNotEquals(Zone.SIDE_OF_TABLE, scn.GetLSCard("communing").getZone());
        assertNotEquals(Zone.SIDE_OF_TABLE, scn.GetLSCard("plan").getZone());
    }

    private int ForceActivatedWithJediStacked(String... jedi) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("communing"));
        for (var key : jedi)
            scn.StackCardsOn(scn.GetLSCard("communing"), scn.GetLSCard(key));
        scn.SkipToLSTurn();
        return scn.LSActivateMaxForceAndPass();
    }

    @Test
    public void CommuningGenerates1ForceForEachCardStackedHere() {
        int force = ForceActivatedWithJediStacked();
        assertEquals(force + 1, ForceActivatedWithJediStacked("obi"));
        assertEquals(force + 2, ForceActivatedWithJediStacked("obi", "yoda"));
    }

    @Test
    public void CommuningMakesJediStackedHereConsideredOutOfPlay() {
        //test1: with Obi-Wan stacked here another Obi-Wan may not deploy
        //test2: without it he may
        var scn = GetScenario();
        var obi2 = scn.GetLSCard("obi2");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("communing"));
        scn.StackCardsOn(scn.GetLSCard("communing"), scn.GetLSCard("obi"));
        scn.MoveCardsToLSHand(obi2);
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(obi2)); //test1

        scn = GetScenario();
        obi2 = scn.GetLSCard("obi2");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("communing"));
        scn.MoveCardsToLSHand(obi2);
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(obi2)); //test2
    }

    private void PassUntilLSMayUse(VirtualTableScenario scn, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 60 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(card, text)); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertTrue(scn.LSCardActionAvailable(card, text));
    }

    private VirtualTableScenario ForfeitObiWan() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("communing"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("obi"), scn.GetDSCard("vader"), scn.GetDSFiller(1));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.AwaitingLSBattleDamagePayment());
        scn.LSChooseCard(scn.GetLSCard("obi"));
        PassUntilLSMayUse(scn, scn.GetLSCard("communing"), "Stack");
        return scn;
    }

    @Test
    public void CommuningMayStackAJediLostFromTable() {
        //test1: accepted, the Jedi is stacked here
        //test2: declined, it stays in Lost Pile
        var scn = ForfeitObiWan();
        scn.LSUseCardAction(scn.GetLSCard("communing"), "Stack");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("communing"), scn.GetLSCard("obi"))); //test1

        scn = ForfeitObiWan();
        scn.LSPass();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("obi")); //test2
    }

    private VirtualTableScenario SacrificeObiWan() {
        var scn = GetScenario();
        var obi = scn.GetLSCard("obi");
        var ventress = scn.GetDSCard("ventress");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("communing"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), obi);
        scn.MoveCardsToLSHand(scn.GetLSCard("sacrifice"), scn.GetLSCard("gone"));
        scn.MoveCardsToDSHand(ventress);
        scn.EnsureDSForcePile(8);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(ventress);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        PassUntilLSMayUse(scn, scn.GetLSCard("sacrifice"), "");
        scn.LSPlayCard(scn.GetLSCard("sacrifice"));
        scn.LSChooseCard(ventress);
        scn.LSChooseCard(obi);
        PassUntilLSMayUse(scn, scn.GetLSCard("communing"), "Stack");
        return scn;
    }

    @Test
    public void CommuningMayStackAJediPlacedOutOfPlayFromTable() {
        //test1: accepted, the Jedi is stacked here
        //test2: declined, it stays out of play
        var scn = SacrificeObiWan();
        scn.LSUseCardAction(scn.GetLSCard("communing"), "Stack");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("communing"), scn.GetLSCard("obi"))); //test1

        scn = SacrificeObiWan();
        scn.LSPass();
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("obi")); //test2
    }

    @Test
    public void CommuningCancelsICantBelieveHesGone() {
        var scn = SacrificeObiWan();
        var gone = scn.GetLSCard("gone");
        scn.LSPlayCard(gone);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, gone);
    }

    @Test
    public void CommuningUses1ForceToLookAtTopCardsAndReturnOneCardToEachPileOncePerTurn() {
        //test1: not with only one card stacked here
        //test2: with two, look at the top cards of three piles and rearrange them
        //test3: once per turn
        var scn = GetScenario();
        var communing = scn.GetLSCard("communing");
        var top = scn.GetLSCard("rookie");
        var used = scn.GetLSCard("luke");
        var under = scn.GetLSCard("gone");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(communing);
        scn.StackCardsOn(communing, scn.GetLSCard("obi"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(communing)); //test1

        scn = GetScenario();
        communing = scn.GetLSCard("communing");
        top = scn.GetLSCard("rookie");
        used = scn.GetLSCard("luke");
        under = scn.GetLSCard("gone");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(communing);
        scn.StackCardsOn(communing, scn.GetLSCard("obi"), scn.GetLSCard("yoda"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(top);
        scn.MoveCardsToTopOfLSForcePile(under);
        scn.MoveCardsToTopOfLSForcePile(used);
        scn.LSUseCardAction(communing, "Look at top cards");
        scn.PassAllResponsesUntil("Choose where to look at the top card");
        scn.LSChoose("Force Pile, Reserve Deck and Used Pile");
        scn.PassAllResponsesUntil("Choose card to place in Force Pile");
        assertTrue(scn.LSHasCardChoicesAvailable(top, used, under)); //test2
        assertEquals(3, scn.LSGetSelectableCount()); //test2
        scn.LSChooseCard(top);
        scn.PassAllResponsesUntil("Choose card to place in Reserve Deck");
        scn.LSChooseCard(used);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_FORCE_PILE, top); //test2
        assertInZone(Zone.TOP_OF_RESERVE_DECK, used); //test2
        assertInZone(Zone.TOP_OF_USED_PILE, under); //test2
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(communing)); //test3
    }

    /** Two cards are stacked on Communing in Light Side's control phase, with this much Force and maybe an empty Reserve Deck. */
    private VirtualTableScenario TwoStacked(int force, boolean emptyReserveDeck) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("communing"));
        scn.StackCardsOn(scn.GetLSCard("communing"), scn.GetLSCard("obi"), scn.GetLSCard("yoda"));
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.LSActivateForceCheat(emptyReserveDeck ? scn.GetLSReserveDeckCount() : force);
        scn.DrainLSForcePileTo(force);
        if (emptyReserveDeck) scn.PassActivateActions();
        else scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void CommuningMayLookAtFewerThanThreePiles() {
        //test1: only the piles chosen are looked at
        //test2: their two cards may be exchanged, the third pile is untouched
        var scn = TwoStacked(3, false);
        var top = scn.GetLSCard("rookie");
        scn.MoveCardsToTopOfLSReserveDeck(top);
        var force = scn.GetLSForcePile().get(1);
        scn.LSUseCardAction(scn.GetLSCard("communing"), "Look at top cards");
        scn.PassAllResponsesUntil("Choose where to look at the top card");
        scn.LSChoose("Force Pile and Reserve Deck");
        scn.PassAllResponsesUntil("Choose card to place in Force Pile");
        assertEquals(2, scn.LSGetSelectableCount()); //test1
        var used = scn.GetTopOfLSUsedPile();
        scn.LSChooseCard(top);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_FORCE_PILE, top); //test2
        assertEquals(force, scn.GetTopOfLSReserveDeck());
        assertEquals(used, scn.GetTopOfLSUsedPile());
    }

    @Test
    public void CommuningMayLookAtTopCardWithOnlyOneForceAndNoReserveDeck() {
        var scn = TwoStacked(1, true);
        assertEquals(0, scn.GetLSReserveDeckCount());
        scn.LSUseCardAction(scn.GetLSCard("communing"), "Look at top cards");
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSForcePileCount());
        assertFalse(scn.LSDecisionAvailable("Choose"));
    }
}
