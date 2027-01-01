package com.gempukku.swccgo.cards.set222.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_222_029_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("young", "222_29");
                    put("saber", "9_90"); // Luke's Lightsaber
                    put("jedisaber", "1_155"); // Jedi Lightsaber
                    put("focus", "223_31"); // A Jedi's Focus
                    put("fury", "221_43"); // A Jedi's Fury
                    put("stew", "1_72"); // Beru Stew
                    put("village", "1112_9"); // Endor: Ewok Village
                    put("snowspeeder", "104_3"); // Rebel Snowspeeder
                }},
                new HashMap<>() {{
                    put("bunker", "8_160"); // Endor: Bunker (no battleground)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void YoungSkywalkerStatsAreCorrect() {
        /**
         * Title: Young Skywalker
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 6
         * Deploy: 8
         * Power: 6
         * Ability: 6
         * Forfeit: 9
         * Icons: Rebel, Death Star Ii, Pilot, Warrior, Virtual Set 22
         * Keywords: Scout
         * Persona: Luke
         * Set: Virtual Set 22
         * Lore: 'Greetings, Exalted One. Allow me to introduce myself. I am Luke Skywalker, Jedi Knight and friend to Captain Solo.' Scout.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("young").getBlueprint();

        assertEquals("Young Skywalker", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        assertEquals("'Greetings, Exalted One. Allow me to introduce myself. I am Luke Skywalker, Jedi Knight and friend to Captain Solo.' Scout.", card.getLore());
        assertTrue(card.hasPersona(Persona.LUKE));
        assertEquals(ExpansionSet.SET_22, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_22);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void YoungSkywalkerAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("snowspeeder"));
        scn.BoardAsPilot(scn.GetLSCard("snowspeeder"), scn.GetLSCard("young"));
        assertEquals(2 + 2, scn.GetPower(scn.GetLSCard("snowspeeder")));
    }

    private int Cost(String site) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("village"));
        scn.MoveLocationToTable(scn.GetDSCard("bunker"));
        scn.MoveCardsToLocation(scn.GetDSCard("bunker"), scn.GetLSCard("snowspeeder"));
        scn.MoveCardsToLSHand(scn.GetLSCard("young"));
        LSReady(scn, 10);
        return LSPays(scn, "young", site.equals("village") ? scn.GetLSCard("village") : site.equals("bunker") ? scn.GetDSCard("bunker") : scn.GetDSStartingLocation());
    }

    @Test
    public void YoungSkywalkerDeploysMinusThreeToEndor() {
        //test1: a battleground; test2: a site that is no battleground; test3: elsewhere
        assertEquals(5, Cost("village")); //test1
        assertEquals(5, Cost("bunker")); //test2
        assertEquals(8, Cost("market")); //test3
    }

    @Test
    public void YoungSkywalkerPowerAndImmunityWhileArmedWithLukesLightsaber() {
        //test1: without it; test2: with it; test3: another lightsaber does not count
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("young"));
        assertEquals(6, scn.GetPower(scn.GetLSCard("young"))); //test1
        assertEquals(5, AttritionImmunity(scn, scn.GetLSCard("young")), 0.001);
        scn.AttachCardsTo(scn.GetLSCard("young"), scn.GetLSCard("saber"));
        assertEquals(8, scn.GetPower(scn.GetLSCard("young"))); //test2
        assertEquals(6, AttritionImmunity(scn, scn.GetLSCard("young")), 0.001);
        scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("young"));
        scn.AttachCardsTo(scn.GetLSCard("young"), scn.GetLSCard("jedisaber"));
        assertEquals(6, scn.GetPower(scn.GetLSCard("young"))); //test3
        assertEquals(5, AttritionImmunity(scn, scn.GetLSCard("young")), 0.001);
    }

    @Test
    public void YoungSkywalkerRetrievesJedisFocusOrFuryIntoHandOncePerGame() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("young"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("focus"), scn.GetLSCard("fury"), scn.GetLSCard("stew"));
        scn.LSUseCardAction(scn.GetLSCard("young"), "Retrieve");
        scn.PassAllResponses();
        assertTrue(LSMayChoose(scn, "focus"));
        assertTrue(LSMayChoose(scn, "fury"));
        assertTrue(LSOnlySees(scn, "stew"));
        scn.LSChooseCard(scn.GetLSCard("fury"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("fury"));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("young"), "Retrieve"));
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private int LSPays(VirtualTableScenario scn, String card, PhysicalCardImpl target) {
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
    }
}
