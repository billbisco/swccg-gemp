package com.gempukku.swccgo.cards.set1116.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class Card_1116_024_Tests {
    private static final String SHIELD = "Play a Defensive Shield";
    private static final String WEAPON = "Deploy a weapon from under Starting Effect";

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(Map.ofEntries(
                        Map.entry("blue", "1116_24"),
                        Map.entry("starting", "13_5"),
                        Map.entry("shield", "13_1"),
                        Map.entry("cannon", "1_158"),
                        Map.entry("torpedoes", "7_162"),
                        Map.entry("spare", "1_158"),
                        Map.entry("luke", "1_19"))),
                new HashMap<>(Map.ofEntries(
                        Map.entry("tie", "1_304"))),
                20, 20, StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BlueSquadron5StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("blue").getBlueprint();
        assertEquals("Blue Squadron 5", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getManeuver(), scn.epsilon);
        assertNull(card.getArmor());
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Blue Squadron B-wing. Ordered to lead attack on Executor. Drew enemy fighters away from strike force led by General Calrissian and Commander Antilles.", card.getLore());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.STARSHIP)));
        scn.BlueprintModelTypeCheck(card, new ArrayList<>(List.of(ModelType.B_WING)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.STARSHIP, Icon.PILOT, Icon.NAV_COMPUTER, Icon.SCOMP_LINK, Icon.DEATH_STAR_II)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>(List.of(Keyword.HEROIC, Keyword.BLUE_SQUADRON)));
    }

    @Test
    public void BlueSquadron5PermanentPilotProvidesAbilityTwo() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("blue"));
        assertEquals(2, scn.GetLSAbilityAtLocation(scn.GetLSStartingLocation()));
    }

    private VirtualTableScenario Deployed(boolean startingEffect, String... stacked) {
        var scn = GetScenario();
        scn.StartGame();
        if (startingEffect) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("starting"));
        for (String key : stacked) scn.StackCardsFaceDownOn(scn.GetLSCard("starting"), scn.GetLSCard(key));
        scn.MoveCardsToLSHand(scn.GetLSCard("blue"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        scn.LSDeployCard(scn.GetLSCard("blue"));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        for (int i = 0; i < 10 && !(scn.LSDecisionAvailable("optional") && scn.LSCardActionAvailable(scn.GetLSCard("blue"))) && !scn.AwaitingDSDeployPhaseActions(); i++) {
            if (scn.LSAnyDecisionsAvailable()) scn.LSPass();
            else scn.DSPass();
        }
        return scn;
    }

    private void Finish(VirtualTableScenario scn, PhysicalCardImpl... choices) {
        for (var choice : choices) if (scn.LSHasCardChoiceAvailable(choice)) scn.LSChooseCard(choice);
    }

    @Test
    public void BlueSquadron5WhenDeployedMayPlayShieldAndDeployWeaponFromUnderStartingEffect() {
        var scn = Deployed(true, "shield", "cannon");
        var blue = scn.GetLSCard("blue");
        var cannon = scn.GetLSCard("cannon");
        int force = scn.GetLSForcePileCount();
        assertTrue(scn.LSCardActionAvailable(blue, WEAPON));
        scn.LSUseCardAction(blue, SHIELD);
        Finish(scn, scn.GetLSCard("shield"));
        for (int i = 0; i < 10 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(blue, WEAPON)); i++) {
            if (scn.LSAnyDecisionsAvailable()) scn.LSPass();
            else scn.DSPass();
        }
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("shield"));
        scn.LSUseCardAction(blue, WEAPON);
        Finish(scn, cannon, blue);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(blue, cannon));
        // SW-4 Ion Cannon costs its normal 1 Force
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void BlueSquadron5MayDeclineShieldAndWeapon() {
        var scn = Deployed(true, "shield", "cannon");
        scn.LSPass();
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("starting"), scn.GetLSCard("shield")));
        assertTrue(scn.IsStackedOn(scn.GetLSCard("starting"), scn.GetLSCard("cannon")));
        assertTrue(scn.AwaitingDSDeployPhaseActions());
    }

    @Test
    public void BlueSquadron5CannotDeployAWeaponThatDoesNotDeployOnIt() {
        var scn = Deployed(true, "torpedoes");
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertTrue(scn.IsStackedOn(scn.GetLSCard("starting"), scn.GetLSCard("torpedoes")));
    }

    @Test
    public void BlueSquadron5OffersOnlyTheShieldWhenNoWeaponIsUnderStartingEffect() {
        var scn = Deployed(true, "shield");
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("blue"), SHIELD));
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("blue"), WEAPON));
    }

    @Test
    public void BlueSquadron5OffersNothingWithoutAStartingEffect() {
        assertTrue(Deployed(false).AwaitingDSDeployPhaseActions());
    }
}
