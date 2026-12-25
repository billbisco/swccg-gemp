package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;

/** Jango Fett */
public class Card_201_025_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("han", "108_1"); // Han With Heavy Blaster Pistol
                    put("luke", "1_19"); // Luke Skywalker
                    put("chewie", "2_3"); // Chewbacca
                }},
                new HashMap<>() {{
                    put("card", "201_25"); // Jango Fett
                    put("black3", "1_300"); // Black 3
                    put("tatooine", "1_289"); // Tatooine
                    put("fett", "5_91"); // Boba Fett
                    put("vader", "1_168"); // Darth Vader
                    put("weapons", "6_154"); // Hidden Weapons
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void JangoFettStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Jango Fett", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_1);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
        }});
    }

    @Test
    public void JangoFettAddsTwoToPowerAndOneToManeuverOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("black3"));
        scn.BoardAsPilot(scn.GetDSCard("black3"), scn.GetDSCard("card"));
        assertEquals(1 + 2, scn.GetPower(scn.GetDSCard("black3")));
        assertEquals(3 + 1, scn.GetManeuver(scn.GetDSCard("black3")));
    }

    @Test
    public void JangoFettAddsBattleDestinyWithOpponentsJediOrPermanentWeaponCard() {
        for (String light : new String[]{"obiwan", "han", "luke"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("vader"), scn.GetLSCard(light));
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            assertEquals(light.equals("luke") ? 1 : 2, scn.GetDSBattleDestinyCount());
        }
    }

    @Test
    public void JangoFettTakesBobaFettIntoHandWhenForfeited() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("obiwan"), scn.GetLSCard("luke"), scn.GetLSCard("chewie"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("fett"));
        scn.DSChooseCard(scn.GetDSCard("card"));
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSActionAvailable("Boba Fett")); ++i) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(scn.GetDSCard("card"), "Boba Fett");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("fett"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("fett"));
    }
}
