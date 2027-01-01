package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

/** Lothal: Capital City */
public class Card_219_039_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "219_39"); // Lothal: Capital City
                    put("rebel", "1_28"); // Rebel Trooper
                    put("rebel2", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("thrawn", "10_40"); // Grand Admiral Thrawn
                    put("trooper", "1_194"); // Stormtrooper
                    put("trooper2", "1_194"); // Stormtrooper
                    put("mines", "219_14"); // Lothal: Imperial Strip Mines
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LothalCapitalCityStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Lothal: Capital City", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.DARK_FORCE);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
    }

    /** Total power each player adds to its trooper in a battle at a related site; the given player controls Capital City. */
    private int[] GetBonusesInBattle(boolean darkControls) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("mines"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), darkControls ? scn.GetDSCard("trooper2") : scn.GetLSCard("rebel2"));
        scn.MoveCardsToLocation(scn.GetDSCard("mines"), scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));
        scn.EnsureDSForcePile(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSCard("mines"));
        scn.PassAllResponses();
        return new int[]{scn.GetDSTotalPower() - scn.GetPower(scn.GetDSCard("trooper")), scn.GetLSTotalPower() - scn.GetPower(scn.GetLSCard("rebel"))};
    }

    @Test
    public void LothalCapitalCityAddsTwoToTotalPowerAtRelatedLocationsOfPlayerWhoControls() {
        assertArrayEquals(new int[]{2, 0}, GetBonusesInBattle(true));
        assertArrayEquals(new int[]{0, 2}, GetBonusesInBattle(false));
    }

    @Test

    public void LothalCapitalCityDarkSideDeploysThrawnHereFromReserveDeck() {

        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("trooper"), scn.GetDSCard("thrawn"));
        scn.DSUseCardAction(scn.GetLSCard("card"), "Deploy Thrawn here");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("thrawn"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("card"), scn.GetDSCard("thrawn"));
    }
}
