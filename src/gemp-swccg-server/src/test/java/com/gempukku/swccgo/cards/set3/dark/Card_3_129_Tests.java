package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Lightsaber Deficiency */
public class Card_3_129_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17"); // Leia Organa
                    put("luke", "1_19"); // Luke Skywalker
                    put("saber", "1_155"); // Jedi Lightsaber
                    put("blaster", "1_152"); // Blaster
                    put("proficiency", "1_54"); // Lightsaber Proficiency
                    put("mess", "2_57"); // Sorry About The Mess
                }},
                new HashMap<>() {{
                    put("card", "3_129"); // Lightsaber Deficiency
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LightsaberDeficiencyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Lightsaber Deficiency", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Your battle phase: the Light Side character holds the weapon and fires it at Vader. */
    private VirtualTableScenario GetWeaponFiredInBattle(String character, String weapon) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard(character), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard(character), scn.GetLSCard(weapon));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.LSActivateForceCheat(6);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard(weapon), "Fire");
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassForceUseResponses();
        scn.DSExpectDecision("Fire");
        return scn;
    }

    /** Leia fires the lightsaber in a battle and you respond with the Interrupt, drawing the given destiny. */
    private VirtualTableScenario GetPlayedInBattle(int destiny) {
        var scn = GetWeaponFiredInBattle("leia", "saber");
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("leia")));
        scn.DSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        return scn;
    }

    /** Light's control phase: Leia Force drains and the lightsaber may add to the drain. */
    private VirtualTableScenario GetForceDrain(boolean useLightsaber) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"));
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        scn.DSPass();
        if (useLightsaber)
            scn.LSUseCardAction(scn.GetLSCard("saber"), "Add 1 to Force drain");
        else
            scn.LSPass();
        return scn;
    }

    @Test
    public void LightsaberDeficiencyCharacterUsingLightsaberInBattleLostWhenDestinyExceedsAbility() {
        var scn = GetPlayedInBattle(4);
        scn.LSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("leia"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void LightsaberDeficiencyLightsaberLostWhenDestinyEqualsAbility() {
        var scn = GetPlayedInBattle(3);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("saber"));
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
    }

    @Test
    public void LightsaberDeficiencyNothingLostWhenDestinyIsLessThanAbility() {
        var scn = GetPlayedInBattle(2);
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("leia"), scn.GetLSCard("saber")));
    }

    @Test
    public void LightsaberDeficiencyMayNotTargetCharacterWithAbilityFour() {
        var scn = GetWeaponFiredInBattle("luke", "saber");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void LightsaberDeficiencyMayNotTargetCharacterUsingBlaster() {
        var scn = GetWeaponFiredInBattle("leia", "blaster");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void LightsaberDeficiencyTargetsCharacterUsingLightsaberInForceDrain() {
        var scn = GetForceDrain(true);
        scn.PrepareDSDestiny(4);
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("leia"), scn.GetLSCard("saber"));
    }

    @Test
    public void LightsaberDeficiencyMayNotBePlayedWhenLightsaberDoesNotAddToForceDrain() {
        var scn = GetForceDrain(false);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void LightsaberDeficiencyMayNotBePlayedWhenLightsaberIsFiredOutsideBattle() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("mess"));
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("mess"));
        scn.LSChooseCard(scn.GetLSCard("saber"));
        scn.PassCardPlayResponses();
        scn.PassForceUseResponses();
        scn.DSExpectDecision("Fire");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }
    @Test
    public void LightsaberDeficiencyCancelsLightsaberProficiencyOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"), scn.GetLSCard("proficiency"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetLSCard("proficiency"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("proficiency"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void LightsaberDeficiencyCancelsLightsaberProficiencyBeingDeployed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("proficiency"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("proficiency"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("proficiency"));
    }
}
