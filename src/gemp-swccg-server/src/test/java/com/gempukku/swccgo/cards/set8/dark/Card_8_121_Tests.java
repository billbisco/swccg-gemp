package com.gempukku.swccgo.cards.set8.dark;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Crossfire */
public class Card_8_121_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("sfoils", "7_75"); // S-foils
                    put("xwing", "1_146"); // X-wing
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("card", "8_121"); // Crossfire
                    put("vader", "1_168"); // Darth Vader
                    put("saber", "1_324"); // Vader's Lightsaber
                    put("blaster", "1_317"); // Imperial Blaster
                    put("blaster2", "1_317"); // Imperial Blaster
                    put("motti", "1_164"); // Admiral Motti
                    put("trooper", "1_194"); // Stormtrooper
                    put("trooper2", "1_194"); // Stormtrooper
                    put("tie", "1_304"); // TIE Fighter
                    put("virago", "10_54"); // Virago
                    put("tatooine", "1_289"); // Tatooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CrossfireStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Crossfire", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side battles Luke at Marketplace; two troopers carry blasters and Vader a lightsaber. */
    private VirtualTableScenario GetBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
        scn.AttachCardsTo(scn.GetDSCard("trooper2"), scn.GetDSCard("blaster2"));
        scn.DSActivateForceCheat(6);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn;
    }

    private void Fire(VirtualTableScenario scn, String weapon) {
        scn.PrepareDSDestiny(0);
        scn.PrepareDSDestiny(0);
        scn.DSUseCardAction(scn.GetDSCard(weapon), "Fire");
        scn.DSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        if (scn.LSDecisionAvailable("weapons segment")) scn.LSPass();
    }
    @Test
    public void CrossfireAddsFiveToTotalPowerAfterFiringTwoWeapons() {
        var scn = GetBattle();
        int power = scn.GetDSTotalPower();
        Fire(scn, "blaster");
        assertEquals(power, scn.GetDSTotalPower());
        Fire(scn, "blaster2");
        assertEquals(power + 5, scn.GetDSTotalPower());
    }
    @Test
    public void CrossfireDoesNotCountLightsabers() {
        var scn = GetBattle();
        int power = scn.GetDSTotalPower();
        Fire(scn, "saber");
        Fire(scn, "blaster");
        assertEquals(power, scn.GetDSTotalPower());
    }
    @Test
    public void CrossfireSuspendsSFoilsWhereYouHaveStarshipWithManeuverMoreThanThreePresent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("sfoils"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("sfoils"));
        scn.PassAllResponses();
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("xwing")));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        assertEquals(3, scn.GetManeuver(scn.GetDSCard("tie")));
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("xwing")));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("virago"));
        assertEquals(3, scn.GetPower(scn.GetLSCard("xwing")));
    }
    @Test
    public void CrossfireIsImmuneToAlter() {
        var scn = GetScenario();
        scn.StartGame();
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetDSCard("card"), "Alter"));
    }
}
