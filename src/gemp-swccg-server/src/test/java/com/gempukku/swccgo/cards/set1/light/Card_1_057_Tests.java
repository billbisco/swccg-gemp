package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Obi-Wan's Cape */
public class Card_1_057_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_57"); // Obi-Wan's Cape
                    put("leia", "1_17"); // Leia Organa
                    put("talz", "1_31"); // Talz
                    put("droid", "1_18"); // LIN-V8K (Elleyein-Veeatekay)
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("trooper2", "1_194"); // Stormtrooper
                    put("motti", "1_164"); // Admiral Motti
                    put("dining", "5_168"); // Cloud City: Dining Room
                    put("jungle", "1_298"); // Yavin 4: Jungle
                    put("vader", "1_168"); // Darth Vader
                    put("boba", "105_4"); // Boba Fett
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ObiWansCapeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Obi-Wan's Cape", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    private VirtualTableScenario GetCapeOnLeia(String... opponents) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("dining"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"));
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("card"));
        for (String name : opponents)
            scn.MoveCardsToLocation(site, scn.GetDSCard(name));
        return scn;
    }

    /** Light initiates a battle where Leia wears the Cape and uses the Cape to choose the Stormtrooper. */
    private VirtualTableScenario GetStormtrooperChosen() {
        var scn = GetCapeOnLeia("motti", "trooper");
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(3);
        scn.LSUseCardAction(scn.GetLSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        int force = scn.GetLSForcePileCount();
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("trooper")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("motti")));
        scn.LSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.DSExpectDecision("move away?");
        return scn;
    }

    @Test
    public void ObiWansCapeDeploysForTwoForceOnYourRebelOrAlienOnly() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"), scn.GetLSCard("talz"), scn.GetLSCard("droid"), scn.GetDSCard("boba"));
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(2);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(card);
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("leia"), scn.GetLSCard("talz")));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("droid"), scn.GetDSCard("boba")));
        scn.LSChooseCard(scn.GetLSCard("talz"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("talz"), card));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void ObiWansCapeMayNotDeployWithOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(1);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("card")));
    }

    private float GetImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void ObiWansCapeMakesOnlyItsWearerImmuneToAttritionLessThanFive() {
        var scn = GetCapeOnLeia();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("talz"));
        assertEquals(5, GetImmunity(scn, scn.GetLSCard("leia")), scn.epsilon);
        assertEquals(0, GetImmunity(scn, scn.GetLSCard("talz")), scn.epsilon);
    }

    @Test
    public void ObiWansCapeMakesChosenCharacterMoveAwayForFreeWhenOpponentAgrees() {
        var scn = GetStormtrooperChosen();
        int force = scn.GetDSForcePileCount();
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("dining"), scn.GetDSCard("trooper"));
        assertEquals(force, scn.GetDSForcePileCount());
        assertFalse(scn.IsParticipatingInBattle(scn.GetDSCard("trooper")));
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("motti")));
    }

    @Test
    public void ObiWansCapeMakesChosenCharacterLostWhenOpponentDeclinesToMove() {
        var scn = GetStormtrooperChosen();
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("trooper"));
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("motti"));
    }

    /** Dark initiates a battle at the site and Light has the given amount of Force. */
    private void StartBattleByOpponent(VirtualTableScenario scn, PhysicalCardImpl site, int force, String expected) {
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DrainLSForcePileTo(force);
        scn.EnsureLSForcePile(force);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSExpectDecision(expected);
    }

    @Test
    public void ObiWansCapeMayBeUsedWhenOpponentInitiatesBattle() {
        var scn = GetCapeOnLeia("vader", "trooper");
        StartBattleByOpponent(scn, scn.GetLSStartingLocation(), 1, "Battle just initiated");
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void ObiWansCapeRequiresOneForce() {
        var scn = GetCapeOnLeia("vader", "trooper");
        StartBattleByOpponent(scn, scn.GetLSStartingLocation(), 0, "BATTLE_INITIATED");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void ObiWansCapeRequiresOpponentsCharacterOfAbilityOne() {
        var scn = GetCapeOnLeia("motti", "vader");
        StartBattleByOpponent(scn, scn.GetLSStartingLocation(), 3, "BATTLE_INITIATED");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void ObiWansCapeMayNotBeUsedForBattleAtAnotherSite() {
        var scn = GetCapeOnLeia("trooper");
        scn.MoveCardsToLocation(scn.GetDSCard("dining"), scn.GetDSCard("vader"), scn.GetDSCard("trooper2"), scn.GetLSCard("luke"));
        StartBattleByOpponent(scn, scn.GetDSCard("dining"), 3, "BATTLE_INITIATED");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    /** Advanced Rulebook, "move away": the action needs a related site on table to move to. */
    @Test
    public void ObiWansCapeMayNotBeUsedWithoutARelatedSiteOnTable() {
        var scn = GetScenario();
        var chamber = scn.GetDSCard("jungle");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("leia"), scn.GetDSCard("motti"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(3);
        scn.LSUseCardAction(chamber, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
