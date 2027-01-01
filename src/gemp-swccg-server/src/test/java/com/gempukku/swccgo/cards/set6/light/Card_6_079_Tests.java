package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.cards.ResponseSteps;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Weapon Levitation */
public class Card_6_079_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("trooper", "1_28"); // Rebel Trooper
                    put("blaster", "1_152"); // Blaster
                    put("cantina", "1_128"); // Tatooine: Cantina
                    put("card", "6_79"); // Weapon Levitation
                }},
                new HashMap<>() {{
                    put("yab", "5_163"); // You Are Beaten
                    put("vader", "1_168"); // Darth Vader
                    put("motti", "1_164"); // Admiral Motti
                    put("saber", "1_324"); // Vader's Lightsaber
                    put("gun", "1_317"); // Imperial Blaster
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WeaponLevitationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Weapon Levitation", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    @Test
    public void WeaponLevitationTakesAWeaponFromUsedPileIntoHand() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToTopOfOwnUsedPile(scn.GetLSCard("blaster"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.LSPlayUsedInterrupt(scn.GetLSCard("card"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("blaster"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("blaster"));
    }

    @Test
    public void WeaponLevitationCancelsYouAreBeaten() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("yab"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.DSPlayCard(scn.GetDSCard("yab"), "Prevent");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        ResponseSteps.passUntilOffered(scn, scn.GetLSCard("card"));
        scn.LSPlayLostInterrupt(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("yab").getZone().name().contains("LOST_PILE"));
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(scn.GetLSCard("luke")));
    }

    private VirtualTableScenario GetBattleJustInitiated(String rebel) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(rebel), scn.GetLSCard("trooper"), scn.GetDSCard("motti"));
        scn.AttachCardsTo(scn.GetDSCard("motti"), scn.GetDSCard("gun"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        return scn;
    }

    @Test
    public void WeaponLevitationCharacterOfAbilityMoreThanThreeStealsACharacterWeapon() {
        var scn = GetBattleJustInitiated("obi");
        ResponseSteps.passUntilOffered(scn, scn.GetLSCard("card"));
        scn.LSPlayLostInterrupt(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetDSCard("gun"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("trooper")));
        scn.LSChooseCard(scn.GetLSCard("obi"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("obi"), scn.GetDSCard("gun")));
    }

    @Test
    public void WeaponLevitationNeedsACharacterOfAbilityMoreThanThreeToSteal() {
        var scn = GetBattleJustInitiated("leia");
        assertFalse(ResponseSteps.isOfferedInResponses(scn, scn.GetLSCard("card")));
    }
}
