package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_216_031_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("holocron", "216_31");
                    put("kenobi", "209_6"); // General Kenobi (ability 6, pilot)
                    put("padawan", "11_6"); // Obi-Wan Kenobi, Padawan Learner (ability 5)
                    put("luke", "1_19"); // Luke Skywalker (ability 4)
                    put("ywing", "1_147");
                    put("tibrin", "6_87");
                    put("yoda", "4_2"); // Yoda
                    put("hut", "4_89"); // Dagobah: Yoda's Hut
                    put("greatWarrior", "4_77"); // Great Warrior
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("st1", "1_194");
                    put("motti", "1_164"); // Admiral Motti (ability 3)
                    put("destroyer", "1_302");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void JediHolocronStatsAreCorrect() {
        /**
         * Title: Jedi Holocron
         * Side: Light
         * Type: Device
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Icons: Device, Episode I, Virtual Set 16
         * Keywords: Deploys On Characters
         * Set: Virtual Set 16
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("holocron").getBlueprint();

        assertEquals("Jedi Holocron", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void JediHolocronDeploysOnYourCharacterOfAbilityAboveFour() {
        for (String name : List.of("padawan", "luke")) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(name), scn.GetDSCard("vader"));
            scn.MoveCardsToLSHand(scn.GetLSCard("holocron"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertEquals(name.equals("padawan"), scn.LSDeployAvailable(scn.GetLSCard("holocron")));
        }
    }

    private float DrainAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        return scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), site, VirtualTableScenario.LS);
    }

    @Test
    public void JediHolocronAddsOneToForceDrainWherePresent() {
        //test1: here; test2: elsewhere; test3: not present, aboard an enclosed starship
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("kenobi"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        float here = DrainAt(scn, site);
        float elsewhere = DrainAt(scn, scn.GetLSStartingLocation());
        scn.AttachCardsTo(scn.GetLSCard("kenobi"), scn.GetLSCard("holocron"));
        assertEquals(here + 1, DrainAt(scn, site), scn.epsilon); //test1
        assertEquals(elsewhere, DrainAt(scn, scn.GetLSStartingLocation()), scn.epsilon); //test2
        scn = Start();
        var tibrin = scn.GetLSCard("tibrin");
        scn.MoveLocationToTable(tibrin);
        scn.MoveCardsToLocation(tibrin, scn.GetLSCard("ywing"));
        scn.BoardAsPilot(scn.GetLSCard("ywing"), scn.GetLSCard("kenobi"));
        here = DrainAt(scn, tibrin);
        scn.AttachCardsTo(scn.GetLSCard("kenobi"), scn.GetLSCard("holocron"));
        assertEquals(here, DrainAt(scn, tibrin), scn.epsilon); //test3
    }

    @Test
    public void JediHolocronStacksFirstForceLostToForceDrainHere() {
        //test1: the first Force lost, face down; test2: the others are lost
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        var holocron = scn.GetLSCard("holocron");
        scn.MoveCardsToLocation(site, scn.GetLSCard("kenobi"));
        scn.AttachCardsTo(scn.GetLSCard("kenobi"), holocron);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        for (int i = 0; i < 8 && !scn.AwaitingDSForceLossPayment(); i++) Step(scn);
        assertTrue(scn.GetForceDrainTotal() > 1);
        int drain = scn.GetForceDrainTotal();
        var first = scn.GetTopOfDSReserveDeck();
        for (int i = 0; i < 30 && scn.IsActiveForceDrain(); i++) Step(scn);
        assertTrue(scn.IsStackedOn(holocron, first)); //test1
        assertEquals(Zone.STACKED_FACE_DOWN, first.getZone());
        assertEquals(1, scn.GetStackedCards(holocron).size());
        assertEquals(drain - 1, scn.GetDSLostPileCount()); //test2
    }

    @Test
    public void JediHolocronDoesNotStackForceLostElsewhere() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("kenobi"));
        scn.AttachCardsTo(scn.GetLSCard("kenobi"), scn.GetLSCard("holocron"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        for (int i = 0; i < 40 && scn.IsActiveForceDrain(); i++) Step(scn);
        assertEquals(0, scn.GetStackedCards(scn.GetLSCard("holocron")).size());
        assertTrue(scn.GetDSLostPileCount() > 0);
    }

    /** Dark Side has ability of exactly 4 in a battle at the Holocron's location; returns its number of battle destinies. */
    private int DarkBattleDestinies(boolean aboardStarship, int stacked) {
        var scn = Start();
        var location = aboardStarship ? scn.GetLSCard("tibrin") : scn.GetDSStartingLocation();
        if (aboardStarship) {
            scn.MoveLocationToTable(location);
            scn.MoveCardsToLocation(location, scn.GetLSCard("ywing"), scn.GetDSCard("destroyer"));
            scn.BoardAsPilot(scn.GetLSCard("ywing"), scn.GetLSCard("kenobi"));
            scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("motti"));
        } else scn.MoveCardsToLocation(location, scn.GetLSCard("kenobi"), scn.GetDSCard("motti"), scn.GetDSCard("st1"));
        assertEquals(4, scn.GetDSAbilityAtLocation(location));
        scn.AttachCardsTo(scn.GetLSCard("kenobi"), scn.GetLSCard("holocron"));
        for (int i = 1; i <= stacked; i++) scn.StackCardsFaceDownOn(scn.GetLSCard("holocron"), scn.GetDSFiller(i));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(location);
        for (int i = 0; i < 10 && !scn.AwaitingLSWeaponsSegmentActions() && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        assertEquals(1, scn.GetLSBattleDestinyCount());
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void JediHolocronRaisesOpponentsAbilityRequiredForBattleDestinyPerCardStacked() {
        assertEquals(1, DarkBattleDestinies(false, 0));
        assertEquals(0, DarkBattleDestinies(false, 1));
    }

    @Test
    public void JediHolocronDoesNotRaiseAbilityRequiredWhileNotPresent() {
        assertEquals(1, DarkBattleDestinies(true, 1));
    }

    @Test
    public void JediHolocronAddsOneToTrainingDestinyHere() {
        for (boolean here : new boolean[]{true, false}) {
            var scn = Start();
            var hut = scn.GetLSCard("hut");
            var test = scn.GetLSCard("greatWarrior");
            scn.MoveLocationToTable(hut);
            scn.AttachCardsTo(hut, test);
            scn.MoveCardsToLocation(hut, scn.GetLSCard("luke"), scn.GetLSCard("yoda"));
            test.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, scn.GetLSCard("luke"), Filters.sameCardId(scn.GetLSCard("luke")));
            test.setTargetedCard(TargetId.JEDI_TEST_MENTOR, null, scn.GetLSCard("yoda"), Filters.sameCardId(scn.GetLSCard("yoda")));
            scn.MoveCardsToLocation(here ? hut : scn.GetLSStartingLocation(), scn.GetLSCard("kenobi"));
            scn.AttachCardsTo(scn.GetLSCard("kenobi"), scn.GetLSCard("holocron"));
            var query = scn.game().getModifiersQuerying();
            double bonus = query.getModifiersAffectingCard(scn.gameState(), ModifierType.EACH_TRAINING_DESTINY, test).stream()
                    .mapToDouble(m -> m.getValue(scn.gameState(), query, scn.GetLSCard("ywing"))).sum();
            assertEquals(here ? 1 : 0, bonus, scn.epsilon);
        }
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
        else scn.PlayerPass(decider);
    }
}
