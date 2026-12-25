package com.gempukku.swccgo.cards.set224.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_224_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("padawan", "200_2"); // Anakin Skywalker, Padawan Learner (power 5)
                    put("padawan2", "11_6"); // Obi-Wan Kenobi, Padawan Learner
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("sister", "224_6");
                    put("vader", "1_168");
                    put("hatred", "1_194"); // Stormtrooper (as 'Hatred' card)
                    put("hatred2", "1_249"); // Imperial Barrier (as 'Hatred' card)
                    put("saber", "1_314"); // Dark Jedi Lightsaber
                    put("rifle", "1_312"); // Blaster Rifle (no lightsaber)
                    put("lost", "1_163");
                    put("used1", "1_304");
                    put("used2", "1_302");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void SecondSisterStatsAreCorrect() {
        /**
         * Title: Second Sister
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 5
         * Power: 4
         * Ability: 5
         * Forfeit: 7
         * Icons: Imperial, Pilot, Warrior, Virtual Set 24
         * Keywords: Inquisitor, Female
         * Set: Virtual Set 24
         * Lore: Female Inquisitor.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("sister").getBlueprint();

        assertEquals("Second Sister", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals("Female Inquisitor.", card.getLore());
        assertEquals(ExpansionSet.SET_24, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_24);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.INQUISITOR);
            add(Keyword.FEMALE);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void SecondSisterMakesPadawansPowerMinusTwoHere() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("padawan"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("padawan2"));
        int padawan = scn.GetPower(scn.GetLSCard("padawan")), luke = scn.GetPower(scn.GetLSCard("luke")), elsewhere = scn.GetPower(scn.GetLSCard("padawan2"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("sister"));
        assertEquals(padawan - 2, scn.GetPower(scn.GetLSCard("padawan")));
        assertEquals(luke, scn.GetPower(scn.GetLSCard("luke")));
        assertEquals(elsewhere, scn.GetPower(scn.GetLSCard("padawan2")));
    }

    private VirtualTableScenario WithHatred(boolean here) {
        var scn = Start();
        scn.MoveCardsToLocation(here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("sister"));
        scn.StackCardsFaceDownOn(scn.GetLSCard("luke"), scn.GetDSCard("hatred"), scn.GetDSCard("hatred2"));
        scn.GetDSCard("hatred").setHatredCard(true);
        scn.GetDSCard("hatred2").setHatredCard(true);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("saber"), scn.GetDSCard("rifle"), scn.GetDSCard("lost"));
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard("used1"), scn.GetDSCard("used2"));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void SecondSisterPlacesHatredCardInLostPileToDeployLightsaberOnHerselfFromLostPile() {
        //test1: only a lightsaber; test2: on Second Sister; test3: the 'Hatred' card is lost
        var scn = WithHatred(true);
        scn.DSUseCardAction(scn.GetDSCard("sister"), "Deploy a lightsaber");
        scn.DSChooseCard(scn.GetDSCard("hatred"));
        scn.PassAllResponses();
        assertTrue(DSMayChoose(scn, "saber"));
        assertTrue(DSOnlySees(scn, "rifle")); //test1
        scn.DSChooseCard(scn.GetDSCard("saber"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("sister"), scn.GetDSCard("saber"))); //test2
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("hatred")); //test3
        assertTrue(scn.IsStackedOn(scn.GetLSCard("luke"), scn.GetDSCard("hatred2")));
    }

    @Test
    public void SecondSisterPlacesHatredCardInLostPileToTakeAnyCardFromUsedPileOncePerGame() {
        //test1: any card of the Used Pile; test2: once per game, for both choices together
        var scn = WithHatred(true);
        scn.DSUseCardAction(scn.GetDSCard("sister"), "Used Pile");
        scn.DSChooseCard(scn.GetDSCard("hatred"));
        scn.PassAllResponses();
        assertTrue(DSMayChoose(scn, "used1"));
        scn.DSChooseCard(scn.GetDSCard("used2"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("used2")); //test1
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("hatred"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("sister"))); //test2
    }

    @Test
    public void SecondSisterNeedsHatredCardHere() {
        var scn = WithHatred(false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("sister")));
    }

    @Test
    public void SecondSisterImmuneToAttritionLessThanFourUnlessVaderHere() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("sister"));
        assertEquals(4, AttritionImmunity(scn, scn.GetDSCard("sister")), 0.001);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        assertEquals(4, AttritionImmunity(scn, scn.GetDSCard("sister")), 0.001);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        assertEquals(0, AttritionImmunity(scn, scn.GetDSCard("sister")), 0.001);
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }

    @Test
    public void SecondSisterDoesNotReshuffleLostPileWhenDeployingLightsaber() {
        //test1: "reshuffle" is printed for the Used Pile only
        var scn = WithHatred(true);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFillerRange(12).toArray(new PhysicalCardImpl[0]));
        scn.DSUseCardAction(scn.GetDSCard("sister"), "Deploy a lightsaber");
        scn.DSChooseCard(scn.GetDSCard("hatred"));
        scn.PassAllResponses();
        var order = new ArrayList<>(scn.GetDSLostPile());
        order.remove(scn.GetDSCard("saber"));
        scn.DSChooseCard(scn.GetDSCard("saber"));
        scn.PassAllResponses();
        assertEquals(order, scn.GetDSLostPile()); //test1
    }
}
