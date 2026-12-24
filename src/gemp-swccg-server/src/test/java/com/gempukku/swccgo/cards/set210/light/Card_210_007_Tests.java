package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_210_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hole", "210_7");
                    put("nadon", "1_20"); // Momaw Nadon (Ithorian)
                    put("wolfman", "1_30"); // Shistavanen Wolfman
                    put("kabe", "1_14"); // Kabe (Chadra-Fan)
                    put("wookiee", "7_50"); // Wookiee
                    put("gungan", "12_7"); // Gungan Warrior
                    put("wookiee2", "7_50"); // Wookiee
                    put("luke", "1_19");
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                    put("throne", "1_138"); // Yavin 4: Massassi Throne Room (not a battleground)
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("alter", "1_234"); // Alter
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AncientWateringHoleStatsAreCorrect() {
        /**
         * Title: Ancient Watering Hole
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Effect, Episode Vii, Virtual Set 10
         * Set: Virtual Set 10
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("hole").getBlueprint();

        assertEquals("Ancient Watering Hole", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_10, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_10);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void AncientWateringHoleDeploysOnTable() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("hole"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("hole"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("hole"));
    }

    @Test
    public void AncientWateringHoleMakesYourRepImmuneToAttrition() {
        var scn = Start();
        scn.gameState().setRep(VirtualTableScenario.LS, scn.GetLSCard("nadon"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("hole"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("nadon"), scn.GetLSCard("kabe"));
        assertTrue(AttritionImmunity(scn, scn.GetLSCard("nadon")) > 50);
        assertEquals(0, AttritionImmunity(scn, scn.GetLSCard("kabe")), scn.epsilon);
    }

    /** Four species at your Chasm Walkway and one more character at the Marketplace. */
    private VirtualTableScenario WithAliens(String fifth) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("hole"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("wolfman"), scn.GetLSCard("kabe"), scn.GetLSCard("wookiee"), scn.GetLSCard("gungan"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(fifth));
        return scn;
    }

    @Test
    public void AncientWateringHoleWithFiveSpeciesMakesYourAliensForfeitPlusOne() {
        //test1: with five; test2: a character at the same place who is no alien; test3: with only four species
        var scn = WithAliens("nadon");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        assertEquals(4, scn.GetForfeit(scn.GetLSCard("nadon"))); //test1
        assertEquals(4, scn.GetForfeit(scn.GetLSCard("kabe")));
        assertEquals(7, scn.GetForfeit(scn.GetLSCard("luke"))); //test2
        scn = WithAliens("wookiee2");
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("kabe"))); //test3
    }

    private int Drain(String fifth, String drainer, boolean battleground) {
        var scn = WithAliens(fifth);
        var site = battleground ? scn.GetLSCard("dunes") : scn.GetLSCard("throne");
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLocation(site, scn.GetLSCard(drainer));
        scn.SkipToLSTurn(Phase.CONTROL);
        return LSDrain(scn, site);
    }

    @Test
    public void AncientWateringHoleWithFiveSpeciesAddsOneToForceDrainsAtBattlegroundsWhereYouHaveAlien() {
        assertEquals(2, Drain("nadon", "nadon", true));
        assertEquals(1, Drain("nadon", "luke", true)); //no alien there
        assertEquals(0, Drain("nadon", "nadon", false)); //no Dark Side icon there
        assertEquals(1, Drain("wookiee2", "wookiee2", true)); //four species
    }

    private int TotalDestiny(String fifth, String fighter) {
        var scn = WithAliens(fifth);
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetDSCard("vader"), scn.GetLSCard("ben"), scn.GetLSCard(fighter));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("dunes"));
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(3);
        for (int i = 0; i < 40 && scn.GetLSTotalDestiny() == 0; i++) Step(scn);
        return scn.GetLSTotalDestiny();
    }

    @Test
    public void AncientWateringHoleWithFiveSpeciesAddsOneToYourTotalBattleDestinyWhereYouHaveAlien() {
        assertEquals(4, TotalDestiny("nadon", "nadon"));
        assertEquals(3, TotalDestiny("nadon", "luke"));
        assertEquals(3, TotalDestiny("wookiee2", "wookiee2"));
    }

    @Test
    public void AncientWateringHoleIsImmuneToAlter() {
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("hole"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private int LSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.LSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingDSForceLossPayment()) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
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
}
