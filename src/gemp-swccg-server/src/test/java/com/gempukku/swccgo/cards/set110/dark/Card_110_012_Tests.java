package com.gempukku.swccgo.cards.set110.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Zuckuss In Mist Hunter */
public class Card_110_012_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143"); // Millennium Falcon
                    put("luke", "1_19"); // Luke Skywalker
                    put("zev", "3_27"); // Zev Senesca
                    put("xwing", "1_146"); // X-wing
                    put("xwing2", "1_146"); // X-wing
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("card", "110_12"); // Zuckuss In Mist Hunter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ZuckussInMistHunterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Zuckuss In Mist Hunter", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(1, card.getPilotCapacity());
        assertEquals(3, card.getPassengerCapacity());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PREMIUM);
            add(Icon.INDEPENDENT);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.BYBLOS_G1A_TRANSPORT);
        }});
    }

    @Test
    public void ZuckussInMistHunterPermanentPilotZuckussProvidesAbilityFourAndTwoPower() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("card"));
        assertEquals(4, scn.GetPower(scn.GetDSCard("card")));
        assertEquals(4, scn.GetDSAbilityAtLocation(scn.GetLSCard("tatooine")));
    }

    /** Luke and Zev pilot the Falcon against Mist Hunter and Light Side has drawn a battle destiny of 5. */
    private VirtualTableScenario GetBattle(boolean withXwing) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("card"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("luke"), scn.GetLSCard("zev"));
        if (withXwing) scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"), scn.GetLSCard("xwing2"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tatooine"));
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(5);
        scn.LSChooseYes();
        scn.PassDestinyDrawResponses();
        return scn;
    }

    @Test
    public void ZuckussInMistHunterResetsOpponentsTotalBattleDestinyToZeroWithAbilitySixPiloting() {
        var scn = GetBattle(false);
        assertEquals(0, scn.GetLSTotalDestiny());
    }

    @Test
    public void ZuckussInMistHunterLeavesOpponentsTotalBattleDestinyWithAbilityMoreThanSixPiloting() {
        var scn = GetBattle(true);
        assertEquals(5, scn.GetLSTotalDestiny());
    }
}
